# Common components
Here are the pre-defined components that can be used across the frontend application.
ALWAYS use these over the default HeadlessUI ones if available.

## Button.tsx
A reusable button component that can be customized with different styles and actions.

Props:
```
@param text - Button text content (optional, deprecated - use children instead)
@param children - Button content (preferred over text prop)
@param icon - Icon component to display (optional)
@param iconPosition - Position of icon when both text and icon are provided ('left' | 'right')
@param textColor - Custom text color (overrides action colors)
@param backgroundColor - Custom background color (overrides action colors)
@param variant - Visual style variant ('full' | 'outlined' | 'text')
@param action - Action type that determines default colors ('regular' | 'delete' | 'success' | 'warning' | 'info')
@param className - Additional CSS classes
@param title - Tooltip text
@param ...rest - All other standard button HTML attributes
```

## DataGrid.tsx
A flexible data grid component for displaying tabular data with support for custom columns, actions, and loading states.

Props:
```
- `data` - Array of data items to display in the grid
- `columns` - Array of DataGridColumn:
    - `key` - The property key from data item to display
    - `label` - Column header text
    - `formatter` - Optional function to format cell values
    - `className` - Optional CSS class for table cells
    - `headerClassName` - Optional CSS class for header cells
- `actions` - Optional array of DataGridAction (action buttons) to display for each row:
    - `key` - Unique identifier for the action
    - `icon` - Icon component to display
    - `label` - Action label (used as title)
    - `onClick` - Callback function when action is clicked
    - `isEnabled` - Optional function to conditionally enable/disable action
    - `className` - Optional CSS class for action button
    - `variant` - Action type ('edit' | 'view' | 'delete' | 'add' | 'create' | 'copy' | 'duplicate' | 'export' | 'print' | 'activate' | 'deactivate' | 'enable' | 'disable' | 'approve' | 'reject' | 'submit' | 'cancel' | 'refresh' | 'search' | 'filter' | 'sort' | 'danger' | 'remove' | 'warning' | 'success' | 'info')
- `loading` - Boolean flag to show loading state (default: false)
- `emptyMessage` - Message to display when no data is available (default: 'No data found')
- `loadingMessage` - Message to display during loading (default: 'Loading...')
- `keyExtractor` - Function to generate unique key for each row
```

## DataPagination.tsx
A pagination component to navigate through pages of data. MUST ALWAYS BE USED WITH DataGrid!

Props:
```
- currentPage - Current active page (0-based index)
- totalPages - Total number of pages available
- totalElements - Total number of records/items
- pageSize - Number of items displayed per page
- onPageChange - Callback function when page is changed (receives 0-based page number)
- onPageSizeChange - Callback function when page size is changed
- pageSizeOptions - Optional array of available page size options (default: [10, 20, 50, 100])
- disabled - Optional boolean to disable all pagination controls (default: false)
- recordLabel - Optional label for records (default: 'records')
```

## FilterControls.tsx
A reusable filter controls component for building search/filter interfaces with multiple input fields.
Supports text, number, and select input types with validation, and displays active filter tags.

FilterField - Configuration for each filter field:
```
- key - Unique identifier for the field
- label - Display label for the field
- type - Input type ('text' | 'select' | 'number')
- placeholder - Optional placeholder text
- validation - Optional validation function (value: string) => boolean
- maxLength - Optional maximum input length
- options - Optional array of {value, label} for select type
```

Props:
```
- fields - Array of FilterField configurations
- values - Record of current filter values (key -> value)
- onValueChange - Callback when a filter value changes (key, value) => void
- onApplyFilter - Callback when filter is applied (filters) => void
- onClearFilter - Callback when filters are cleared
- disabled - Optional boolean to disable all controls (default: false)
- additionalActions - Optional ActionButton[] for extra actions (e.g. filtering, toggles, add actions, refresh, etc.)
```

## GlobalActionsToolbar.tsx
A toolbar component for displaying grouped action buttons, typically used at the top of pages or sections.
Supports primary and secondary action groups with customizable styling.

ActionButton - Configuration for each action button:
```
- key - Unique identifier for the action
- label - Button text
- icon - Optional icon component to display
- onClick - Callback function when button is clicked
- disabled - Optional boolean to disable the button
- className - Optional additional CSS classes
- variant - Button color variant ('primary' | 'secondary' | 'success' | 'danger')
- actionType - Button action type (maps to Button's action prop)
- buttonStyling - Button variant styling (maps to Button's variant prop)
- iconPosition - Position of icon ('left' | 'right')
```

Props:
```
- primaryActions - Array of ActionButton for primary actions (displayed first)
- secondaryActions - Optional array of ActionButton for secondary actions
- disabled - Optional boolean to disable all buttons (default: false)
```

## Icon.tsx
A reusable icon wrapper component for consistent icon usage across the application.
Provides predefined sizes and colors for Heroicons.

Props:
```
- icon - The Heroicon component to render (React.ElementType)
- className - Optional additional CSS classes
- size - Predefined size ('sm' | 'md' | 'lg' | 'xl') (default: 'md')
- color - Predefined color ('primary' | 'secondary' | 'danger' | 'warning' | 'success' | 'info') (optional)
- ariaHidden - Whether icon should be hidden from screen readers (default: true)
```

# Form

## Form.tsx
A flexible form component for building forms with field configurations or grouped sections.
Lays fields out in a responsive grid (1 column on mobile, 2 at 640px, 3 at 1024px) automatically,
with section-based organization and external validation error handling.

FormSection - Configuration for form sections:
```
- key - Unique identifier for the section
- title - Optional section title
- description - Optional section description
- fields - Array of FieldConfig for fields in this section
- disabled - Optional boolean to disable all fields in this section
```

FieldConfig - Union type for field configurations (TextFieldConfig | SelectFieldConfig | DateFieldConfig).
All field types share these base properties:
```
- key - Unique identifier for the field (used as key in values object)
- label - Optional label text displayed above the field
- placeholder - Optional placeholder text
- disabled - Optional boolean to disable the field
- required - Optional boolean to mark field as required
- description - Optional description text displayed below the field
```

TextFieldConfig:
```
- type - 'text' | 'email' | 'password' | 'number' | 'search' | 'tel' | 'url'
- button - Optional ActionButton rendered inside the field (e.g. an F4-style lookup/prompt)
```

SelectFieldConfig:
```
- type - 'select'
- options - Array of { value: string, label: string }
```

DateFieldConfig:
```
- type - 'date'
- minDate - Optional minimum selectable date (Date)
- maxDate - Optional maximum selectable date (Date)
- dateFormat - Optional date format string (e.g., 'dd-MM-yyyy')
```

Props:
```
- fields - Array of FieldConfig (use for simple flat forms)
- sections - Array of FormSection (use for grouped/sectioned forms)
- values - Record of current field values (key -> string | number | Date | null)
- onValueChange - Callback when a field value changes (key, value) => void
- onSubmit - Optional form submit handler
- disabled - Optional boolean to disable all fields (default: false)
- className - Optional additional CSS classes
- errors - Optional Record of validation errors (field key -> error message)
- hideOptional - Optional boolean to hide non-required empty fields when disabled (default: false)
```

## Input
A collection of input components for fields. Uses HeadlessUI under the hood.

### TextInput.tsx
Text input component extending HeadlessUI Input with label, icon, and error support.

Props:
```
- label - Optional label text displayed above the input
- icon - Optional icon component displayed on the left side
- error - Optional error message displayed below the input
- description - Optional description text displayed below the input
- button - Optional ActionButton to display a button on the right side of the input
- required - Optional boolean to display red asterisk (*) for required fields
- readOnly - Optional boolean to render value as text instead of disabled input
- className - Optional additional CSS classes
- ...rest - All standard HTML input attributes (type, value, onChange, placeholder, disabled, etc.)
```

### SelectInput.tsx
Select dropdown component extending HeadlessUI Select with label and error support.

Props:
```
- label - Optional label text displayed above the select
- error - Optional error message displayed below the select
- description - Optional description text displayed below the select
- required - Optional boolean to display red asterisk (*) for required fields
- readOnly - Optional boolean to render selected value as text instead of disabled select
- className - Optional additional CSS classes
- children - Option elements to render inside the select
- ...rest - All standard HTML select attributes (value, onChange, disabled, etc.)
```

### DateInput.tsx
Date picker input component wrapping react-datepicker with label and error support.

Props:
```
- label - Optional label text displayed above the input
- error - Optional error message displayed below the input
- description - Optional description text displayed below the input
- value - The selected date value (Date | null)
- onChange - Callback function when date changes (receives Date | null)
- minDate - Optional minimum selectable date
- maxDate - Optional maximum selectable date
- dateFormat - Optional date format string (ex: 'dd-MM-yyyy')
- required - Optional boolean to display red asterisk (*) for required fields
- readOnly - Optional boolean to render date as text instead of disabled date picker
- className - Optional additional CSS classes
- disabled - Optional boolean to disable the input
```

### DateDisplay.tsx
Text component to display formatted date values.

Props:
```
- value - The date value to display as a string (string | Date)
- format - Optional date format string (ex: 'dd-MM-yyyy')
```

## ToggleSwitch.tsx
A reusable toggle/switch control component based on Headless UI Switch.
Provides an accessible on/off toggle with customizable label positions and sizes.

Props:
```
- checked - Whether the toggle is checked/on (boolean)
- onChange - Callback when toggle state changes (receives boolean)
- label - Optional label text to display next to the toggle
- labelPosition - Position of the label relative to the toggle ('left' | 'right') (default: 'right')
- disabled - Optional boolean to disable the toggle (default: false)
- size - Size variant of the toggle ('small' | 'medium' | 'large') (default: 'medium')
- className - Optional additional CSS classes
- aria-label - Accessible name for the toggle (required if no label provided)
- id - Optional ID for the toggle element
```

## SearchControl.tsx
A reusable search control component that manages search term state internally and triggers callbacks only on explicit actions (Enter key or Search button).

Props:
```
- onSearch - Callback function triggered only on Enter key or Search button click (receives search term)
- placeholder - Optional placeholder text for the input (default: 'Search...')
- disabled - Optional boolean to disable the control (default: false)
- label - Optional label text to display above the input
- initialValue - Optional initial search term value (default: '')
```

## LoadingSpinner.tsx
A reusable loading spinner component with multiple size and color variants.
Supports centered positioning, full-screen overlay mode, and optional loading text.

Props:
```
- size - Size of the spinner ('small' | 'medium' | 'large' | 'xlarge') (default: 'medium')
- variant - Color variant ('primary' | 'secondary' | 'white' | 'inherit') (default: 'primary')
- text - Optional text to display below the spinner
- centered - Whether to center the spinner in its container (default: false)
- overlay - Whether to show as a full-screen overlay (default: false)
- className - Optional additional CSS classes
- ariaLabel - Accessible label for screen readers (default: 'Loading')
```

## PageLayout.tsx
A reusable page layout skeleton component that provides consistent structure for all pages with automatic Back button, message display, and action toolbar integration.

**CRITICAL**: This component should be used for ALL page components to ensure consistency.

PageMessage - Message object for notifications:
```
- text - The message text to display
- type - The type of message ('success' | 'error' | 'warning' | 'info')
```

Props:
```
- pageTitle - The main title displayed at the top of the page (required)
- pageDetails - Optional additional details or description about the page
- headerButtons - Optional array of ActionButton for the header toolbar
- children - The main content to render in the page body (required)
- className - Optional CSS class name for custom styling
- isLoading - Optional boolean for loading state (disables buttons)
- message - Optional PageMessage object with type and text for displaying notifications
```

**Key Features**:
- Automatic Back button that's always in a consistent location (last button on the right)
- Integrated message display system with 4 types (success, error, warning, info)
- GlobalActionsToolbar integration for action buttons
- Loading state support to disable all buttons
- Consistent page structure across the entire application

**Usage Examples**:

Basic usage:
```typescript
<PageLayout pageTitle="User Management">
  <DataGrid data={users} columns={columns} />
</PageLayout>
```

With details:
```typescript
<PageLayout
  pageTitle="Employee Directory"
  pageDetails="View and manage all employee records"
>
  <DataGrid data={employees} columns={columns} />
</PageLayout>
```

With action buttons:
```typescript
const headerButtons = [
  {
    key: 'add',
    label: 'Add User',
    icon: PlusIcon,
    onClick: handleAdd,
    variant: 'primary',
    actionType: 'success'
  },
  {
    key: 'refresh',
    label: 'Refresh',
    icon: ArrowPathIcon,
    onClick: handleRefresh,
    variant: 'secondary',
    actionType: 'regular'
  }
];

<PageLayout
  pageTitle="User Management"
  headerButtons={headerButtons}
>
  <DataGrid data={users} columns={columns} />
</PageLayout>
```

With message display:
```typescript
const [message, setMessage] = useState<PageMessage | undefined>();

const handleSave = async () => {
  try {
    await saveData();
    setMessage({ text: 'Data saved successfully', type: 'success' });
  } catch (error) {
    setMessage({ text: 'Failed to save data', type: 'error' });
  }
};

<PageLayout
  pageTitle="User Form"
  message={message}
>
  <Form fields={fields} values={values} onValueChange={handleChange} />
</PageLayout>
```

**Important Notes**:
- The Back button is automatically added and always appears last (rightmost position)
- The Back button uses the useNavigation hook to handle navigation properly
- Message display appears between the header card and content card for visibility
- HeaderButtons should NOT include a Back button (it's added automatically)
- Use message prop instead of creating custom success/error displays

## Dialog
A collection of components for creating modal dialogs.

### Pre-made dialog components:
Here are pre-defined components for common dialog types that must be used before creating custom dialogs.

#### ConfirmationDialog.tsx
A dialog component for confirming user actions with customizable title and message.

Props:
```
- isOpen - Boolean to control dialog visibility
- onClose - Callback function when dialog is closed
- title - Dialog title text
- message - Confirmation message to display
- confirmText - Text for confirm button (default: 'Confirm')
- cancelText - Text for cancel button (default: 'Cancel')
- onConfirm - Callback function when confirm button is clicked
- variant - Visual style variant ('warning' | 'danger' | 'info') (default: 'warning')
- size - Dialog size ('sm' | 'md' | 'lg') (default: 'md')
- children - Optional custom content to display below the message
```

### Custom Dialog components:
For custom dialog implementations, the following base components must always be used.

#### DialogPanel.tsx
Main dialog wrapper component with backdrop and positioning. Wraps HeadlessUI Dialog.

Props:
```
- isOpen - Boolean to control dialog visibility
- onClose - Callback function when dialog is closed
- size - Dialog size ('sm' | 'md' | 'lg' | 'xl') (default: 'md')
- children - Dialog content (typically DialogHeader, DialogContent, DialogFooter)
- className - Optional additional CSS classes
```

#### DialogHeader.tsx
Header section for dialogs with optional icon, title, extra buttons, and close button.

Props:
```
- icon - Optional icon component to display
- title - Dialog titlef (string or ReactNode)
- extraButtons - Optional additional buttons to display before close button
- onClose - Callback function when close button is clicked
```

#### DialogContent.tsx
Main content area of the dialog.

Props:
```
- children - Content to display in the dialog body
```

#### DialogFooter.tsx
Footer section for dialogs, typically containing action buttons.

Props:
```
- children - Footer content (typically Button components)
- className - Optional additional CSS classes
```
