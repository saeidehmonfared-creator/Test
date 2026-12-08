import React from 'react';
import {
    ExclamationTriangleIcon,
    ClockIcon,
    MapIcon,
    CodeBracketIcon
} from '@heroicons/react/24/outline';
import DialogHeader from '../BaseDialog/DialogHeader';
import DialogContent from '../BaseDialog/DialogContent';
import DialogPanel from '../BaseDialog/DialogPanel';
import { ValidationErrorResponseDto } from '../../../../types/common/ValidationErrorResponseDto';
import styles from './ValidationErrorDialog.module.css';
import { formatTimestamp } from '../../../../utils/formatters';

/**
 * Props for the ValidationErrorDialog component
 */
interface ValidationErrorDialogProps {
    /**
     * Controls whether the dialog is open
     */
    open: boolean;

    /**
     * Callback function called when the dialog should be closed
     */
    onClose: () => void;

    /**
     * The validation error data to display
     */
    error: ValidationErrorResponseDto | null;
}

/**
 * A dialog component that displays validation errors from the backend
 * in a user-friendly format with field-level error details
 */
export const ValidationErrorDialog: React.FC<ValidationErrorDialogProps> = ({
    open,
    onClose,
    error
}) => {
    if (!error) {
        return null;
    }

    const errorCount = error.validationErrors?.length || 0;

    return (
        <DialogPanel isOpen={open} onClose={onClose} size="xl" data-testid="validation-error-dialog">
            <DialogHeader
                icon={ExclamationTriangleIcon}
                title={
                    <span>
                        Validation Failed
                        <span className={styles.error_count_badge}>{errorCount}</span>
                    </span>
                }
                onClose={onClose}
            />

            <DialogContent>
                {/* Main error message - Alert style */}
                <div
                    className={`${styles.validation_error_dialog_alert} ${styles.validation_error_dialog_severity_warning}`}
                    data-testid="validation-error-alert"
                >
                    <div
                        className={`${styles.validation_error_dialog_alert_title} ${styles.validation_error_dialog_alert_title_warning}`}
                    >
                        Validation Error
                    </div>
                    <div
                        className={`${styles.validation_error_dialog_alert_message} ${styles.validation_error_dialog_alert_message_warning}`}
                    >
                        {error.message}
                    </div>
                </div>

                {/* Validation errors list */}
                {error.validationErrors && error.validationErrors.length > 0 && (
                    <div className={styles.validation_error_dialog_paper}>
                        <div className={styles.validation_error_dialog_paper_title}>
                            Field Errors ({errorCount})
                        </div>
                        <div className={styles.validation_error_list} data-testid="validation-error-list">
                            {error.validationErrors.map((validationError, index) => (
                                <div key={index} className={styles.validation_error_item} data-testid={`validation-error-item-${index}`}>
                                    <div className={styles.validation_error_field} data-testid={`validation-error-field-${index}`}>
                                        {validationError.field}
                                    </div>
                                    <div className={styles.validation_error_message} data-testid={`validation-error-message-${index}`}>
                                        {validationError.message}
                                    </div>
                                </div>
                            ))}
                        </div>
                    </div>
                )}

                {/* Request information */}
                {(error.timestamp || error.path || error.method) && (
                    <div className={styles.validation_error_dialog_info_section}>
                        <div className={styles.validation_error_dialog_info_list}>
                            {error.timestamp && (
                                <div className={styles.validation_error_dialog_info_item}>
                                    <ClockIcon className={styles.validation_error_dialog_info_icon} />
                                    <span className={styles.validation_error_dialog_info_text}>
                                        {formatTimestamp(error.timestamp)}
                                    </span>
                                </div>
                            )}

                            {error.path && (
                                <div className={styles.validation_error_dialog_info_item}>
                                    <MapIcon className={styles.validation_error_dialog_info_icon} />
                                    <span
                                        className={`${styles.validation_error_dialog_info_text} ${styles.validation_error_dialog_info_path}`}
                                    >
                                        {error.path}
                                    </span>
                                </div>
                            )}

                            {error.method && (
                                <div className={styles.validation_error_dialog_info_item}>
                                    <CodeBracketIcon
                                        className={styles.validation_error_dialog_info_icon}
                                    />
                                    <span
                                        className={`${styles.validation_error_dialog_chip} ${styles.validation_error_dialog_chip_method}`}
                                    >
                                        {error.method}
                                    </span>
                                </div>
                            )}
                        </div>
                    </div>
                )}
            </DialogContent>
        </DialogPanel>
    );
};

export default ValidationErrorDialog;
