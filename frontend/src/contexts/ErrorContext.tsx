import React, { createContext, useContext, useState, useCallback, ReactNode } from 'react';
import { ErrorMessageDto } from '../types/common/ErrorMessageDto';
import { ValidationErrorResponseDto } from '../types/common/ValidationErrorResponseDto';
import { ErrorDialog } from '../components/common/Dialog/ErrorDialog/ErrorDialog';
import { ValidationErrorDialog } from '../components/common/Dialog/ValidationErrorDialog/ValidationErrorDialog';

/**
 * Error context type definition
 */
interface ErrorContextType {
  /**
   * Show an error dialog with the provided error data
   * @param error - The error data to display
   */
  showError: (error: ErrorMessageDto) => void;

  /**
   * Show a validation error dialog with the provided validation error data
   * @param error - The validation error data to display
   */
  showValidationError: (error: ValidationErrorResponseDto) => void;

  /**
   * Clear the current error and close the dialog
   */
  clearError: () => void;

  /**
   * The current error being displayed (null if no error)
   */
  currentError: ErrorMessageDto | null;

  /**
   * The current validation error being displayed (null if no error)
   */
  currentValidationError: ValidationErrorResponseDto | null;
}

/**
 * Create the error context with default values
 */
const ErrorContext = createContext<ErrorContextType | undefined>(undefined);

/**
 * Props for the ErrorProvider component
 */
interface ErrorProviderProps {
  children: ReactNode;
}

/**
 * Error Provider component that manages global error state
 * and provides error handling functionality to child components
 */
export const ErrorProvider: React.FC<ErrorProviderProps> = ({ children }) => {
  const [currentError, setCurrentError] = useState<ErrorMessageDto | null>(null);
  const [currentValidationError, setCurrentValidationError] = useState<ValidationErrorResponseDto | null>(null);
  const [dialogOpen, setDialogOpen] = useState(false);
  const [validationDialogOpen, setValidationDialogOpen] = useState(false);

  /**
   * Show an error dialog with the provided error data
   * Also logs the error to the console for debugging
   */
  const showError = useCallback((error: ErrorMessageDto) => {
    // Log the error to console for debugging
    console.error('🚨 Error occurred:', {
      statusCode: error.statusCode,
      message: error.message,
      cause: error.cause,
      causeMessage: error.causeMessage,
      path: error.path,
      method: error.method,
      timestamp: error.timestamp
    });

    // Set the error and open the dialog
    setCurrentError(error);
    setDialogOpen(true);
  }, []);

  /**
   * Show a validation error dialog with the provided validation error data
   * Also logs the validation errors to the console for debugging
   */
  const showValidationError = useCallback((error: ValidationErrorResponseDto) => {
    // Log the validation error to console for debugging
    console.error('🚨 Validation error occurred:', {
      statusCode: error.statusCode,
      message: error.message,
      path: error.path,
      method: error.method,
      timestamp: error.timestamp,
      validationErrors: error.validationErrors
    });

    // Set the validation error and open the dialog
    setCurrentValidationError(error);
    setValidationDialogOpen(true);
  }, []);

  /**
   * Clear the current error and close the dialog
   */
  const clearError = useCallback(() => {
    setDialogOpen(false);
    setValidationDialogOpen(false);
    // Delay clearing the error to allow dialog animation to complete
    setTimeout(() => {
      setCurrentError(null);
      setCurrentValidationError(null);
    }, 300);
  }, []);

  /**
   * Handle dialog close
   */
  const handleDialogClose = () => {
    clearError();
  };

  const contextValue: ErrorContextType = {
    showError,
    showValidationError,
    clearError,
    currentError,
    currentValidationError
  };

  return (
    <ErrorContext.Provider value={contextValue}>
      {children}
      <ErrorDialog
        open={dialogOpen}
        onClose={handleDialogClose}
        error={currentError}
      />
      <ValidationErrorDialog
        open={validationDialogOpen}
        onClose={handleDialogClose}
        error={currentValidationError}
      />
    </ErrorContext.Provider>
  );
};

/**
 * Custom hook to use the error context
 * @throws {Error} If used outside of ErrorProvider
 * @returns {ErrorContextType} The error context value
 */
export const useError = (): ErrorContextType => {
  const context = useContext(ErrorContext);
  if (context === undefined) {
    throw new Error('useError must be used within an ErrorProvider');
  }
  return context;
};

/**
 * HOC to provide error handling capabilities to a component
 * @param Component - The component to wrap
 * @returns The wrapped component with error handling props
 */
export function withErrorHandling<P extends object>(
  Component: React.ComponentType<P & { errorHandler: ErrorContextType }>
) {
  return (props: P) => {
    const errorHandler = useError();
    return <Component {...props} errorHandler={errorHandler} />;
  };
}

export default ErrorContext;
