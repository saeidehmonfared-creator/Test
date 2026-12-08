import React, { useId } from 'react';
import { Input as HeadlessInput } from '@headlessui/react';
import styles from './TextInput.module.css';
import BaseInput from '../BaseInput';
import { ActionButton } from "../../GlobalActionsToolbar/GlobalActionsToolbar.tsx";
import Button, { ButtonAction } from "../../Button/Button.tsx";

export interface InputProps extends React.InputHTMLAttributes<HTMLInputElement> {
  label?: string;
  icon?: React.ElementType;
  error?: string;
  description?: string;
  button?: ActionButton;
  required?: boolean;
  readOnly?: boolean;
  'data-testid'?: string;
}

/**
 * TextInput component extending HeadlessUI Input
 * 
 * @param label - Label text to display above the input (optional)
 * @param icon - Icon component to display on the left side (optional)
 * @param error - Error message to display below the input (optional)
 * @param description - Description text to display below the input (optional)
 * @param button - Button or element to display on the right side of the input with 6px margin (optional)
 * @param ...rest - All standard HTML input attributes
 */
const TextInput: React.FC<InputProps> = ({
  label,
  icon: IconComponent,
  error,
  description,
  button,
  className = '',
  disabled,
  required = false,
  readOnly = false,
  value,
  id,
  'data-testid': dataTestId,
  ...rest
}) => {
  const generatedId = useId();
  const resolvedId = id ?? generatedId;

  const getButtonAction = (variant: string = 'full', actionType?: ButtonAction): ButtonAction => {
    if (actionType) {
      return actionType;
    }
    const actionMap: Record<string, ButtonAction> = {
      primary: 'regular',
      secondary: 'info',
      success: 'success',
      warning: 'warning',
      danger: 'delete'
    };
    return actionMap[variant] || 'regular';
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
        <span className={styles.text_input} data-testid={dataTestId}>{value || '\u00A0'}</span>
      ) : (
        <div className={`${styles.text_input_container} ${button ? styles.text_input_container_with_button : ''}`} data-testid={dataTestId}>
          {IconComponent && (
            <div className={styles.text_input_icon}>
              <IconComponent />
            </div>
          )}

          <HeadlessInput
            id={resolvedId}
            className={`${styles.text_input} ${IconComponent ? styles.text_input_with_icon : ''} ${error ? styles.text_input_error : ''} ${button ? styles.text_input_with_button : ''} ${className}`}
            disabled={disabled}
            value={value}
            {...rest}
          />
          {button && (
            <div className={styles.text_input_button_wrapper}>
              <Button
                text={button.label}
                icon={button.icon}
                iconPosition={button.iconPosition}
                variant={button.buttonStyling}
                action={getButtonAction(button.variant, button.actionType)}
                onClick={button.onClick}
                disabled={disabled || button.disabled}
                title={button.label}
                className={button.className}
              />
            </div>
          )}
        </div>
      )}
    </BaseInput>
  );
};

export default TextInput;
export { TextInput };
