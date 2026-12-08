import React from 'react';
import { DialogTitle } from '@headlessui/react';
import { XMarkIcon } from '@heroicons/react/24/outline';
import styles from './BaseDialog.module.css';
import Button from "../../Button/Button.tsx";

export interface DialogHeaderProps {
  icon?: React.ElementType;
  title?: string | React.ReactNode;
  extraButtons?: React.ReactNode;
  onClose: () => void;
}

/**
 * DialogHeader Component
 * Header section for dialogs with optional icon, title, extra buttons and close button
 */
const DialogHeader: React.FC<DialogHeaderProps> = ({
  icon: Icon,
  title,
  extraButtons,
  onClose
}) => {
  return (
    <DialogTitle className={styles.dialog_header} data-testid="dialog-header">
      <div className={styles.dialog_header_title}>
        {Icon && <Icon className={styles.dialog_header_icon} />}
        {title && <span className={styles.dialog_header_title_text} data-testid="dialog-title">{title}</span>}
      </div>
      <div className={styles.dialog_header_actions}>
        {extraButtons}
        <Button onClick={onClose} variant="text" icon={XMarkIcon} textColor="#000000" data-testid="dialog-close-btn" />
      </div>
    </DialogTitle>
  );
};

export default DialogHeader;
export { DialogHeader };
