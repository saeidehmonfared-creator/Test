import React from 'react';
import { Switch } from '@headlessui/react';
import styles from './ToggleSwitch.module.css';

export interface ToggleSwitchProps {
	/**
	 * Whether the toggle is checked/on
	 */
	checked: boolean;

	/**
	 * Callback when toggle state changes
	 */
	onChange: (checked: boolean) => void;

	/**
	 * Label text to display next to the toggle
	 */
	label?: string;

	/**
	 * Position of the label relative to the toggle
	 * @default 'right'
	 */
	labelPosition?: 'left' | 'right';

	/**
	 * Whether the toggle is disabled
	 */
	disabled?: boolean;

	/**
	 * Size variant of the toggle
	 * @default 'medium'
	 */
	size?: 'small' | 'medium' | 'large';

	/**
	 * Additional CSS class name
	 */
	className?: string;

	/**
	 * Accessible name for the toggle (required if no label provided)
	 */
	'aria-label'?: string;

	/**
	 * ID for the toggle input element
	 */
	id?: string;

	/**
	 * Whether the field is required (displays red asterisk)
	 */
	required?: boolean;

	/**
	 * Whether the toggle is in read-only mode (displays as text)
	 */
	readOnly?: boolean;
}

/**
 * ToggleSwitch component - A reusable toggle/switch control based on Headless UI Switch
 *
 * @example
 * ```tsx
 * <ToggleSwitch
 *   checked={isEnabled}
 *   onChange={setIsEnabled}
 *   label="Enable notifications"
 * />
 * ```
 */
const ToggleSwitch: React.FC<ToggleSwitchProps> = ({
	checked,
	onChange,
	label,
	labelPosition = 'right',
	disabled = false,
	size = 'medium',
	className = '',
	'aria-label': ariaLabel,
	id,
	required = false,
	readOnly = false,
}) => {
	const wrapperClasses = [styles.toggle_wrapper, disabled ? styles.toggle_wrapper_disabled : '', className]
		.filter(Boolean)
		.join(' ');

	const labelWrapperClasses = [styles.toggle_label_wrapper, styles[`toggle_label_wrapper_${labelPosition}`]]
		.filter(Boolean)
		.join(' ');

	const switchClasses = [
		styles.toggle_switch,
		styles[`toggle_switch_${size}`],
		checked ? styles.toggle_switch_checked : '',
		disabled ? styles.toggle_switch_disabled : '',
	]
		.filter(Boolean)
		.join(' ');

	const sliderClasses = [
		styles.toggle_slider,
		styles[`toggle_slider_${size}`],
		checked ? styles.toggle_slider_checked : '',
	]
		.filter(Boolean)
		.join(' ');

	// Render readOnly mode as text
	if (readOnly) {
		return (
			<div className={wrapperClasses} data-testid={id ? `toggle-${id}` : 'toggle-switch'}>
				{label && (
					<span className={styles.toggle_label_text}>
						{label}
						{required && <span className={styles.required_asterisk}>*</span>}
					</span>
				)}
				<span className={styles.toggle_readonly_value} data-testid={id ? `toggle-value-${id}` : 'toggle-value'}>
					{checked ? 'Yes' : 'No'}
				</span>
			</div>
		);
	}

	return (
		<div className={wrapperClasses}>
			<Switch.Group>
				<div className={labelWrapperClasses}>
					{label && labelPosition === 'left' && (
						<Switch.Label className={styles.toggle_label_text}>
							{label}
							{required && <span className={styles.required_asterisk}>*</span>}
						</Switch.Label>
					)}
					<Switch
						as="span"
						checked={checked}
						onChange={onChange}
						disabled={disabled}
						className={switchClasses}
						aria-label={ariaLabel || label}
						id={id}
					>
						<span className={sliderClasses} />
					</Switch>
					{label && labelPosition === 'right' && (
						<Switch.Label className={styles.toggle_label_text}>
							{label}
							{required && <span className={styles.required_asterisk}>*</span>}
						</Switch.Label>
					)}
				</div>
			</Switch.Group>
		</div>
	);
};

export default ToggleSwitch;
