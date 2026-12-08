/**
 * React Hook Form + Zod wrapper
 */

import {
    useForm,
    UseFormProps,
    UseFormReturn,
    FieldValues,
    Path,
    FieldErrors,
} from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { ZodType, z } from 'zod';

export interface UseFormValidationOptions<
    T extends FieldValues,
> extends Omit<UseFormProps<T>, 'resolver'> {
    mode?: 'onBlur' | 'onChange' | 'onSubmit' | 'onTouched' | 'all';
    shouldFocusError?: boolean;
}

/**
 * Main hook used by the framework
 */
export function useFormValidation<T extends FieldValues = FieldValues>(
    schema: ZodType<T>,
    options: UseFormValidationOptions<T> = {}
): UseFormReturn<T> {
    const {
        mode = 'onBlur',
        shouldFocusError = true,
        ...restOptions
    } = options;

    return useForm<T>({
        resolver: zodResolver(schema),
        mode,
        shouldFocusError,
        ...restOptions,
    });
}

/**
 * Helper type to infer form data from schema
 */
export type InferFormData<T extends ZodType<any>> = z.infer<T>;

/**
 * Get nested object value using dot notation (e.g., 'address.street.name')
 * Supports array indices (e.g., 'items.0.name' or 'items[0].name')
 * Optimized to use a robust reducer while maintaining compatibility.
 */
function getNestedValue(obj: any, path: string): any {
    return path
        .split(/[.[\]]+/)
        .filter(Boolean)
        .reduce((current, key) => current?.[key], obj);
}

/**
 * Error helpers - supports nested field names (e.g., 'address.street')
 * Uses Path<T> from react-hook-form to provide IDE autocomplete.
 */
export function getErrorMessage<T extends FieldValues>(
    errors: FieldErrors<T>,
    fieldName: Path<T>
): string | undefined {
    const error = getNestedValue(errors, fieldName);

    // Safety check: Ensure message is a string and not just "undefined" as a string
    if (error && typeof error.message === 'string') {
        return error.message;
    }

    return undefined;
}

export function hasFieldError<T extends FieldValues>(
    errors: FieldErrors<T>,
    fieldName: Path<T>
): boolean {
    return !!getNestedValue(errors, fieldName);
}

export function getInputClassName<T extends FieldValues>(
    errors: FieldErrors<T>,
    fieldName: Path<T>,
    baseClassName = 'form-input'
): string {
    const hasError = hasFieldError(errors, fieldName);
    const errorClass = hasError ? 'border-red-500' : 'border-gray-300';
    return `${baseClassName} ${errorClass}`;
}
