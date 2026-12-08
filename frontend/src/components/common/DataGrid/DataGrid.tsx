import React from 'react';
import Button from '../Button/Button';
import styles from "./DataGrid.module.css";

/**
 * Data Grid component types
 */
export interface DataGridColumn<T> {
  key: keyof T;
  label: string;
  formatter?: (value: any, item: T) => React.ReactNode;
  className?: string;
  headerClassName?: string;
}

export interface DataGridAction<T> {
  key: string;
  icon: React.ElementType;
  label: string;
  onClick: (item: T) => void;
  isEnabled?: (item: T) => boolean;
  className?: string;
  variant?:
  | 'edit' | 'view' | 'delete' | 'add' | 'create'
  | 'copy' | 'duplicate' | 'export' | 'print'
  | 'activate' | 'deactivate' | 'enable' | 'disable'
  | 'approve' | 'reject' | 'submit' | 'cancel'
  | 'refresh' | 'search' | 'filter' | 'sort'
  | 'danger' | 'remove'
  | 'warning'
  | 'success'
  | 'info';
}

export interface DataGridProps<T> {
  data: T[];
  columns: DataGridColumn<T>[];
  actions?: DataGridAction<T>[];
  loading?: boolean;
  emptyMessage?: string;
  loadingMessage?: string;
  keyExtractor: (item: T, index: number) => string | number;
}

const DataGrid = <T,>({
  data,
  columns,
  actions = [],
  loading = false,
  emptyMessage = 'No data found',
  loadingMessage = 'Loading...',
  keyExtractor
}: DataGridProps<T>) => {
  const getButtonAction = (variant: string = 'edit'): 'regular' | 'delete' | 'success' | 'warning' | 'info' => {
    const actionMap: Record<string, 'regular' | 'delete' | 'success' | 'warning' | 'info'> = {
      // Delete/Danger actions
      delete: 'delete',
      danger: 'delete',
      remove: 'delete',
      reject: 'delete',

      // Success actions
      success: 'success',
      approve: 'success',
      activate: 'success',
      enable: 'success',
      view: 'success',
      add: 'success',
      create: 'success',

      // Warning actions
      warning: 'warning',
      deactivate: 'warning',
      disable: 'warning',

      // Info actions
      info: 'info',

      // Default to regular for all others
      edit: 'regular',
      copy: 'regular',
      duplicate: 'regular',
      export: 'regular',
      print: 'regular',
      submit: 'regular',
      cancel: 'regular',
      refresh: 'regular',
      search: 'regular',
      filter: 'regular',
      sort: 'regular'
    };
    return actionMap[variant] || 'regular';
  };

  const handleActionClick = (action: DataGridAction<T>, item: T): void => {
    if (!action.isEnabled || action.isEnabled(item)) {
      action.onClick(item);
    }
  };

  if (loading) {
    return (
      <div className={styles.data_grid_container} data-testid="data-grid-container">
        <div className={styles.loading_spinner} data-testid="data-grid-loading">
          {loadingMessage}
        </div>
      </div>
    );
  }

  if (data == null || !Array.isArray(data) || data.length === 0) {
    return (
      <div className={styles.data_grid_container} data-testid="data-grid-container">
        <div className={styles.empty_state} data-testid="data-grid-empty">
          {emptyMessage}
        </div>
      </div>
    );
  }

  return (
    <div className={styles.data_grid_container} data-testid="data-grid-container">
      <table className={styles.data_grid} data-testid="data-grid-table">
        <thead>
          <tr>
            {actions.length > 0 && (
              <th className={styles.actions_header}>Actions</th>
            )}
            {columns.map((column: DataGridColumn<T>) => (
              <th
                key={String(column.key)}
                className={column.headerClassName || ''}
              >
                {column.label}
              </th>
            ))}
          </tr>
        </thead>
        <tbody>
          {data.map((item: T, index: number) => (
            <tr key={keyExtractor(item, index)} data-testid={`data-grid-row-${keyExtractor(item, index)}`}>
              {actions.length > 0 && (
                <td className={styles.actions_cell}>
                  <div className={styles.actions_container}>
                    {actions.map((action: DataGridAction<T>) => {
                      const isEnabled: boolean = !action.isEnabled || action.isEnabled(item);
                      return (
                        <Button
                          key={action.key}
                          icon={action.icon}
                          variant="outlined"
                          action={getButtonAction(action.variant)}
                          onClick={() => handleActionClick(action, item)}
                          disabled={!isEnabled}
                          title={action.label}
                          className={action.className || ''}
                          data-testid={`row-action-${action.key}-${keyExtractor(item, index)}`}
                        />
                      );
                    })}
                  </div>
                </td>
              )}
              {columns.map((column: DataGridColumn<T>) => (
                <td
                  key={String(column.key)}
                  className={column.className || ''}
                >
                  {column.formatter
                    ? column.formatter(item[column.key], item)
                    : String(item[column.key] || '')
                  }
                </td>
              ))}
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
};

export default DataGrid;
export { DataGrid };
