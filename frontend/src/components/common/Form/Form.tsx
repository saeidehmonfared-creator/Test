import React from 'react';
import { Field, Fieldset, Legend } from '@headlessui/react';
import styles from './Form.module.css';
import { FieldConfig, renderField } from './fields';

export interface FormSection {
  key: string;
  title?: string;
  description?: string;
  fields: FieldConfig[];
  disabled?: boolean;
}

export interface FormProps {
  fields?: FieldConfig[];
  sections?: FormSection[];
  values?: Record<string, string | number | Date | null>;
  onValueChange?: (key: string, value: string) => void;
  onSubmit?: (e: React.FormEvent<HTMLFormElement>) => void;
  disabled?: boolean;
  className?: string;
  errors?: Record<string, string>;
  hideOptional?: boolean;
}

const Form: React.FC<FormProps> = ({
  fields,
  sections,
  values = {},
  onValueChange,
  onSubmit,
  disabled = false,
  className = '',
  errors = {},
  hideOptional = false,
}) => {
  const handleSubmit = (e: React.FormEvent<HTMLFormElement>) => {
    e.preventDefault();
    onSubmit?.(e);
  };

  // Filter out fields that are disabled, not required and empty when hideOptional is true
  const isFieldVisible = (field: FieldConfig) => {
    if (!hideOptional) return true;
    if (!field.disabled || field.required) return true;

    const fieldValue = values[field.key];
    return fieldValue !== undefined && fieldValue !== null && fieldValue !== '';
  };

  const renderFieldItem = (field: FieldConfig, sectionDisabled?: boolean) => {
    const { key } = field;

    return (
      <Field key={key} data-testid={`form-field-${key}`}>
        {renderField(field, {
          value: values[key],
          onChange: (value: string) => onValueChange?.(key, value),
          error: errors[key],
          disabled: disabled || sectionDisabled,
          readOnly: hideOptional || field.readOnly,
        })}
      </Field>
    );
  };

  const renderFields = (fieldList: FieldConfig[], sectionDisabled?: boolean) => {
    const visibleFields = fieldList.filter(isFieldVisible);

    return (
      <div className={styles.form_grid}>
        {visibleFields.map((field) => renderFieldItem(field, sectionDisabled))}
      </div>
    );
  };

  const renderSection = (section: FormSection) => {
    const visibleFields = section.fields.filter(isFieldVisible);
    if (visibleFields.length === 0) return null;

    return (
      <Fieldset key={section.key} disabled={section.disabled} className={styles.form_section} data-testid={`form-section-${section.key}`}>
        {section.title && (
          <Legend className={styles.section_title}>{section.title}</Legend>
        )}
        {section.description && (
          <p className={styles.section_description}>{section.description}</p>
        )}
        {renderFields(section.fields, section.disabled)}
      </Fieldset>
    );
  };

  return (
    <form onSubmit={handleSubmit} className={className} data-testid="form">
      <Fieldset disabled={disabled} style={{ border: 'none' }}>
        {sections ? (
          <div className={styles.form_sections}>
            {sections.map(renderSection)}
          </div>
        ) : (
          fields && renderFields(fields)
        )}
      </Fieldset>
    </form>
  );
};

export default Form;
export { Form };
