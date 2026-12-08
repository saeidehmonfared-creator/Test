import React from 'react';
import TextInput from '../Input/TextInput/TextInput.tsx';
import SelectInput from '../Input/SelectInput/SelectInput.tsx';
import DateInput from '../Input/DateInput/DateInput.tsx';
import { ActionButton } from '../GlobalActionsToolbar/GlobalActionsToolbar.tsx';

// Base field configuration that all fields share
export interface BaseFieldConfig {
  key: string;
  label?: string;
  placeholder?: string;
  disabled?: boolean;
  required?: boolean;
  readOnly?: boolean;
  description?: string;
}

// Text field specific config
export interface TextFieldConfig extends BaseFieldConfig {
  type: 'text' | 'email' | 'password' | 'number' | 'search' | 'tel' | 'url';
  // Optional inline action button (e.g. a lookup/prompt), rendered inside the field by TextInput.
  button?: ActionButton;
}

// Select field specific config
export interface SelectOption {
  value: string;
  label: string;
}

export interface SelectFieldConfig extends BaseFieldConfig {
  type: 'select';
  options: SelectOption[];
}

// Date field specific config
export interface DateFieldConfig extends BaseFieldConfig {
  type: 'date';
  minDate?: Date;
  maxDate?: Date;
  dateFormat?: string;
}

// Union of all field config types - this is the main type for defining fields
export type FieldConfig = TextFieldConfig | SelectFieldConfig | DateFieldConfig;

// Props passed to internal render functions
interface RenderProps {
  value: string | number | Date | null | undefined;
  onChange: (value: string) => void;
  error?: string;
  disabled?: boolean;
  readOnly?: boolean;
}

// Internal render function for text-based inputs
function renderTextField(config: TextFieldConfig, props: RenderProps): React.ReactNode {
  return (
    <TextInput
      id={config.key}
      type={config.type}
      label={config.label}
      placeholder={config.placeholder}
      value={props.value as string ?? ''}
      onChange={(e) => props.onChange(e.target.value)}
      error={props.error}
      disabled={props.disabled || config.disabled}
      required={config.required}
      readOnly={props.readOnly || config.readOnly}
      button={config.button}
    />
  );
}

// Internal render function for select inputs
function renderSelectField(config: SelectFieldConfig, props: RenderProps): React.ReactNode {
  return (
    <SelectInput
      id={config.key}
      label={config.label}
      value={props.value as string ?? ''}
      onChange={(e) => props.onChange(e.target.value)}
      error={props.error}
      disabled={props.disabled || config.disabled}
      required={config.required}
      readOnly={props.readOnly || config.readOnly}
    >
      <option value="" disabled={config.required}>Select...</option>
      {config.options.map((option) => (
        <option key={option.value} value={option.value}>
          {option.label}
        </option>
      ))}
    </SelectInput>
  );
}

// Internal render function for date inputs
function renderDateField(config: DateFieldConfig, props: RenderProps): React.ReactNode {
  // Convert string value to Date if needed
  let dateValue: Date | null = null;
  if (props.value instanceof Date) {
    dateValue = props.value;
  } else if (typeof props.value === 'string' && props.value) {
    dateValue = new Date(props.value);
    if (isNaN(dateValue.getTime())) {
      dateValue = null;
    }
  }

  return (
    <DateInput
      id={config.key}
      label={config.label}
      value={dateValue}
      onChange={(date) => {
        // Serialize to yyyy-MM-dd using local time to avoid UTC offset shifting the date
        props.onChange(date ? `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')}` : '');
      }}
      error={props.error}
      disabled={props.disabled || config.disabled}
      required={config.required}
      readOnly={props.readOnly || config.readOnly}
      minDate={config.minDate}
      maxDate={config.maxDate}
      dateFormat={config.dateFormat}
    />
  );
}

// Render a field based on its config - used internally by Form
export function renderField(
  config: FieldConfig,
  props: RenderProps
): React.ReactNode {
  switch (config.type) {
    case 'select':
      return renderSelectField(config, props);
    case 'date':
      return renderDateField(config, props);
    default:
      return renderTextField(config, props);
  }
}