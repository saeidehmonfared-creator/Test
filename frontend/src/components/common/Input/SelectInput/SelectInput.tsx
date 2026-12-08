import React, { useId } from 'react';
import { Select as HeadlessSelect } from '@headlessui/react';
import styles from './SelectInput.module.css';
import BaseInput from '../BaseInput';

export interface SelectInputProps extends React.SelectHTMLAttributes<HTMLSelectElement> {
  label?: string;
  error?: string;
  description?: string;
  children: React.ReactNode;
  required?: boolean;
  readOnly?: boolean;
  /** Stable test selector — applied to the wrapper element, not the underlying <select> */
  'data-testid'?: string;
}

const SelectInput: React.FC<SelectInputProps> = ({
  label,
  error,
  description,
  className = '',
  children,
  required = false,
  readOnly = false,
  value,
  id,
  'data-testid': dataTestId,
  ...rest
}) => {
  const generatedId = useId();
  const resolvedId = id ?? generatedId;

  // Find the display text for the selected value in readOnly mode
  const getSelectedText = () => {
    if (!value) return '\u00A0';

    // Try to extract text from children
    const childArray = React.Children.toArray(children);
    for (const child of childArray) {
      if (React.isValidElement(child)) {
        const props = child.props as { value?: string | number; children?: React.ReactNode };
        if (props.value === value) {
          return props.children || value;
        }
      }
    }
    return value;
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
        <span className={styles.select_input} data-testid={dataTestId}>{getSelectedText()}</span>
      ) : (
        <div className={styles.select_input_container} data-testid={dataTestId}>
          <HeadlessSelect
            id={resolvedId}
            className={`${styles.select_input} ${error ? styles.select_input_error : ''} ${className}`}
            value={value}
            {...rest}
          >
            {children}
          </HeadlessSelect>
        </div>
      )}
    </BaseInput>
  );
};

export default SelectInput;
export { SelectInput };
