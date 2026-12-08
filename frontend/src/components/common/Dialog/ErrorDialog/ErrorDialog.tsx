import React from 'react';
import {
    ExclamationCircleIcon,
    ClockIcon,
    MapIcon,
    CodeBracketIcon
} from '@heroicons/react/24/outline';
import DialogHeader from '../BaseDialog/DialogHeader';
import DialogContent from '../BaseDialog/DialogContent';
import styles from './ErrorDialog.module.css';
import DialogPanel from "../BaseDialog/DialogPanel.tsx";
import { formatTimestamp } from '../../../../utils/formatters';

/**
 * Error message DTO matching the backend error response structure
 * This type represents the standardized error format returned by the backend
 * for all non-2xx HTTP responses
 */
export interface ErrorMessageDto {
    statusCode: number;
    message: string;
    cause?: string;
    causeMessage?: string;
    timestamp: string;
    path?: string;
    method?: string;
}

/**
 * Props for the ErrorDialog component
 */
interface ErrorDialogProps {
    /**
     * Controls whether the dialog is open
     */
    open: boolean;

    /**
     * Callback function called when the dialog should be closed
     */
    onClose: () => void;

    /**
     * The error data to display
     */
    error: ErrorMessageDto | null;
}

/**
 * A generic error dialog component that displays error information
 * from the backend in a user-friendly format
 */
export const ErrorDialog: React.FC<ErrorDialogProps> = ({open, onClose, error}) => {
    if (!error) {
        return null;
    }

    /**
     * Get the severity color based on status code
     */
    const getSeverity = (statusCode: number): 'error' | 'warning' | 'info' => {
        if (statusCode >= 500) return 'error';
        if (statusCode >= 400) return 'warning';
        return 'info';
    };

    /**
     * Get a user-friendly title based on status code
     */
    const getTitle = (statusCode: number): string => {
        if (statusCode >= 500) return `${statusCode} - Server Error`;
        if (statusCode === 404) return `${statusCode} - Not Found`;
        if (statusCode === 403) return `${statusCode} - Access Denied`;
        if (statusCode === 401) return `${statusCode} - Authentication Required`;
        if (statusCode >= 400) return `${statusCode} - Request Error`;
        return `${statusCode} - Error`;
    };

    const severity = getSeverity(error.statusCode);
    const severityClasses = {
        error: styles.error_dialog_severity_error,
        warning: styles.error_dialog_severity_warning,
        info: styles.error_dialog_severity_info
    };

    return (
        <DialogPanel
            isOpen={open}
            onClose={onClose}
            size='xl'
            data-testid="error-dialog"
        >
            <DialogHeader
                icon={ExclamationCircleIcon}
                title={getTitle(error.statusCode)}
                onClose={onClose}
            />

            <DialogContent>
                {/* Main error message - Alert style */}
                <div className={`${styles.error_dialog_alert} ${severityClasses[severity]}`} data-testid="error-dialog-message">
                    <div
                        className={`${styles.error_dialog_alert_title} ${styles[`error_dialog_alert_title_${severity}`]}`}>
                        Error Message
                    </div>
                    <div
                        className={`${styles.error_dialog_alert_message} ${styles[`error_dialog_alert_message_${severity}`]} ${styles.error_dialog_detail_monospace}`}>
                        {error.message}
                    </div>
                </div>

                {/* Error details - Paper style */}
                {(error.cause || error.causeMessage) && (
                    <div className={styles.error_dialog_paper} data-testid="error-dialog-details">
                        <div className={styles.error_dialog_paper_title}>
                            Error Details
                        </div>
                        {error.cause && (
                            <div className={styles.error_dialog_detail_row}>
                                <div className={styles.error_dialog_detail_label}>
                                    Error Type:
                                </div>
                                <div
                                    className={`${styles.error_dialog_detail_value} ${styles.error_dialog_detail_monospace}`}>                                    {error.cause}
                                </div>
                            </div>
                        )}
                        {error.causeMessage && (
                            <div className={styles.error_dialog_detail_row}>
                                <div className={styles.error_dialog_detail_label}>
                                    Cause:
                                </div>
                                <div className={`${styles.error_dialog_detail_value} ${styles.error_dialog_detail_monospace}`}>
                                    {error.causeMessage}
                                </div>
                            </div>
                        )}
                    </div>
                )}

                {/* Request information - Paper style */}
                <div className={styles.error_dialog_paper} data-testid="error-dialog-request-info">
                    <div className={styles.error_dialog_paper_title}>
                        Request Information
                    </div>

                    <div className={styles.error_dialog_info_list}>
                        {error.timestamp && (
                            <div className={styles.error_dialog_info_item}>
                                <ClockIcon className={styles.error_dialog_info_icon}/>
                                <span className={styles.error_dialog_info_text}>
                      {formatTimestamp(error.timestamp)}
                    </span>
                            </div>
                        )}

                        {error.path && (
                            <div className={styles.error_dialog_info_item}>
                                <MapIcon className={styles.error_dialog_info_icon}/>
                                <span className={`${styles.error_dialog_info_text} ${styles.error_dialog_info_path}`}>
                      {error.path}
                    </span>
                            </div>
                        )}

                        {error.method && (
                            <div className={styles.error_dialog_info_item}>
                                <CodeBracketIcon className={styles.error_dialog_info_icon}/>
                                <span className={`${styles.error_dialog_chip} ${styles.error_dialog_chip_method}`}>
                      {error.method}
                    </span>
                            </div>
                        )}
                    </div>
                </div>
            </DialogContent>
        </DialogPanel>
    );
};

export default ErrorDialog;
