import React from 'react';
import {
  ExclamationTriangleIcon,
  InformationCircleIcon,
  ExclamationCircleIcon
} from '@heroicons/react/24/outline';
import DialogHeader from '../BaseDialog/DialogHeader.tsx';
import DialogContent from '../BaseDialog/DialogContent.tsx';
import DialogFooter from '../BaseDialog/DialogFooter.tsx';
import styles from "./ConfirmationDialog.module.css";
import DialogPanel from "../BaseDialog/DialogPanel.tsx";
import Button from "../../Button/Button.tsx";

/**
 * Confirmation Dialog component types
 */
export interface ConfirmationDialogProps {
  isOpen: boolean;
  onClose: () => void;
  title: string;
  message?: string;
  confirmText?: string;
  cancelText?: string;
  onConfirm: () => void;
  variant?: 'warning' | 'danger' | 'info';
  size?: 'sm' | 'md' | 'lg';
  children?: React.ReactNode;
}

export interface ConfirmationDialogVariant {
  icon: React.ElementType;
  iconColor: string;
  confirmButton: string;
  messageBackground: string;
}


const VARIANTS: Record<string, ConfirmationDialogVariant> = {
  warning: {
    icon: ExclamationTriangleIcon,
    iconColor: styles.icon_warning,
    confirmButton: styles.confirm_btn_warning,
    messageBackground: styles.message_warning
  },
  danger: {
    icon: ExclamationCircleIcon,
    iconColor: styles.icon_danger,
    confirmButton: styles.confirm_btn_danger,
    messageBackground: styles.message_danger
  },
  info: {
    icon: InformationCircleIcon,
    iconColor: styles.icon_info,
    confirmButton: styles.confirm_btn_info,
    messageBackground: styles.message_info
  }
};

const ConfirmationDialog: React.FC<ConfirmationDialogProps> = ({
  isOpen,
  onClose,
  title,
  message,
  confirmText = 'Confirm',
  cancelText = 'Cancel',
  onConfirm,
  variant = 'warning',
  size = 'md',
  children
}) => {
  const config: ConfirmationDialogVariant = VARIANTS[variant];
  const IconComponent: React.ElementType = config.icon;

  const handleClose = (): void => {
    onClose();
  };

  const handleConfirm = (): void => {
    onConfirm();
  };

  return (
    <DialogPanel isOpen={isOpen} onClose={handleClose} size={size} data-testid="confirmation-dialog">
      <DialogHeader
        icon={IconComponent}
        title={title}
        onClose={handleClose}
      />

      <DialogContent>
        {message && (
          <div className={`${styles.confirmation_dialog_message} ${config.messageBackground}`} data-testid="dialog-message">
            <p className={styles.confirmation_dialog_message_text}>{message}</p>
          </div>
        )}

        {children}
      </DialogContent>

      <DialogFooter className={styles.confirmation_dialog_actions}>
        <Button text={cancelText} onClick={handleClose} variant={"outlined"} action={"regular"} data-testid="dialog-cancel-btn" />
        <Button text={confirmText} onClick={handleConfirm} data-testid="dialog-confirm-btn" />
      </DialogFooter>
    </DialogPanel>
  );
};

export default ConfirmationDialog;
export { ConfirmationDialog };
