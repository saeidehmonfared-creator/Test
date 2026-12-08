import React from 'react';
import styles from './BaseDialog.module.css';

/**
 * DialogFooter Props
 */
export interface DialogFooterProps {
  children: React.ReactNode;
  className?: string;
}

/**
 * DialogFooter Component
 * Footer section for dialogs, typically containing action buttons
 */
const DialogFooter: React.FC<DialogFooterProps> = ({
  children,
  className = ''
}) => {
  return (
    <div className={`${styles.dialog_footer} ${className}`} data-testid="dialog-footer">
      {children}
    </div>
  );
};

export default DialogFooter;
export { DialogFooter };
