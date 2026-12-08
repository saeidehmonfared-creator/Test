import React, { useId } from 'react';
import styles from './BaseInput.module.css';

export interface BaseInputProps {
  id?: string;
  label?: string;
  error?: string;
  description?: string;
  children: React.ReactNode;
  required?: boolean;
  readOnly?: boolean;
}

const BaseInput: React.FC<BaseInputProps> = ({
  id,
  label,
  error,
  description,
  children,
  required = false,
  readOnly = false,
}) => {
  // Prefer explicit id; fall back to useId() so each instance gets a unique testid.
  const generatedId = useId();
  const stableId = id ?? generatedId;

  return (
    <div className={styles.input_wrapper}>
      {label && (
        <label htmlFor={!readOnly ? id : undefined} className={styles.input_label}>
          {label}
          {required && !readOnly && <span className={styles.required_asterisk}>*</span>}
        </label>
      )}

      <div className={styles.input_container}>
        {children}
      </div>

      {error && (
        <span
          className={styles.error_message}
          role="alert"
          data-testid={`input-error-${stableId}`}
        >
          {error}
        </span>
      )}

      {description && !readOnly && (
        <span className={styles.input_description}>
          {description}
        </span>
      )}
    </div>
  );
};

export default BaseInput;
export { BaseInput };
