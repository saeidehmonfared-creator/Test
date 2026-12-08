import React from 'react';
import styles from './Button.module.css';

/**
 * Button component types
 */
export type ButtonVariant = 'full' | 'outlined' | 'text';
export type ButtonAction = 'regular' | 'delete' | 'success' | 'warning' | 'info';
export type IconPosition = 'left' | 'right';

export interface ButtonProps extends React.ButtonHTMLAttributes<HTMLButtonElement> {
    text?: string;
    children?: React.ReactNode;
    icon?: React.ElementType;
    iconPosition?: IconPosition;
    textColor?: string;
    backgroundColor?: string;
    variant?: ButtonVariant;
    action?: ButtonAction;
    className?: string;
    title?: string;
    /** Stable test selector — passed through to the underlying <button> element via ...rest */
    'data-testid'?: string;
}

/**
 * Reusable Button component with support for icons, variants, actions, and custom colors
 *
 * @param text - Button text content (optional, deprecated - use children instead)
 * @param children - Button content (preferred over text prop)
 * @param icon - Icon component to display (optional)
 * @param iconPosition - Position of icon when both text and icon are provided ('left' | 'right')
 * @param textColor - Custom text color (overrides action colors)
 * @param backgroundColor - Custom background color (overrides action colors)
 * @param variant - Visual style variant ('full' | 'outlined' | 'text')
 * @param action - Action type that determines default colors ('regular' | 'delete' | 'success' | 'warning' | 'info')
 * @param className - Additional CSS classes
 * @param title - Tooltip text
 * @param ...rest - All other standard button HTML attributes
 */
const Button: React.FC<ButtonProps> = ({
  text,
  children,
  icon: IconComponent,
  iconPosition = 'left',
  textColor,
  backgroundColor,
  variant = 'full',
  action = 'regular',
  className = '',
  title,
  ...rest
}) => {
    // Use children if provided, otherwise fall back to text prop
    const content = children ?? text;

    // Determine if this is an icon-only button
    const isIconOnly = IconComponent && !content;

    // Build class names
    const classes = [
        styles.btn_base,
        styles[`btn_${variant}`],
        styles[`btn_action_${action}`],
        isIconOnly ? styles.btn_icon_only : '',
        IconComponent && content ? styles[`btn_with_icon_${iconPosition}`] : '',
        (textColor || backgroundColor) ? styles.btn_custom_colors : '',
        className
    ].filter(Boolean).join(' ');

    // Build custom CSS variables for color overrides
    const customStyles: Record<string, string> = {};
    if (textColor) {
        customStyles['--btn-text-color'] = textColor;
    }
    if (backgroundColor) {
        customStyles['--btn-bg-color'] = backgroundColor;
    }

    return (
        <button
            className={classes}
            title={title}
            style={Object.keys(customStyles).length > 0 ? (customStyles as React.CSSProperties) : undefined}
            {...rest}
        >
            {IconComponent && <IconComponent className={styles.btn_icon} />}
            {content && <span>{content}</span>}
        </button>
    );
};

export default Button;
