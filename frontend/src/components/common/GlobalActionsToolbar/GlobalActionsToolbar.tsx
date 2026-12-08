import React from 'react';
import Button, {ButtonAction, ButtonVariant, IconPosition} from '../Button/Button';
import styles from './GlobalActionsToolbar.module.css';

/**
 * Global Actions Toolbar component types
 */
export interface ActionButton {
  key: string;
  label: string;
  icon?: React.ElementType;
  onClick: () => void;
  disabled?: boolean;
  className?: string;
  variant?: 'primary' | 'secondary' | 'success' | 'danger';
  actionType?: ButtonAction;
  buttonStyling?: ButtonVariant;
  iconPosition?: IconPosition;
}

export interface GlobalActionsToolbarProps {
  primaryActions: ActionButton[];
  secondaryActions?: ActionButton[];
  disabled?: boolean;
}

const GlobalActionsToolbar: React.FC<GlobalActionsToolbarProps> = ({
  primaryActions = [],
  secondaryActions = [],
  disabled = false
}) => {
  const getButtonAction = (variant: string = 'full', actionType?: ButtonAction): ButtonAction => {
      if (actionType) {
          return actionType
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
    <div className={styles.global_actions_toolbar} data-testid="global-actions-toolbar">
      <div className={styles.actions_group}>
        {primaryActions.map((action: ActionButton) => (
          <Button
            key={action.key}
            text={action.label}
            icon={action.icon}
            iconPosition={action.iconPosition}
            variant={action.buttonStyling}
            action={getButtonAction(action.variant, action.actionType)}
            onClick={action.onClick}
            disabled={disabled || action.disabled}
            title={action.label}
            className={action.className}
            data-testid={`action-btn-${action.key}`}
          />
        ))}
      </div>
      
      {secondaryActions.length > 0 && (
        <div className={styles.actions_group}>
          {secondaryActions.map((action: ActionButton) => (
            <Button
              key={action.key}
              text={action.label}
              icon={action.icon}
              iconPosition="left"
              variant="full"
              action={getButtonAction(action.variant, action.actionType)}
              onClick={action.onClick}
              disabled={disabled || action.disabled}
              title={action.label}
              className={action.className}
              data-testid={`action-btn-${action.key}`}
            />
          ))}
        </div>
      )}
    </div>
  );
};

export default GlobalActionsToolbar;
