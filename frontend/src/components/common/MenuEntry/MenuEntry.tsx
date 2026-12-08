import React, { useMemo, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import Icon from '../Icon/Icon';
import styles from './MenuEntry.module.css';

/**
 * Normalized entry-parameter classification, published by the extraction layer.
 * Mirrors the EntryParameterType enum serialized in frontendMenu.json.
 */
export type EntryParameterType =
  | 'text'
  | 'decimal'
  | 'integer'
  | 'boolean'
  | 'date'
  | 'time'
  | 'timestamp'
  | 'structure'
  | 'unknown';

/**
 * Entry parameter definition from the legacy system.
 * Mirrors the EntryParameterInfo structure serialized in frontendMenu.json.
 *
 * `type` is widened to accept any string, not just the known classification values.
 * The gap-filler agent hand-writes this array from frontendMenu.json rather than
 * importing it, so an off-vocabulary value has to degrade to a text input, not fail
 * the build — getInputConfig's default branch is what catches it.
 */
export interface EntryParameterDef {
  name: string;
  type: EntryParameterType | (string & {});
  direction: string;
}

/**
 * Which entry parameter each `:segment` of the route is filled from, keyed by segment name
 * without its leading colon. Declared by the backend, which records the correspondence while
 * the route is built; a segment absent from this map has no entry parameter behind it and
 * nothing fills it.
 *
 * This map is the only thing that binds a parameter to a segment. The two are never matched by
 * name: a legacy parameter name is whatever the customer spelled it, and an abbreviation of a
 * segment name cannot be recognized as one.
 */
export type RouteSegmentParameters = Record<string, string>;

/**
 * Menu Entry component types
 */
export interface MenuEntryProps {
  id: string;
  title: string;
  description: string;
  path: string;
  icon?: React.ElementType;
  disabled?: boolean;
  tooltip?: string;
  onClick?: () => void;
  className?: string;
  entryParameters?: EntryParameterDef[];
  segmentParameters?: RouteSegmentParameters;
}

export interface MenuEntryItemProps {
  id: string;
  title: string;
  description: string;
  path: string;
  icon?: React.ElementType;
  disabled?: boolean;
  tooltip?: string;
  entryParameters?: EntryParameterDef[];
  segmentParameters?: RouteSegmentParameters;
}

/**
 * Converts a legacy parameter name to a human-readable label.
 * e.g., "PRDCODE" → "Prd Code", "CUSTID" → "Cust Id"
 */
const formatParamLabel = (name: string): string => {
  return name
    .replace(/([A-Z])([A-Z][a-z])/g, '$1 $2')
    .replace(/([a-z])([A-Z])/g, '$1 $2')
    .replace(/[_-]/g, ' ')
    .split(' ')
    .map(word => word.charAt(0).toUpperCase() + word.slice(1).toLowerCase())
    .join(' ');
};

/**
 * Converts a route segment name to a human-readable label.
 * e.g., "productCode" → "Product Code", "orderNo" → "Order No"
 */
const formatSegmentLabel = (segment: string): string => {
  return segment
    .replace(/([a-z0-9])([A-Z])/g, '$1 $2')
    .replace(/[_-]/g, ' ')
    .split(' ')
    .filter(Boolean)
    .map(word => word.charAt(0).toUpperCase() + word.slice(1))
    .join(' ');
};

/**
 * Returns the HTML input configuration for a normalized entry-parameter classification.
 *
 * Switches on the classification published by the extraction layer — never on the
 * legacy RPG source-tree codes or CL keywords those classifications were derived from.
 * `boolean` is handled separately by the caller (rendered as a select, not an input).
 *
 * Uses type="text" with inputMode for numeric classifications to preserve leading
 * zeros and avoid locale-dependent formatting issues with type="number".
 * Uses native date/time pickers for the date, time, and timestamp classifications.
 */
const getInputConfig = (
  paramType: string
): { type: React.HTMLInputTypeAttribute; inputMode?: React.HTMLAttributes<HTMLInputElement>['inputMode'] } => {
  switch (paramType) {
    case 'date':
      return { type: 'date' };
    case 'time':
      return { type: 'time' };
    case 'timestamp':
      return { type: 'datetime-local' };
    case 'integer':
      return { type: 'text', inputMode: 'numeric' };
    case 'decimal':
      return { type: 'text', inputMode: 'decimal' };
    // 'text', 'structure', 'unknown', and any off-vocabulary value the gap-filler
    // agent may have hand-copied — plain text is always a safe default.
    default:
      return { type: 'text' };
  }
};

/** Matches one `:segment` of a route path, capturing its name without the colon. */
const SEGMENT_PATTERN = /:([^/]+)/g;

const UNAVAILABLE_TOOLTIP = 'Navigation requires additional context';

/**
 * MenuEntry component for displaying menu items with navigation functionality.
 *
 * When entryParameters are provided, clicking the entry opens an inline parameter
 * input form. The user fills in the required values and submits to navigate to the
 * program page with the parameter values substituted into the route path.
 *
 * Route-parameter bridging: a :segment is filled only from the parameter that
 * segmentParameters declares for it. Nothing is matched by name, by position, or by count, so
 * no naming convention is assumed and an abbreviated parameter name is no obstacle. A route
 * carrying a segment the form cannot fill at all is presented as unavailable; where the form
 * could fill one but the value is missing, navigation is withheld and the segment is named.
 *
 * @param id - Unique identifier for the menu entry
 * @param title - Display title for the menu entry
 * @param description - Description text for the menu entry
 * @param path - Navigation path when clicked
 * @param icon - Optional icon component to display
 * @param disabled - Whether the menu entry is disabled
 * @param tooltip - Optional tooltip text
 * @param onClick - Optional custom click handler
 * @param className - Additional CSS classes
 * @param entryParameters - Optional entry parameters from the legacy system
 * @param segmentParameters - Which entry parameter fills each :segment of the path
 */
const MenuEntry: React.FC<MenuEntryProps> = ({
  id,
  title,
  description,
  path,
  icon,
  disabled = false,
  tooltip,
  onClick,
  className = '',
  entryParameters,
  segmentParameters
}) => {
  const navigate = useNavigate();
  const [showParamForm, setShowParamForm] = useState(false);
  const [unfilledSegments, setUnfilledSegments] = useState<string[]>([]);

  // XA reports a name padded to its source-tree width while the backend records the trimmed
  // spelling in segmentParameters, so an untrimmed name matches no segment. Trimmed once here:
  // every lookup below, and the form state keyed on it, use this spelling.
  const inputParams = useMemo(
    () =>
      (entryParameters ?? [])
        .filter(p => p.direction !== 'OUTPUT')
        .map(p => ({ ...p, name: p.name.trim() })),
    [entryParameters]
  );

  const [paramValues, setParamValues] = useState<Record<string, string>>(() => {
    const initial: Record<string, string> = {};
    inputParams.forEach(p => { initial[p.name] = ''; });
    return initial;
  });

  const hasParams = inputParams.length > 0;

  // Held as a Map so a segment is looked up as data. Indexing the declared object by a segment
  // name taken out of the path would also reach Object.prototype's own members, and a segment
  // named after one of those would resolve to something that is not a parameter name at all.
  const segmentToParameter = useMemo(
    () => new Map(Object.entries(segmentParameters ?? {})),
    [segmentParameters]
  );

  const routeSegments = useMemo(
    () => [...path.matchAll(SEGMENT_PATTERN)].map(match => match[1]),
    [path]
  );

  // Which segment each parameter fills, the declared mapping read the other way round. Safe to
  // invert: no two segments of one route may be keyed on the same parameter, so no key collides.
  const parameterToSegment = useMemo(
    () => new Map([...segmentToParameter].map(([segment, parameter]) => [parameter, segment])),
    [segmentToParameter]
  );

  // A parameter that fills a segment is labelled for the concept that segment carries, which is
  // the modern name the route was built from. The raw identifier is the fallback for a parameter
  // that fills no segment: it is length-capped and abbreviated at source, so its spelling cannot
  // be turned into the concept it stands for by any transform here.
  const labelFor = (param: EntryParameterDef): string => {
    const segment = parameterToSegment.get(param.name);
    return segment ? formatSegmentLabel(segment) : formatParamLabel(param.name);
  };

  // Segments nothing can fill: the mapping declares no parameter for them, or declares one the
  // form does not render. A route carrying any of those can never reach a navigable URL - no
  // amount of typing completes it - so the entry presents as unavailable instead of offering a
  // form that cannot submit. Such a screen is reached from another screen, which supplies the
  // missing segment itself when it navigates.
  const unfillableSegments = routeSegments.filter(segment => {
    const parameterName = segmentToParameter.get(segment);
    return parameterName === undefined || !inputParams.some(p => p.name === parameterName);
  });

  const nonNavigable = !onClick && unfillableSegments.length > 0;
  const isDisabled = disabled || nonNavigable;
  const effectiveTooltip = tooltip ?? (nonNavigable ? UNAVAILABLE_TOOLTIP : undefined);

  /**
   * Handle click event - show param form if params exist, otherwise navigate
   */
  const handleClick = (): void => {
    if (isDisabled) return;

    if (onClick) {
      onClick();
    } else if (hasParams) {
      setShowParamForm(!showParamForm);
      setUnfilledSegments([]);
    } else {
      navigate(path);
    }
  };

  /**
   * Handle parameter form submission.
   * Fills each :segment of the path from the entry parameter segmentParameters declares for it,
   * and from no other. A segment the map does not cover, and one whose parameter was left blank,
   * both stay unfilled: navigation is withheld and every unfilled segment is named to the user.
   * Navigating with a segment still in place would take react-router to the program page with a
   * placeholder for a key, which the page then reports as a record that does not exist.
   */
  const handleParamSubmit = (e: React.FormEvent): void => {
    e.preventDefault();
    const values = new Map(Object.entries(paramValues));
    const unfilled = new Set<string>();

    const resolvedPath = path.replace(SEGMENT_PATTERN, (segmentToken, segment: string) => {
      const parameterName = segmentToParameter.get(segment);
      const value = parameterName === undefined ? undefined : values.get(parameterName);
      if (!value) {
        unfilled.add(segment);
        return segmentToken;
      }
      return encodeURIComponent(value);
    });

    if (unfilled.size > 0) {
      setUnfilledSegments([...unfilled]);
      return;
    }

    setUnfilledSegments([]);
    navigate(resolvedPath, { state: { entryParameters: paramValues } });
  };

  /**
   * Handle keyboard navigation (Enter key)
   */
  const handleKeyDown = (event: React.KeyboardEvent<HTMLDivElement>): void => {
    if (event.key === 'Enter' || event.key === ' ') {
      event.preventDefault();
      handleClick();
    }
  };

  // Combine CSS classes
  const combinedClasses: string = [
    styles.menu_entry,
    isDisabled ? styles.menu_entry_disabled : styles.menu_entry_enabled,
    className
  ].filter(Boolean).join(' ');

  return (
    <div data-testid={`menu-entry-wrapper-${id}`}>
      <div
        className={combinedClasses}
        onClick={handleClick}
        onKeyDown={handleKeyDown}
        role="button"
        tabIndex={isDisabled ? -1 : 0}
        aria-disabled={isDisabled}
        title={effectiveTooltip}
        data-testid={`menu-entry-${id}`}
      >
        <div className={styles.menu_entry_content}>
          {icon && (
            <div className={styles.menu_entry_icon}>
              <Icon icon={icon} size="lg" color="primary" />
            </div>
          )}
          <div className={styles.menu_entry_text}>
            <h3 className={styles.menu_entry_title}>{title}</h3>
            <p className={styles.menu_entry_description}>{description}</p>
          </div>
        </div>
      </div>

      {/* Parameter Input Form */}
      {showParamForm && hasParams && (
        <form
          onSubmit={handleParamSubmit}
          data-testid={`menu-entry-params-${id}`}
          style={{
            padding: '16px',
            marginTop: '4px',
            border: '1px solid #e5e7eb',
            borderRadius: '8px',
            backgroundColor: '#f9fafb',
            display: 'flex',
            flexDirection: 'column',
            gap: '12px'
          }}
        >
          {inputParams.map((param) => {
            const fieldStyle = {
              padding: '8px 12px',
              border: '1px solid #d1d5db',
              borderRadius: '6px',
              fontSize: '0.875rem',
              width: '100%',
              maxWidth: '400px',
              boxSizing: 'border-box' as const
            };
            return (
              <div key={param.name} style={{ display: 'flex', flexDirection: 'column', gap: '4px' }}>
                <label
                  htmlFor={`param-${id}-${param.name}`}
                  style={{ fontSize: '0.875rem', fontWeight: 500 }}
                >
                  {labelFor(param)}
                </label>
                {param.type === 'boolean' ? (
                  <select
                    id={`param-${id}-${param.name}`}
                    value={paramValues[param.name] ?? ''}
                    onChange={(e) => setParamValues(prev => ({ ...prev, [param.name]: e.target.value }))}
                    style={fieldStyle}
                  >
                    <option value="">Select…</option>
                    <option value="true">Yes</option>
                    <option value="false">No</option>
                  </select>
                ) : (
                  <input
                    id={`param-${id}-${param.name}`}
                    {...getInputConfig(param.type)}
                    value={paramValues[param.name] ?? ''}
                    onChange={(e) => setParamValues(prev => ({ ...prev, [param.name]: e.target.value }))}
                    placeholder={`Enter ${labelFor(param)}`}
                    style={fieldStyle}
                  />
                )}
              </div>
            );
          })}
          {unfilledSegments.length > 0 && (
            <p
              role="alert"
              data-testid={`menu-entry-params-warning-${id}`}
              style={{ color: '#b91c1c', fontSize: '0.875rem', margin: 0 }}
            >
              Enter a value for: {unfilledSegments.map(formatSegmentLabel).join(', ')}
            </p>
          )}
          <div style={{ display: 'flex', gap: '8px', marginTop: '4px' }}>
            <button
              type="submit"
              style={{
                padding: '8px 16px',
                backgroundColor: '#3b82f6',
                color: 'white',
                border: 'none',
                borderRadius: '6px',
                cursor: 'pointer',
                fontSize: '0.875rem',
                fontWeight: 500
              }}
            >
              Continue
            </button>
            <button
              type="button"
              onClick={() => { setShowParamForm(false); setUnfilledSegments([]); }}
              style={{
                padding: '8px 16px',
                backgroundColor: 'transparent',
                color: '#6b7280',
                border: '1px solid #d1d5db',
                borderRadius: '6px',
                cursor: 'pointer',
                fontSize: '0.875rem'
              }}
            >
              Cancel
            </button>
          </div>
        </form>
      )}
    </div>
  );
};

export default MenuEntry;
export { MenuEntry };
