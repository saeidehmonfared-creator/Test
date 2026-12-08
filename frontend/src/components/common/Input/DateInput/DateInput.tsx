import React, { useId } from 'react';
import DatePicker from 'react-datepicker';
import 'react-datepicker/dist/react-datepicker.css';
import styles from './DateInput.module.css';
import BaseInput from '../BaseInput';
import { DATE_FORMAT } from '../../../../App';
import DateInputMask from './DateInputMask';

export interface DateInputProps {
  id?: string;
  label?: string;
  error?: string;
  description?: string;
  value?: Date | null;
  onChange?: (date: Date | null) => void;
  className?: string;
  minDate?: Date;
  maxDate?: Date;
  dateFormat?: string;
  disabled?: boolean;
  required?: boolean;
  readOnly?: boolean;
  /** Stable test selector — applied to the wrapper element, not the underlying DatePicker */
  'data-testid'?: string;
}

/**
 * DateInput component using react-datepicker
 *
 * @param label - Label text to display above the input (optional)
 * @param error - Error message to display below the input (optional)
 * @param description - Description text to display below the input (optional)
 * @param value - The selected date value (optional)
 * @param onChange - Callback when date changes (optional)
 * @param minDate - Minimum selectable date (optional)
 * @param maxDate - Maximum selectable date (optional)
 * @param dateFormat - Date format string (optional, defaults to "MM/dd/yyyy")
 */
const DateInput: React.FC<DateInputProps> = ({
  id,
  label,
  error,
  description,
  value,
  onChange,
  className = '',
  minDate,
  maxDate,
  dateFormat = DATE_FORMAT,
  disabled = false,
  required = false,
  readOnly = false,
  'data-testid': dataTestId,
}) => {
  const generatedId = useId();
  const resolvedId = id ?? generatedId;

  // Format date for display in readOnly mode
  const formatDateForDisplay = () => {
    if (!value) return '\u00A0';

    try {
      // Simple date formatting - you can enhance this based on dateFormat prop
      const date = value instanceof Date ? value : new Date(value);
      if (isNaN(date.getTime())) return '\u00A0';

      // Use the same format as the DatePicker
      return date.toLocaleDateString('en-US', {
        year: 'numeric',
        month: '2-digit',
        day: '2-digit',
      });
    } catch {
      return '\u00A0';
    }
  };

  return (
    <BaseInput
      label={label}
      error={error}
      description={description}
      required={required}
      readOnly={readOnly}
      id={resolvedId}
    >
      {readOnly ? (
        <span className={styles.date_input} data-testid={dataTestId}>{formatDateForDisplay()}</span>
      ) : (
        <div className={styles.date_input_container} data-testid={dataTestId}>
          <DatePicker
            id={resolvedId}
            selected={value}
            onChange={(date: Date | null) => onChange?.(date)}
            className={`${styles.date_input} ${error ? styles.date_input_error : ''} ${className}`}
            wrapperClassName={styles.date_input_wrapper}
            calendarClassName={styles.date_input_calendar}
            dateFormat={dateFormat}
            minDate={minDate}
            maxDate={maxDate}
            disabled={disabled}
            customInput={<DateInputMask dateFormat={dateFormat} />}
          />
        </div>
      )}
    </BaseInput>
  );
};

export default DateInput;
export { DateInput };
