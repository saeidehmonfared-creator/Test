import React from 'react';
import styles from './BaseDialog.module.css';

/**
 * DialogContent Props
 */
export interface DialogContentProps {
  children: React.ReactNode;
}

/**
 * DialogContent Component
 * Main content area of the dialog
 */
const DialogContent: React.FC<DialogContentProps> = ({
  children
}) => {
  return (
    <div className={styles.dialog_content} data-testid="dialog-content">
      {children}
    </div>
  );
};

export default DialogContent;
export { DialogContent };
