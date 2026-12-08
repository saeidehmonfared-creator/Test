# PageLayout Component

A reusable page layout skeleton component that provides a consistent structure for pages throughout the application.

## Features

- **Consistent Page Structure**: Standardized header, action toolbar, and content area
- **Flexible Configuration**: Customizable title, type, details, and action buttons
- **Loading State Support**: Built-in loading state handling
- **Responsive Design**: Mobile-friendly layout that adapts to different screen sizes
- **Integration Ready**: Works seamlessly with existing components like GlobalActionsToolbar

## Props

| Prop | Type | Required | Default | Description |
|------|------|----------|---------|-------------|
| `pageTitle` | `string` | Yes | - | The main title displayed at the top of the page |
| `pageDetails` | `string` | No | - | Additional details or description about the page |
| `headerButtons` | `ActionButton[]` | No | `[]` | Array of action buttons to display in the header toolbar |
| `children` | `React.ReactNode` | Yes | - | The main content to render in the page body |
| `className` | `string` | No | `''` | Optional CSS class name for custom styling |
| `isLoading` | `boolean` | No | `false` | Whether the page is in a loading state |

## Usage

### Basic Usage

```tsx
import { PageLayout } from '../components/common/PageLayout';

const MyPage: React.FC = () => {
  return (
    <PageLayout pageTitle="My Page Title">
      <p>Your content goes here</p>
    </PageLayout>
  );
};
```

### With Details

```tsx
import { PageLayout } from '../components/common/PageLayout';

const UserListPage: React.FC = () => {
  return (
    <PageLayout
      pageTitle="User Management"
      pageDetails="View and manage all system users"
    >
      <DataGrid data={users} columns={columns} />
    </PageLayout>
  );
};
```

### With Action Buttons

```tsx
import { PageLayout } from '../components/common/PageLayout';
import { PlusIcon, ArrowPathIcon, ArrowUturnLeftIcon } from '@heroicons/react/24/outline';

const EmployeePage: React.FC = () => {
  const handleAdd = () => {
    // Add logic
  };

  const handleRefresh = () => {
    // Refresh logic
  };

  const handleBack = () => {
    // Back navigation logic
  };

  const headerButtons = [
    {
      key: 'add',
      label: 'Add Employee',
      icon: PlusIcon,
      onClick: handleAdd,
      variant: 'primary' as const,
      actionType: 'regular' as const
    },
    {
      key: 'refresh',
      label: 'Refresh',
      icon: ArrowPathIcon,
      onClick: handleRefresh,
      variant: 'secondary' as const,
      actionType: 'regular' as const
    },
    {
      key: 'back',
      label: 'Back',
      icon: ArrowUturnLeftIcon,
      onClick: handleBack,
      variant: 'secondary' as const,
      actionType: 'regular' as const
    }
  ];

  return (
    <PageLayout
      pageTitle="Employee Directory"
      pageDetails="Add, edit, or remove employee records"
      headerButtons={headerButtons}
    >
      <EmployeeForm />
    </PageLayout>
  );
};
```

### With Loading State

```tsx
import { PageLayout } from '../components/common/PageLayout';

const DataPage: React.FC = () => {
  const [isLoading, setIsLoading] = useState(false);

  const handleRefresh = () => {
    setIsLoading(true);
    // Fetch data...
    setIsLoading(false);
  };

  const headerButtons = [
    {
      key: 'refresh',
      label: 'Refresh',
      onClick: handleRefresh
    }
  ];

  return (
    <PageLayout
      pageTitle="Data View"
      headerButtons={headerButtons}
      isLoading={isLoading}
    >
      {isLoading ? <LoadingSpinner /> : <DataContent />}
    </PageLayout>
  );
};
```

## ActionButton Interface

The `headerButtons` prop accepts an array of `ActionButton` objects with the following structure:

```typescript
interface ActionButton {
  key: string;                    // Unique identifier
  label: string;                  // Button text
  icon?: React.ElementType;       // Optional icon component (from @heroicons/react)
  onClick: () => void;            // Click handler
  disabled?: boolean;             // Whether button is disabled
  className?: string;             // Optional CSS class
  variant?: 'primary' | 'secondary' | 'success' | 'danger';  // Button style variant
  actionType?: ButtonAction;      // Action type for styling
  iconPosition?: IconPosition;    // Icon position relative to text
}
```

## Styling

The component uses CSS modules for styling. The main styles are defined in [`PageLayout.module.css`](./PageLayout.module.css:1).

You can override styles by:
1. Passing a custom `className` prop
2. Using global CSS classes from [`index.css`](../../../index.css:1)
3. Modifying the CSS module file directly

## Integration with Existing Components

The PageLayout component is designed to work seamlessly with other common components:

- **GlobalActionsToolbar**: Automatically integrated for header buttons
- **DataGrid**: Perfect for list views
- **Form**: Ideal for maintenance pages
- **SearchControl**: Can be placed in the children content area
- **DataPagination**: Can be placed at the bottom of the content area

## Examples

See [`PageLayout.example.tsx`](./PageLayout.example.tsx:1) for complete working examples including:
- Basic usage
- With details and type
- With action buttons
- Complete example with loading state
- Nested content with multiple sections

## Migration Guide

To migrate existing pages to use PageLayout:

### Before:
```tsx
return (
  <>
    <div className="card">
      <div className="card-header">
        <h1 className="card-title">User List - Flat View</h1>
      </div>
      <div className="card-body">
        <GlobalActionsToolbar
          primaryActions={primaryActions}
          secondaryActions={secondaryActions}
        />
        <div className="mt-4" />
        <DataGrid data={users} columns={columns} />
      </div>
    </div>
  </>
);
```

### After:
```tsx
return (
  <PageLayout
    pageTitle="User List"
    headerButtons={[...primaryActions, ...secondaryActions]}
  >
    <DataGrid data={users} columns={columns} />
  </PageLayout>
);
```

## Best Practices

1. **Keep titles concise**: Use `pageTitle` for the main subject
2. **Use pageDetails sparingly**: Only add details when they provide valuable context
3. **Group related actions**: Place primary actions first, followed by secondary actions
4. **Consistent button variants**: Use 'primary' for main actions, 'secondary' for supporting actions
5. **Handle loading states**: Pass `isLoading` prop to disable buttons during async operations

## Accessibility

The component follows accessibility best practices:
- Semantic HTML structure with proper heading hierarchy
- Keyboard navigation support through button components
- Screen reader friendly with descriptive labels
- Focus management for interactive elements

## Browser Support

The component supports all modern browsers:
- Chrome (latest)
- Firefox (latest)
- Safari (latest)
- Edge (latest)
