import React from 'react';
import { Navigate } from 'react-router-dom';
import { useAuth } from '../../../hooks/useAuth';
import styles from './ProtectedRoute.module.css';

/**
 * Protected Route component types
 */
export interface ProtectedRouteProps {
  children: React.ReactNode;
  redirectTo?: string;
  requireAuth?: boolean;
  fallback?: React.ReactNode;
}

export interface AuthGuardProps {
  isAuthenticated: boolean;
  userRole?: string;
  redirectTo: string;
  children: React.ReactNode;
}

/**
 * ProtectedRoute component that provides authentication-based route protection
 * 
 * @param children - The protected content to render
 * @param redirectTo - The path to redirect to if not authenticated (default: '/login')
 * @param requireAuth - Whether authentication is required (default: true)
 * @param fallback - Fallback component to show while checking authentication
 */
const ProtectedRoute: React.FC<ProtectedRouteProps> = ({ 
  children, 
  redirectTo = '/login',
  requireAuth = true,
  fallback = null
}) => {
  const { isAuthenticated } = useAuth();

  /**
   * Check if user is authorized to access the route
   */
  const isAuthorized = (): boolean => {
    if (!requireAuth) return true;
    return isAuthenticated;
  };

  // Show fallback while checking authentication
  if (requireAuth && isAuthenticated === undefined) {
    return fallback ? (
      <div className={styles.protected_route_fallback} data-testid="protected-route-fallback">
        {fallback}
      </div>
    ) : (
      <div className={styles.protected_route_loading} data-testid="protected-route-loading">
        <div className={styles.protected_route_spinner}></div>
        <span className={styles.protected_route_loading_text}>Checking authentication...</span>
      </div>
    );
  }

  // Redirect if not authorized
  if (!isAuthorized()) {
    return <Navigate to={redirectTo} replace />;
  }

  // Render protected content
  return <>{children}</>;
};

export default ProtectedRoute;
export { ProtectedRoute };
