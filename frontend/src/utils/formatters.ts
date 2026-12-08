/**
 * Centralized Formatting Utilities
 * 
 * This module provides consistent formatting functions for dates, times, numbers,
 * currency, and other display values across the application.
 * 
 * IMPORTANT: All components should import and use these formatters instead of
 * implementing inline formatting logic to ensure consistency.
 */

import { formatDate as dateFnsFormat } from 'date-fns';
import { DATE_FORMAT } from '../App';

// ============================================================================
// Date & Time Formatting
// ============================================================================

/**
 * Checks if a date string includes timezone information
 */
function hasTimezone(date: string): boolean {
  return /Z|[+-]\d{2}:\d{2}|[+-]\d{4}$/.test(date);
}

/**
 * Ensures a date string has timezone information for proper parsing
 */
function getUtcDate(date: string): string {
  if (!hasTimezone(date)) {
    return date + 'T00:00:00';
  }
  return date;
}

/**
 * Formats a date value using the specified format string
 *
 * @param value - Date as string or Date object
 * @param format - Format string (defaults to application DATE_FORMAT)
 * @returns Formatted date string
 *
 * @example
 * formatDate('2024-03-15') // Returns "03/15/2024" (with default format)
 * formatDate('2024-03-15', 'yyyy-MM-dd') // Returns "2024-03-15"
 */
export function formatDate(value: string | Date | null | undefined, format: string = DATE_FORMAT): string {
  if (!value) return '';
  
  try {
    if (typeof value === 'string') {
      const utcDate = getUtcDate(value);
      return dateFnsFormat(utcDate, format);
    }
    return dateFnsFormat(value, format);
  } catch (error) {
    console.error('Error formatting date:', error);
    return String(value);
  }
}


/**
 * Formats a time value (HH:mm:ss or HHmmss) to display format
 * 
 * @param value - Time as string in various formats
 * @param format - Output format (default: 'HH:mm:ss')
 * @returns Formatted time string
 * 
 * @example
 * formatTime('143025') // Returns "14:30:25"
 * formatTime('14:30:25') // Returns "14:30:25"
 * formatTime('143025', 'HH:mm') // Returns "14:30"
 */
export function formatTime(value: string | null | undefined, format: string = 'HH:mm:ss'): string {
  if (!value) return '';
  
  try {
    // Handle HHmmss format (6 digits)
    if (/^\d{6}$/.test(value)) {
      const hours = value.substring(0, 2);
      const minutes = value.substring(2, 4);
      const seconds = value.substring(4, 6);
      
      if (format === 'HH:mm') {
        return `${hours}:${minutes}`;
      }
      return `${hours}:${minutes}:${seconds}`;
    }
    
    // Handle HH:mm:ss format
    if (/^\d{2}:\d{2}:\d{2}$/.test(value)) {
      if (format === 'HH:mm') {
        return value.substring(0, 5);
      }
      return value;
    }
    
    // Handle HH:mm format
    if (/^\d{2}:\d{2}$/.test(value)) {
      if (format === 'HH:mm:ss') {
        return `${value}:00`;
      }
      return value;
    }
    
    return value;
  } catch (error) {
    console.error('Error formatting time:', error);
    return String(value);
  }
}

/**
 * Formats a timestamp (date + time) to display format
 * 
 * @param value - ISO timestamp string or Date object
 * @param dateFormat - Date format string
 * @param timeFormat - Time format string
 * @returns Formatted timestamp string
 * 
 * @example
 * formatTimestamp('2024-03-15T14:30:25') // Returns "03/15/2024 14:30:25"
 */
export function formatTimestamp(
  value: string | Date | null | undefined,
  dateFormat: string = DATE_FORMAT,
  timeFormat: string = 'HH:mm:ss'
): string {
  if (!value) return '';
  
  try {
    const date = typeof value === 'string' ? new Date(value) : value;
    const formattedDate = dateFnsFormat(date, dateFormat);
    const formattedTime = dateFnsFormat(date, timeFormat);
    return `${formattedDate} ${formattedTime}`;
  } catch (error) {
    console.error('Error formatting timestamp:', error);
    return String(value);
  }
}

// ============================================================================
// Number Formatting
// ============================================================================

/**
 * Formats a number with thousands separators
 * 
 * @param value - Number to format
 * @param decimals - Number of decimal places (default: 0)
 * @returns Formatted number string
 * 
 * @example
 * formatNumber(1234567) // Returns "1,234,567"
 * formatNumber(1234.5678, 2) // Returns "1,234.57"
 */
export function formatNumber(value: number | string | null | undefined, decimals: number = 0): string {
  if (value === null || value === undefined || value === '') return '';
  
  const num = typeof value === 'string' ? parseFloat(value) : value;
  if (isNaN(num)) return String(value);
  
  return num.toLocaleString('en-US', {
    minimumFractionDigits: decimals,
    maximumFractionDigits: decimals,
  });
}

/**
 * Formats a number as an integer (no decimals)
 * 
 * @param value - Number to format
 * @returns Formatted integer string
 * 
 * @example
 * formatInteger(1234.56) // Returns "1,235"
 * formatInteger(1234567) // Returns "1,234,567"
 */
export function formatInteger(value: number | string | null | undefined): string {
  return formatNumber(value, 0);
}

/**
 * Formats a decimal number with specified precision
 * 
 * @param value - Number to format
 * @param decimals - Number of decimal places (default: 2)
 * @returns Formatted decimal string
 * 
 * @example
 * formatDecimal(1234.5) // Returns "1,234.50"
 * formatDecimal(1234.5678, 3) // Returns "1,234.568"
 */
export function formatDecimal(value: number | string | null | undefined, decimals: number = 2): string {
  return formatNumber(value, decimals);
}

// ============================================================================
// Currency Formatting
// ============================================================================

/**
 * Formats a number as currency with symbol and proper negative handling
 * 
 * @param value - Amount to format
 * @param currencySymbol - Currency symbol (default: '$')
 * @param decimals - Number of decimal places (default: 2)
 * @returns Formatted currency string
 * 
 * @example
 * formatCurrency(1234.56) // Returns "$1,234.56"
 * formatCurrency(-1234.56) // Returns "-$1,234.56"
 * formatCurrency(1234.56, '€') // Returns "€1,234.56"
 */
export function formatCurrency(
  value: number | string | null | undefined,
  currencySymbol: string = '$',
  decimals: number = 2
): string {
  if (value === null || value === undefined || value === '') return '';
  
  const num = typeof value === 'string' ? parseFloat(value) : value;
  if (isNaN(num)) return String(value);
  
  const isNegative = num < 0;
  const absoluteValue = Math.abs(num);
  const formattedAmount = formatNumber(absoluteValue, decimals);
  
  return isNegative ? `-${currencySymbol}${formattedAmount}` : `${currencySymbol}${formattedAmount}`;
}

/**
 * Formats a number as currency amount (no symbol)
 * 
 * @param value - Amount to format
 * @param decimals - Number of decimal places (default: 2)
 * @returns Formatted amount string
 * 
 * @example
 * formatAmount(1234.56) // Returns "1,234.56"
 * formatAmount(-1234.56) // Returns "-1,234.56"
 */
export function formatAmount(value: number | string | null | undefined, decimals: number = 2): string {
  if (value === null || value === undefined || value === '') return '';
  
  const num = typeof value === 'string' ? parseFloat(value) : value;
  if (isNaN(num)) return String(value);
  
  const isNegative = num < 0;
  const absoluteValue = Math.abs(num);
  const formattedAmount = formatNumber(absoluteValue, decimals);
  
  return isNegative ? `-${formattedAmount}` : formattedAmount;
}

// ============================================================================
// Percentage Formatting
// ============================================================================

/**
 * Formats a percentage value (already expressed as a percentage).
 *
 * Use this when the value is already in percentage form (e.g. 15 meaning 15%).
 * If the value is a decimal fraction (e.g. 0.15 = 15%),
 * use {@link formatDecimalToPercentage} instead.
 *
 * @param value - Percentage value to format (15 = 15%)
 * @param decimals - Number of decimal places (default: 2)
 * @param includeSymbol - Whether to include % symbol (default: true)
 * @returns Formatted percentage string
 *
 * @example
 * formatPercentage(15.34)           // Returns "15.34%"
 * formatPercentage(15.34, 0)        // Returns "15%"
 * formatPercentage(15.34, 2, false) // Returns "15.34"
 * formatPercentage("15.34")         // Returns "15.34%"
 */
export function formatPercentage(
  value: number | string | null | undefined,
  decimals: number = 2,
  includeSymbol: boolean = true
): string {
  if (value === null || value === undefined || value === '') return '';

  const num = typeof value === 'string' ? parseFloat(value) : value;
  if (isNaN(num)) return String(value);

  const formatted = formatNumber(num, decimals);

  return includeSymbol ? `${formatted}%` : formatted;
}

/**
 * Formats a decimal fraction as a percentage (multiplies by 100).
 *
 * Use this when the value is stored as a decimal fraction (e.g. 0.15 = 15%).
 * If the value is already in percentage form (e.g. 15 meaning 15%),
 * use {@link formatPercentage} instead.
 *
 * @param value - Decimal fraction to format (0.15 = 15%)
 * @param decimals - Number of decimal places (default: 2)
 * @param includeSymbol - Whether to include % symbol (default: true)
 * @returns Formatted percentage string
 *
 * @example
 * formatDecimalToPercentage(0.1534)           // Returns "15.34%"
 * formatDecimalToPercentage(0.1534, 0)        // Returns "15%"
 * formatDecimalToPercentage(0.1534, 2, false) // Returns "15.34"
 * formatDecimalToPercentage("0.1534")         // Returns "15.34%"
 */
export function formatDecimalToPercentage(
  value: number | string | null | undefined,
  decimals: number = 2,
  includeSymbol: boolean = true
): string {
  if (value === null || value === undefined || value === '') return '';

  const num = typeof value === 'string' ? parseFloat(value) : value;
  if (isNaN(num)) return String(value);

  const percentage = num * 100;
  const formatted = formatNumber(percentage, decimals);

  return includeSymbol ? `${formatted}%` : formatted;
}

// ============================================================================
// Boolean/Status Formatting
// ============================================================================

/**
 * Formats a boolean value as Yes/No
 *
 * Accepts native booleans as well as string representations.
 * String matching is case-insensitive.
 *
 * Truthy strings:  "true", "yes", "1"
 * Falsy strings:   "false", "no", "0"
 * Unrecognized strings return "".
 *
 * @param value - Boolean or boolean-like string value
 * @returns "Yes", "No", or "" for null/undefined/unrecognized
 *
 * @example
 * formatBoolean(true)    // Returns "Yes"
 * formatBoolean(false)   // Returns "No"
 * formatBoolean("true")  // Returns "Yes"
 * formatBoolean("false") // Returns "No"
 * formatBoolean("yes")   // Returns "Yes"
 * formatBoolean("no")    // Returns "No"
 * formatBoolean("1")     // Returns "Yes"
 * formatBoolean("0")     // Returns "No"
 * formatBoolean("maybe") // Returns ""
 */
export function formatBoolean(value: boolean | string | null | undefined): string {
  if (value === null || value === undefined) return '';
  if (typeof value === 'string') {
    const normalized = value.toLowerCase();
    if (normalized === 'true' || normalized === 'yes' || normalized === '1') return 'Yes';
    if (normalized === 'false' || normalized === 'no' || normalized === '0') return 'No';
    return '';
  }
  return value ? 'Yes' : 'No';
}

/**
 * Formats a status code to a human-readable label
 * 
 * @param value - Status code
 * @param statusMap - Map of codes to labels
 * @returns Formatted status label
 * 
 * @example
 * const statusMap = { 'A': 'Active', 'I': 'Inactive', 'P': 'Pending' };
 * formatStatus('A', statusMap) // Returns "Active"
 * formatStatus('X', statusMap) // Returns "X" (unknown code)
 */
export function formatStatus(
  value: string | null | undefined,
  statusMap: Record<string, string>
): string {
  if (!value) return '';
  return statusMap[value] || value;
}

// ============================================================================
// Phone & Text Formatting
// ============================================================================

/**
 * Formats a phone number to (XXX) XXX-XXXX format
 * 
 * @param value - Phone number (10 digits)
 * @returns Formatted phone number
 * 
 * @example
 * formatPhone('5551234567') // Returns "(555) 123-4567"
 */
export function formatPhone(value: string | null | undefined): string {
  if (!value) return '';
  
  // Remove all non-digit characters
  const digits = value.replace(/\D/g, '');
  
  // Phone number format constants
  const AREA_CODE_LENGTH = 3;
  const EXCHANGE_LENGTH = 3;
  const EXPECTED_PHONE_LENGTH = 10;
  
  // Format as (XXX) XXX-XXXX
  if (digits.length === EXPECTED_PHONE_LENGTH) {
    const areaCode = digits.substring(0, AREA_CODE_LENGTH);
    const exchange = digits.substring(AREA_CODE_LENGTH, AREA_CODE_LENGTH + EXCHANGE_LENGTH);
    const number = digits.substring(AREA_CODE_LENGTH + EXCHANGE_LENGTH);
    return `(${areaCode}) ${exchange}-${number}`;
  }
  
  return value;
}

/**
 * Truncates text to a maximum length with ellipsis
 *
 * @param value - Text to truncate
 * @param maxLength - Maximum length (default: 50)
 * @returns Truncated text
 *
 * @example
 * formatTruncate('This is a very long text', 10) // Returns "This is a..."
 */
export function formatTruncate(value: string | null | undefined, maxLength: number = 50): string {
  if (!value) return '';
  if (value.length <= maxLength) return value;
  return value.substring(0, maxLength - 3) + '...';
}

// ============================================================================
// Utility Functions
// ============================================================================

/**
 * Returns a default value if the input is null/undefined/empty
 *
 * @param value - Value to check
 * @param defaultValue - Default value to return (default: '-')
 * @returns Original value or default
 *
 * @example
 * formatDefault(null) // Returns "-"
 * formatDefault('', 'N/A') // Returns "N/A"
 * formatDefault('value', 'N/A') // Returns "value"
 */
export function formatDefault<T>(value: T | null | undefined, defaultValue: string = '-'): string {
  if (value === null || value === undefined || value === '') {
    return defaultValue;
  }
  return String(value);
}
