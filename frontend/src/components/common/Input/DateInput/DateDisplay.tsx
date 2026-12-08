import React from 'react';
import 'react-datepicker/dist/react-datepicker.css';
import { DATE_FORMAT } from '../../../../App';
import { formatDate } from '../../../../utils/formatters';

export interface DateDisplayProps {
  value: string | Date;
  format?: string;
  /** Stable test selector — applied to the rendered <span> element */
  'data-testid'?: string;
}

/**
 * DateDisplay component used to display dates using a specific format
 *
 * @param value - The selected date value (optional)
 * @param dateFormat - Date format string (optional, defaults to "MM/dd/yyyy")
 */
const DateDisplay: React.FC<DateDisplayProps> = ({
  value,
  format = DATE_FORMAT,
  'data-testid': dataTestId,
}) => {
    return <span data-testid={dataTestId}>{formatDate(value, format)}</span>;
};

export default DateDisplay;
