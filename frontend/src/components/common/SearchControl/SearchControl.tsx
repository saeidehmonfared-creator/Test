import React, { useState, useMemo } from 'react';
import { MagnifyingGlassIcon, XMarkIcon } from '@heroicons/react/24/outline';
import TextInput from '../Input/TextInput/TextInput';
import GlobalActionsToolbar, { ActionButton } from '../GlobalActionsToolbar/GlobalActionsToolbar';
import styles from './SearchControl.module.css';

export interface SearchControlProps {
  onSearch: (searchTerm: string) => void;
  placeholder?: string;
  disabled?: boolean;
  label?: string;
  initialValue?: string;
}

/**
 * SearchControl component - Reusable search input with explicit trigger
 * 
 * Key Features:
 * - Manages search term state internally
 * - Only calls onSearch on explicit actions (Enter key or Search button)
 * - Uses GlobalActionsToolbar for consistent button styling
 * 
 * @param onSearch - Callback triggered only on Enter key or Search button click
 * @param placeholder - Input placeholder text (default: "Search...")
 * @param disabled - Whether the search is disabled
 * @param label - Optional label text to display above input
 * @param initialValue - Initial search term value
 * 
 * @example
 * ```tsx
 * <SearchControl 
 *   onSearch={(term) => loadData(0, pageSize, term)} 
 *   placeholder="Search records..."
 * />
 * ```
 */
const SearchControl: React.FC<SearchControlProps> = ({
  onSearch,
  placeholder = 'Search...',
  disabled = false,
  label,
  initialValue = ''
}) => {
  const [searchTerm, setSearchTerm] = useState(initialValue);

  const handleSearch = () => {
    if (!disabled) {
      onSearch(searchTerm);
    }
  };

  const handleClear = () => {
    if (!disabled) {
      setSearchTerm('');
      onSearch('');
    }
  };

  const handleKeyDown = (e: React.KeyboardEvent) => {
    if (e.key === 'Enter' && !disabled) {
      handleSearch();
    }
  };

  const searchActions: ActionButton[] = useMemo(() => [
    {
      key: 'search',
      label: '',
      icon: MagnifyingGlassIcon,
      onClick: handleSearch,
      disabled: disabled,
      variant: 'primary'
    },
    {
      key: 'clear',
      label: '',
      icon: XMarkIcon,
      onClick: handleClear,
      disabled: disabled || !searchTerm,
      variant: 'danger',
      buttonStyling: 'outlined'
    }
  ], [handleSearch, handleClear, disabled, searchTerm]);

  return (
    <div className={styles.search_control} data-testid="search-control">
      <TextInput
        id="search-input"
        type="text"
        value={searchTerm}
        onChange={(e) => setSearchTerm(e.target.value)}
        onKeyDown={handleKeyDown}
        placeholder={placeholder}
        disabled={disabled}
        label={label}
        icon={MagnifyingGlassIcon}
      />
      <GlobalActionsToolbar
        primaryActions={searchActions}
        disabled={disabled}
      />
    </div>
  );
};

export default SearchControl;
export { SearchControl };
