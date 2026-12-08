import { useNavigate, useNavigationType, useLocation, NavigationType } from 'react-router-dom';
import { useCallback } from 'react';
import { ROUTES, RoutePath } from '../routes';

interface NavigationOptions {
  replace?: boolean;
}

interface NavigationHook {
  goBack: () => void;
  navigateWithHistory: (path: RoutePath, options?: NavigationOptions) => void;
  navigateToMenu: () => void;
  currentPath: string;
}

/**
 * Custom navigation hook that provides consistent navigation behavior.
 *
 * Navigation patterns:
 * - Back buttons: use goBack() — follows browser history when within the app,
 *   falls back to /menu when arriving via direct URL or bookmark
 * - Forward navigation: prefer <Link> for links, navigateWithHistory() for programmatic navigation
 * - Dialogs/Modals: Use onCancel() callback when available
 */
export const useNavigation = (): NavigationHook => {
  const navigate = useNavigate();
  const navigationType = useNavigationType();
  const location = useLocation();

  /**
   * Navigate back to the previous page.
   *
   * Uses browser history when the user navigated here from within the app (NavigationType.Push).
   * Falls back to /menu when the user arrived via direct URL, bookmark, or external link (NavigationType.Pop).
   *
   * @example
   * const { goBack } = useNavigation();
   * const handleBack = () => goBack();
   */
  const goBack = useCallback(() => {
    if (navigationType === NavigationType.Push) {
      navigate(-1);
    } else {
      navigate(ROUTES.MENU);
    }
  }, [navigate, navigationType]);

  /**
   * Navigate to a new route programmatically.
   * Prefer <Link> for navigation triggered by user clicks on links.
   * Use this for programmatic navigation, e.g. after form submission.
   *
   * CRITICAL: The target path must come from the generated `ROUTES` constants in
   * `routes.ts` — never a hand-typed string literal. Route builder functions already
   * encode dynamic path parameters for you.
   *
   * @example
   * // Static routes
   * navigateWithHistory(ROUTES.MENU); ✓
   *
   * // Parameterized routes (encoding is handled inside the builder)
   * navigateWithHistory(ROUTES.CUSTOMER_DETAILS(customerId)); ✓
   *
   * // Wrong - hand-typed literal, not a RoutePath
   * navigateWithHistory(`/details/${customerId}`); ✗ (fails to compile)
   */
  const navigateWithHistory = useCallback((path: RoutePath, options?: NavigationOptions) => {
    navigate(path, { replace: false, ...options });
  }, [navigate]);

  /**
   * Navigate to the main menu page.
   */
  const navigateToMenu = useCallback(() => {
    navigate(ROUTES.MENU);
  }, [navigate]);

  return {
    goBack,
    navigateWithHistory,
    navigateToMenu,
    currentPath: location.pathname
  };
};

export default useNavigation;
