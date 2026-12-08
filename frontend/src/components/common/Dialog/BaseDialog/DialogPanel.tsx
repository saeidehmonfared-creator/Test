import React from 'react';
import { Dialog, DialogPanel as HeadlessDialogPanel } from '@headlessui/react';
import styles from './BaseDialog.module.css';

/**
 * DialogPanel Props
 */
export interface BaseDialogProps {
  isOpen: boolean;
  onClose: () => void;
  size?: 'sm' | 'md' | 'lg' | 'xl';
  children: React.ReactNode;
  className?: string;
  'data-testid'?: string;
}

/**
 * DialogPanel Component
 * Main dialog wrapper with backdrop and positioning
 */
const DialogPanel: React.FC<BaseDialogProps> = ({
  isOpen,
  onClose,
  size = 'md',
  children,
  className = '',
  'data-testid': dataTestId = 'dialog-panel'
}) => {
  const sizeClass = styles[`size_${size}`];

  return (
    <Dialog open={isOpen} onClose={onClose} className="relative z-50">
      <div className={styles.dialog_backdrop} />
      
      <div className={styles.dialog_container}>
        <HeadlessDialogPanel className={`${styles.dialog_panel} ${sizeClass} ${className}`} data-testid={dataTestId}>
          {children}
        </HeadlessDialogPanel>
      </div>
    </Dialog>
  );
};

export default DialogPanel;
export { DialogPanel };
