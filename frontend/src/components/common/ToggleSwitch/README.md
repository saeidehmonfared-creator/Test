# ToggleSwitch Component

A reusable, accessible toggle switch component based on Headless UI Switch with multiple size variants and label positioning options.

## Features

- ✅ Built on Headless UI Switch for robust accessibility
- ✅ Fully accessible with keyboard navigation (Space/Enter to toggle)
- ✅ Three size variants: small, medium, large
- ✅ Label positioning (left or right)
- ✅ Disabled state support
- ✅ Smooth animations
- ✅ Focus indicators for keyboard navigation
- ✅ TypeScript support with full type definitions

## Basic Usage

```tsx
import { useState } from 'react';
import ToggleSwitch from '@/components/common/ToggleSwitch';

function MyComponent() {
  const [isEnabled, setIsEnabled] = useState(false);

  return (
    <ToggleSwitch
      checked={isEnabled}
      onChange={setIsEnabled}
      label="Enable notifications"
    />
  );
}
```

## Props

| Prop | Type | Default | Description |
|------|------|---------|-------------|
| `checked` | `boolean` | **required** | Whether the toggle is checked/on |
| `onChange` | `(checked: boolean) => void` | **required** | Callback when toggle state changes |
| `label` | `string` | `undefined` | Label text to display next to the toggle |
| `labelPosition` | `'left' \| 'right'` | `'right'` | Position of the label relative to the toggle |
| `disabled` | `boolean` | `false` | Whether the toggle is disabled |
| `size` | `'small' \| 'medium' \| 'large'` | `'medium'` | Size variant of the toggle |
| `className` | `string` | `''` | Additional CSS class name |
| `aria-label` | `string` | `undefined` | Accessible name (required if no label provided) |
| `id` | `string` | auto-generated | ID for the toggle input element |
| `required` | `boolean` | `false` | Whether the field is required (displays red asterisk) |
| `readOnly` | `boolean` | `false` | Whether the toggle is in read-only mode (displays as text) |

## Examples

### Different Sizes

```tsx
<ToggleSwitch
  checked={small}
  onChange={setSmall}
  label="Small toggle"
  size="small"
/>

<ToggleSwitch
  checked={medium}
  onChange={setMedium}
  label="Medium toggle"
  size="medium"
/>

<ToggleSwitch
  checked={large}
  onChange={setLarge}
  label="Large toggle"
  size="large"
/>
```

### Label Positioning

```tsx
<ToggleSwitch
  checked={enabled}
  onChange={setEnabled}
  label="Label on right"
  labelPosition="right"
/>

<ToggleSwitch
  checked={enabled}
  onChange={setEnabled}
  label="Label on left"
  labelPosition="left"
/>
```

### Disabled State

```tsx
<ToggleSwitch
  checked={true}
  onChange={() => {}}
  label="Disabled toggle"
  disabled={true}
/>
```

### Without Label (requires aria-label)

```tsx
<ToggleSwitch
  checked={enabled}
  onChange={setEnabled}
  aria-label="Toggle dark mode"
/>
```

### Required Field

```tsx
<ToggleSwitch
  checked={acceptTerms}
  onChange={setAcceptTerms}
  label="Accept terms and conditions"
  required={true}
/>
```

### Read-Only Mode

When in read-only mode, the toggle is displayed as text ("Yes" or "No") instead of an interactive switch:

```tsx
<ToggleSwitch
  checked={isActive}
  onChange={() => {}}
  label="Status"
  readOnly={true}
/>
// Displays: "Status Yes" (or "Status No" if checked is false)
```

### In a Form

```tsx
function SettingsForm() {
  const [settings, setSettings] = useState({
    notifications: true,
    darkMode: false,
    autoSave: true,
  });

  return (
    <form>
      <div style={{ display: 'flex', flexDirection: 'column', gap: '1rem' }}>
        <ToggleSwitch
          checked={settings.notifications}
          onChange={(checked) => 
            setSettings({ ...settings, notifications: checked })
          }
          label="Enable notifications"
        />
        
        <ToggleSwitch
          checked={settings.darkMode}
          onChange={(checked) => 
            setSettings({ ...settings, darkMode: checked })
          }
          label="Dark mode"
        />
        
        <ToggleSwitch
          checked={settings.autoSave}
          onChange={(checked) => 
            setSettings({ ...settings, autoSave: checked })
          }
          label="Auto-save"
        />
      </div>
    </form>
  );
}
```

## Accessibility

The component follows accessibility best practices:

- Built on Headless UI Switch which provides robust ARIA support
- Supports keyboard navigation (Tab to focus, Space/Enter to toggle)
- Provides clear focus indicators
- Supports `aria-label` for screen readers
- Properly associates labels using Switch.Label from Headless UI
- Respects disabled state
- Fully compliant with WCAG accessibility standards

## Styling

The component uses CSS modules and can be customized through:

1. **CSS Variables**: The component uses `--primary-color` for the checked state
2. **Custom className**: Pass additional classes via the `className` prop
3. **Module CSS**: Modify `ToggleSwitch.module.css` for global changes

## Browser Support

Works in all modern browsers that support:
- CSS Grid/Flexbox
- CSS Transitions
- CSS Custom Properties (CSS Variables)
