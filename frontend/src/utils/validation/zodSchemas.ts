/**
 * Zod Schema Utilities
 */
import { z } from 'zod';

// ============================================================================
// Shared preprocessors
// ============================================================================

const preprocessEmptyStringToUndefined = (val: unknown) => {
    if (typeof val === 'string' && val.trim() === '') {
        return undefined;
    }
    return val;
};

const preprocessTrimString = (val: unknown) => {
    if (typeof val === 'string') {
        return val.trim();
    }
    return val;
};

/**
 * Counts the significant integer and decimal digits of a number, sign excluded
 * (12345.6 → 5 and 1, 0.05 → 0 and 2). Handles the exponent notation
 * toString() uses for very large and very small values.
 */
const countDigits = (val: number): { integer: number; fraction: number } => {
    // Infinity and NaN fit no digit limit ("1e400" coerces to Infinity).
    if (!Number.isFinite(val)) {
        return { integer: Infinity, fraction: Infinity };
    }
    const [mantissa, exponentPart] = Math.abs(val).toString().split('e');
    const [intPart, fracPart = ''] = mantissa.split('.');
    const digits = intPart + fracPart;
    const point = intPart.length + Number(exponentPart ?? 0);

    const integer = point <= 0 ? 0 : digits.slice(0, point).padEnd(point, '0').replace(/^0+/, '').length;
    const fraction = digits.slice(Math.max(point, 0)).replace(/0+$/, '').length + Math.max(-point, 0);
    return { integer, fraction };
};

// ============================================================================
// Numeric Field Schemas
// ============================================================================

export interface NumericFieldOptions {
    required?: boolean;
    min?: number;
    max?: number;
    allowNegative?: boolean;
    allowDecimal?: boolean;
    maxDecimals?: number;
    /**
     * Total number of digits the field holds (the legacy numeric length). With
     * maxDecimals, the integer part is limited to maxDigits - maxDecimals digits,
     * so a 7,2 field is `{ maxDigits: 7, maxDecimals: 2 }` and accepts up to 99999.99.
     */
    maxDigits?: number;
    message?: string;
}

export function numericField(options: NumericFieldOptions = {}): z.ZodType<number | undefined, z.ZodTypeDef, any> {
    const {
        required = true,
        min,
        max,
        allowNegative = false,
        allowDecimal = true,
        maxDecimals,
        maxDigits,
        message,
    } = options;

    // Build the base number schema with all validations
    let inner = z.number({ invalid_type_error: message || 'Must be a valid number' });

    if (!allowNegative) inner = inner.min(0, message || 'Must be a positive number');
    if (!allowDecimal) inner = inner.int(message || 'Must be a whole number');
    if (min !== undefined) inner = inner.min(min, message || `Min value is ${min}`);
    if (max !== undefined) inner = inner.max(max, message || `Max value is ${max}`);

    if (maxDecimals !== undefined && allowDecimal) {
        inner = inner.refine(
            (val) => countDigits(val).fraction <= maxDecimals,
            { message: message || `Max ${maxDecimals} decimal places` }
        ) as any;
    }

    if (maxDigits !== undefined) {
        const scale = allowDecimal ? maxDecimals : 0;
        if (scale !== undefined) {
            const maxIntegerDigits = maxDigits - scale;
            inner = inner.refine(
                (val) => countDigits(val).integer <= maxIntegerDigits,
                {
                    message: message || (scale === 0
                        ? `Max ${maxIntegerDigits} digits`
                        : `Max ${maxIntegerDigits} digits before the decimal point`),
                }
            ) as any;
        } else {
            inner = inner.refine(
                (val) => {
                    const { integer, fraction } = countDigits(val);
                    return integer + fraction <= maxDigits;
                },
                { message: message || `Max ${maxDigits} digits` }
            ) as any;
        }
    }

    // Apply preprocessing for coercion and empty string handling
    if (required) {
        return z.preprocess((val) => {
            if (typeof val === 'string') {
                const trimmed = val.trim();
                if (trimmed === '') {
                    return undefined;
                }
                const num = Number(trimmed);
                return isNaN(num) ? val : num;
            }
            return val;
        }, inner) as any;
    }

    return z.preprocess((val) => {
        if (typeof val === 'string') {
            const trimmed = val.trim();
            if (trimmed === '') {
                return undefined;
            }
            const num = Number(trimmed);
            return isNaN(num) ? val : num;
        }
        return val;
    }, inner.optional()) as any;
}

export function integerField(options: Omit<NumericFieldOptions, 'allowDecimal'> = {}) {
    return numericField({ ...options, allowDecimal: false });
}

export function currencyField(options: Omit<NumericFieldOptions, 'allowDecimal'> = {}) {
    // No default message: one would replace the per-rule messages (min, maxDecimals, maxDigits).
    return numericField({
        min: 0,
        maxDecimals: 2,
        ...options,
        allowDecimal: true,
    });
}

// ============================================================================
// Date Field Schemas
// ============================================================================

export interface DateFieldOptions {
    required?: boolean;
    minDate?: Date | string;
    maxDate?: Date | string;
    allowFuture?: boolean;
    allowPast?: boolean;
    message?: string;
}

/**
 * Creates a date validation schema that normalizes all dates to UTC midnight
 * for consistent day-based comparison regardless of timezone
 * @param options Configuration options
 * @returns A Zod schema for date validation
 * @note Returns Date | string | undefined to support both Date objects and HTML date input strings (which return "YYYY-MM-DD" format)
 */
export function dateField(options: DateFieldOptions = {}): z.ZodType<Date | string | undefined, z.ZodTypeDef, any> {
    const { required = true, minDate, maxDate, allowFuture = true, allowPast = true, message } = options;

    const normalizeToUTCMidnight = (date: Date): Date => {
        return new Date(Date.UTC(
            date.getUTCFullYear(),
            date.getUTCMonth(),
            date.getUTCDate(),
            0, 0, 0, 0
        ));
    };

    // Build date schema with min/max on normalized dates
    let inner = z.date({ invalid_type_error: message || 'Invalid date' });
    const today = normalizeToUTCMidnight(new Date());

    if (!allowPast) inner = inner.min(today, message || 'Past dates not allowed');
    if (!allowFuture) inner = inner.max(today, message || 'Future dates not allowed');

    if (minDate !== undefined) {
        const normalizedMin = normalizeToUTCMidnight(typeof minDate === 'string' ? new Date(minDate) : minDate);
        inner = inner.min(normalizedMin, message || 'Date is too early');
    }
    if (maxDate !== undefined) {
        const normalizedMax = normalizeToUTCMidnight(typeof maxDate === 'string' ? new Date(maxDate) : maxDate);
        inner = inner.max(normalizedMax, message || 'Date is too late');
    }

    if (required) {
        return z.preprocess((val) => {
            // Reject null explicitly
            if (val === null) {
                return null;
            }
            if (val === undefined) {
                return undefined;
            }
            
            if (typeof val === 'string') {
                const trimmed = val.trim();
                if (trimmed === '') {
                    return undefined;
                }
                const parsed = new Date(trimmed);
                if (isNaN(parsed.getTime())) {
                    return val; // Return invalid to fail validation
                }
                return normalizeToUTCMidnight(parsed);
            }
            
            if (val instanceof Date) {
                if (isNaN(val.getTime())) {
                    return val; // Invalid date
                }
                return normalizeToUTCMidnight(val);
            }
            
            return val;
        }, inner) as any;
    }

    return z.preprocess((val) => {
        // Reject null explicitly for optional fields too
        if (val === null) {
            return null;
        }
        if (val === undefined) {
            return undefined;
        }
        
        if (typeof val === 'string') {
            const trimmed = val.trim();
            if (trimmed === '') {
                return undefined;
            }
            const parsed = new Date(trimmed);
            if (isNaN(parsed.getTime())) {
                return val;
            }
            return normalizeToUTCMidnight(parsed);
        }
        
        if (val instanceof Date) {
            if (isNaN(val.getTime())) {
                return val;
            }
            return normalizeToUTCMidnight(val);
        }
        
        return val;
    }, inner.optional()) as any;
}

// ============================================================================
// Text Field Schemas
// ============================================================================

export interface TextFieldOptions {
    required?: boolean;
    minLength?: number;
    maxLength?: number;
    pattern?: RegExp | string;
    message?: string;
}

export function textField(options: TextFieldOptions = {}) {
    const { required = true, minLength, maxLength, pattern, message } = options;

    let inner = z.string({ invalid_type_error: message || 'Required' });

    if (minLength !== undefined) inner = inner.min(minLength, message || `Min length is ${minLength}`);
    if (maxLength !== undefined) inner = inner.max(maxLength, message || `Max length is ${maxLength}`);
    if (pattern) {
        const regex = typeof pattern === 'string' ? new RegExp(pattern) : pattern;
        inner = inner.regex(regex, message || 'Invalid format');
    }

    if (required) {
        return z.preprocess(preprocessTrimString, inner.min(1, message || 'Required'));
    }
    return z.preprocess(preprocessEmptyStringToUndefined, inner.optional());
}

// ============================================================================
// Boolean & Specialized Schemas
// ============================================================================

export function booleanField(options: { required?: boolean; message?: string } = {}) {
    const { required = false, message } = options;
    const schema = z.boolean();
    if (required) return schema.refine((val: boolean) => val === true, { message: message || 'Required' });
    return schema.optional();
}

export function emailField(options: { required?: boolean; message?: string } = {}) {
    const { required = true, message } = options;
    const inner = z.string().email(message || 'Invalid email');
    if (required) return z.preprocess(preprocessTrimString, inner.min(1));
    return z.preprocess(preprocessEmptyStringToUndefined, inner.optional());
}

export function phoneField(options: { required?: boolean; message?: string } = {}) {
    const { required = true, message } = options;
    const inner = z.string().regex(/^\d{10}$/, message || 'Must be 10 digits');
    if (required) return z.preprocess(preprocessTrimString, inner.min(1));
    return z.preprocess(preprocessEmptyStringToUndefined, inner.optional());
}
