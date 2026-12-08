# LoadingSpinner Component

A reusable loading spinner component with multiple size and color variants, built with React, TypeScript, and CSS Modules.

## Features

- **Multiple Sizes**: `small`, `medium`, `large`, `xlarge`
- **Color Variants**: `primary`, `secondary`, `white`, `inherit`
- **Optional Text**: Display loading text below the spinner
- **Centered Layout**: Automatically center the spinner in its container
- **Overlay Mode**: Full-screen overlay with semi-transparent background
- **Accessible**: Includes ARIA labels and screen reader support
- **Smooth Animation**: CSS-based circular animation

## Usage

### Basic Usage

```tsx
import LoadingSpinner from '@/components/common/LoadingSpinner';

function MyComponent() {
  return <LoadingSpinner />;
}
```

### With Text

```tsx
<LoadingSpinner text="Loading data..." />
```

### Different Sizes

```tsx
<LoadingSpinner size="small" />
<LoadingSpinner size="medium" />
<LoadingSpinner size="large" />
<LoadingSpinner size="xlarge" />
```

### Color Variants

```tsx
<LoadingSpinner variant="primary" />
<LoadingSpinner variant="secondary" />
<LoadingSpinner variant="white" />
<LoadingSpinner variant="inherit" />
```

### Centered in Container

```tsx
<LoadingSpinner centered />
```

### Full-Screen Overlay

```tsx
{isLoading && <LoadingSpinner overlay text="Loading..." />}
```

### In a Button

```tsx
<Button disabled={isLoading}>
  {isLoading ? <LoadingSpinner size="small" variant="white" /> : 'Submit'}
</Button>
```

### Custom Styling

```tsx
<LoadingSpinner className="my-custom-class" />
```

### Custom Aria Label

```tsx
<LoadingSpinner ariaLabel="Fetching user data" />
```

## Props

| Prop | Type | Default | Description |
|------|------|---------|-------------|
| `size` | `'small' \| 'medium' \| 'large' \| 'xlarge'` | `'medium'` | Size of the spinner |
| `variant` | `'primary' \| 'secondary' \| 'white' \| 'inherit'` | `'primary'` | Color variant |
| `text` | `string` | `undefined` | Optional text to display below spinner |
| `centered` | `boolean` | `false` | Center the spinner in its container |
| `overlay` | `boolean` | `false` | Show as full-screen overlay |
| `className` | `string` | `''` | Additional CSS classes |
| `ariaLabel` | `string` | `'Loading'` | Accessible label for screen readers |

## Examples

### Loading State in a Page

```tsx
function UserListPage() {
  const [isLoading, setIsLoading] = useState(true);
  const [users, setUsers] = useState([]);

  useEffect(() => {
    fetchUsers().then(data => {
      setUsers(data);
      setIsLoading(false);
    });
  }, []);

  if (isLoading) {
    return <LoadingSpinner centered text="Loading users..." />;
  }

  return <UserList users={users} />;
}
```

### Inline Loading in a Card

```tsx
function DataCard() {
  const [isRefreshing, setIsRefreshing] = useState(false);

  return (
    <div className="card">
      <div className="card-header">
        <h2>Data</h2>
        {isRefreshing && <LoadingSpinner size="small" />}
      </div>
      <div className="card-content">
        {/* Card content */}
      </div>
    </div>
  );
}
```

### Global Loading Overlay

```tsx
function App() {
  const [isGlobalLoading, setIsGlobalLoading] = useState(false);

  return (
    <>
      {isGlobalLoading && (
        <LoadingSpinner 
          overlay 
          size="large" 
          text="Processing your request..." 
        />
      )}
      <MainContent />
    </>
  );
}
```

## Accessibility

The component includes:
- `role="status"` for screen readers
- `aria-label` attribute (customizable)
- Visually hidden text for screen readers
- Semantic HTML structure

## Styling

The component uses CSS Modules for scoped styling and respects the project's CSS custom properties:
- `--primary-color` for the primary variant
- `--secondary-color` for the secondary variant

You can override styles by passing a `className` prop or by targeting the component's CSS classes in your own stylesheets.
