import React from 'react';
import styles from './Icon.module.css';

/**
 * Icon component types
 */
export interface IconProps {
  icon: React.ElementType;
  className?: string;
  size?: 'sm' | 'md' | 'lg' | 'xl';
  color?: 'primary' | 'secondary' | 'danger' | 'warning' | 'success' | 'info';
  ariaHidden?: boolean;
  /** Stable test selector — passed through to the underlying SVG element */
  'data-testid'?: string;
}

export interface IconSizeConfig {
  sm: string;
  md: string;
  lg: string;
  xl: string;
}

export interface IconColorConfig {
  primary: string;
  secondary: string;
  danger: string;
  warning: string;
  success: string;
  info: string;
}

// Size configuration mapping
const SIZES: IconSizeConfig = {
  sm: 'icon_sm',
  md: 'icon_md',
  lg: 'icon_lg',
  xl: 'icon_xl'
};

// Color configuration mapping
const COLORS: IconColorConfig = {
  primary: 'icon_primary',
  secondary: 'icon_secondary',
  danger: 'icon_danger',
  warning: 'icon_warning',
  success: 'icon_success',
  info: 'icon_info'
};

/**
 * Reusable Icon component for consistent icon usage across the application
 * 
 * @param icon - The Heroicon component to render
 * @param className - Additional CSS classes to apply
 * @param size - Predefined size (sm, md, lg, xl)
 * @param color - Predefined color (primary, secondary, danger, warning, success, info)
 * @param ariaHidden - Whether the icon should be hidden from screen readers
 */
const Icon: React.FC<IconProps> = ({ 
  icon: IconComponent, 
  className = '', 
  size = 'md',
  color,
  ariaHidden = true,
  'data-testid': dataTestId,
}) => {
  // Get size class
  const sizeClass: string = styles[SIZES[size]];
  
  // Get color class (optional)
  const colorClass: string = color ? styles[COLORS[color]] : '';
  
  // Combine all classes
  const combinedClasses: string = [
    styles.icon_base,
    sizeClass,
    colorClass,
    className
  ].filter(Boolean).join(' ');

  return (
    <IconComponent 
      className={combinedClasses} 
      aria-hidden={ariaHidden ? 'true' : undefined}
      data-testid={dataTestId}
    />
  );
};

export default Icon;
export { Icon };
