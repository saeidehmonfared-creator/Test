import React from 'react';
import InputMask from '@mona-health/react-input-mask';

type DateInputMaskProps = React.ComponentPropsWithoutRef<'input'> & {
  dateFormat: string;
};

/**
 * Converts a date-fns format string (e.g. "yyyy-MM-dd") to a react-input-mask
 * mask string (e.g. "9999-99-99"). All year, month, and day token characters
 * (case-insensitive) are replaced with the digit wildcard '9'; separator
 * characters pass through unchanged as mask literals.
 */
function dateFormatToMask(dateFormat: string): string {
  return dateFormat.replace(/[yYmMdD]/g, '9');
}

/**
 * Internal masked input component for use as react-datepicker's customInput.
 *
 * Accepts the same dateFormat prop as DateInput and derives both the input mask
 * and the mask placeholder from it — no additional props are exposed on the
 * public API.
 *
 * The ref is forwarded via standard React.forwardRef to the underlying
 * <input> element, which is required by react-datepicker's customInput mechanism.
 * (@mona-health/react-input-mask v3 uses standard forwardRef, not the legacy inputRef prop.)
 */
const DateInputMask = React.forwardRef<HTMLInputElement, DateInputMaskProps>(
  ({ dateFormat, ...props }, ref) => {
    const mask = dateFormatToMask(dateFormat);
    
    return (
      <InputMask
        mask={mask}
        maskPlaceholder={dateFormat}
        {...props}
        ref={ref}
      />
    );
  }
);

DateInputMask.displayName = 'DateInputMask';

export default DateInputMask;
