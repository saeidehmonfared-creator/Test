import React, {useState, useCallback, useMemo} from 'react';
import {MagnifyingGlassIcon, XMarkIcon} from '@heroicons/react/24/outline';
import styles from './FilterControls.module.css';
import TextInput from "../Input/TextInput/TextInput.tsx";
import SelectInput from "../Input/SelectInput/SelectInput.tsx";
import GlobalActionsToolbar, {ActionButton} from "../GlobalActionsToolbar/GlobalActionsToolbar.tsx";

/**
 * Filter Controls component types
 */
export interface FilterField {
    key: string;
    label: string;
    type: 'text' | 'select' | 'number';
    placeholder?: string;
    validation?: (value: string) => boolean;
    maxLength?: number;
    options?: { value: string; label: string }[];
}

export interface FilterControlsProps {
    fields: FilterField[];
    values: Record<string, string>;
    onValueChange: (key: string, value: string) => void;
    onApplyFilter: (filters: Record<string, string>) => void;
    onClearFilter: () => void;
    disabled?: boolean;
    additionalActions?: ActionButton[];
}

const FilterControls: React.FC<FilterControlsProps> = ({
                                                           fields,
                                                           values,
                                                           onValueChange,
                                                           onApplyFilter,
                                                           onClearFilter,
                                                           disabled = false,
                                                           additionalActions
                                                       }) => {
    const [localValues, setLocalValues] = useState<Record<string, string>>(values);

    const handleValueChange = useCallback((key: string, value: string): void => {
        setLocalValues(prev => ({...prev, [key]: value}));
        onValueChange(key, value);
    }, [onValueChange]);

    const handleApplyFilter = useCallback((): void => {
        if (!disabled) {
            onApplyFilter(localValues);
        }
    }, [onApplyFilter, localValues, disabled]);

    const handleClearFilter = useCallback((): void => {
        if (!disabled) {
            const clearedValues = Object.keys(localValues).reduce((acc, key) => {
                acc[key] = '';
                return acc;
            }, {} as Record<string, string>);
            setLocalValues(clearedValues);
            Object.keys(clearedValues).forEach(key => onValueChange(key, ''));
            onClearFilter();
        }
    }, [onClearFilter, localValues, onValueChange, disabled]);

    const handleKeyDown = useCallback((e: React.KeyboardEvent): void => {
        if (e.key === 'Enter' && !disabled) {
            handleApplyFilter();
        }
    }, [handleApplyFilter, disabled]);

    const validateField = (field: FilterField, value: string): boolean => {
        if (!field.validation) return true;
        return field.validation(value);
    };

    const isAnyFieldFilled = Object.values(localValues).some(value => value.trim() !== '');

    const primaryActions: ActionButton[] = useMemo(() => [
        {
            key: 'search',
            label: 'Search',
            icon: MagnifyingGlassIcon,
            onClick: handleApplyFilter,
            disabled: disabled,
            variant: 'primary'
        },
        {
            key: 'clear',
            label: 'Clear',
            icon: XMarkIcon,
            onClick: handleClearFilter,
            disabled: disabled || !isAnyFieldFilled,
            variant: 'danger',
            buttonStyling: 'outlined'
        }
    ], [handleApplyFilter, handleClearFilter, disabled, isAnyFieldFilled]);

    return (
        <div className={styles.global_actions_toolbar} data-testid="filter-controls">
            <div className={styles.flex_container}>
                {fields.map((field: FilterField) => (
                    <div key={field.key} className={styles.filter_group}>
                        <div className={styles.input_container}>
                            {field.type === 'select' ? (
                                <div>
                                    <SelectInput
                                        id={field.key}
                                        value={localValues[field.key] || ''}
                                        onChange={(e) => handleValueChange(field.key, e.target.value)}
                                        disabled={disabled}
                                        label={field.label}
                                    >
                                        <option value="">{field.placeholder || 'Select...'}</option>
                                        {field.options?.map((option: { value: string; label: string }) => (
                                            <option key={option.value} value={option.value}>
                                                {option.label}
                                            </option>
                                        ))}
                                    </SelectInput>
                                </div>
                            ) : (
                                <TextInput
                                    id={field.key}
                                    label={field.label}
                                    type={field.type}
                                    value={localValues[field.key] || ''}
                                    onChange={(e) => handleValueChange(field.key, e.target.value)}
                                    onKeyDown={handleKeyDown}
                                    className={`${styles.filter_input} ${
                                        !validateField(field, localValues[field.key] || '') ? styles.invalid : ''
                                    }`}
                                    placeholder={field.placeholder}
                                    disabled={disabled}
                                    maxLength={field.maxLength}
                                    error={!validateField(field, localValues[field.key] || '') && localValues[field.key] ? `Please enter a valid ${field.label.toLowerCase()}` : undefined}
                                />
                            )}
                        </div>
                    </div>
                ))}
            </div>

            <div className={styles.toolbar_wrapper}>
                <GlobalActionsToolbar
                    primaryActions={primaryActions}
                    secondaryActions={additionalActions}
                    disabled={disabled}
                />
            </div>

            <div className={styles.active_filters_container}>
                {isAnyFieldFilled && (
                    <div className={styles.active_filters_list}>
                        {Object.entries(localValues).map(([key, value]: [string, string]) => {
                            if (!value.trim()) return null;
                            const field: FilterField | undefined = fields.find(f => f.key === key);
                            return (
                                <span key={key} className={styles.filter_tag} data-testid={`filter-tag-${key}`}>
                                    {field?.label}: <span className={styles.filter_tag_value}>{value}</span>
                                </span>
                            );
                        })}
                    </div>
                )}
            </div>
        </div>
    );
};

export default FilterControls;
