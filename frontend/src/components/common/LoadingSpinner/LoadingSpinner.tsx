import React from 'react';
import styles from './LoadingSpinner.module.css';

/**
 * Loading spinner component types
 */
export type SpinnerSize = 'small' | 'medium' | 'large' | 'xlarge';
export type SpinnerVariant = 'primary' | 'secondary' | 'white' | 'inherit';

export interface LoadingSpinnerProps {
	/** Size of the spinner */
	size?: SpinnerSize;
	/** Color variant of the spinner */
	variant?: SpinnerVariant;
	/** Optional text to display below the spinner */
	text?: string;
	/** Whether to center the spinner in its container */
	centered?: boolean;
	/** Whether to show as an overlay (full screen) */
	overlay?: boolean;
	/** Additional CSS classes */
	className?: string;
	/** Accessible label for screen readers */
	ariaLabel?: string;
}

/**
 * Reusable Loading Spinner component with multiple size and color variants
 *
 * @param size - Size of the spinner ('small' | 'medium' | 'large' | 'xlarge')
 * @param variant - Color variant ('primary' | 'secondary' | 'white' | 'inherit')
 * @param text - Optional text to display below the spinner
 * @param centered - Whether to center the spinner in its container
 * @param overlay - Whether to show as a full-screen overlay
 * @param className - Additional CSS classes
 * @param ariaLabel - Accessible label for screen readers
 */
const LoadingSpinner: React.FC<LoadingSpinnerProps> = ({
	size = 'medium',
	variant = 'primary',
	text,
	centered = false,
	overlay = false,
	className = '',
	ariaLabel = 'Loading',
}) => {
	const spinnerClasses = [styles.spinner, styles[`spinner_${size}`], styles[`spinner_${variant}`], className]
		.filter(Boolean)
		.join(' ');

	const containerClasses = [
		styles.container,
		centered ? styles.container_centered : '',
		overlay ? styles.container_overlay : '',
	]
		.filter(Boolean)
		.join(' ');

	const spinner = (
		<div className={spinnerClasses} role="status" aria-label={ariaLabel} data-testid="loading-spinner">
			<svg className={styles.spinner_svg} viewBox="0 0 50 50">
				<circle className={styles.spinner_circle} cx="25" cy="25" r="20" fill="none" strokeWidth="4" />
			</svg>
			<span className={styles.sr_only}>{ariaLabel}...</span>
		</div>
	);

	if (text) {
		return (
			<div className={containerClasses}>
				{spinner}
				<p className={styles.spinner_text}>{text}</p>
			</div>
		);
	}

	if (centered || overlay) {
		return <div className={containerClasses}>{spinner}</div>;
	}

	return spinner;
};

export default LoadingSpinner;
