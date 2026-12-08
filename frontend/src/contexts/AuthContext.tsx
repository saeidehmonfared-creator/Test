import React, { useState, ReactNode } from 'react';
import { config } from '../constants/config';
import { AuthContext } from './AuthContextDefinition';

interface AuthProviderProps {
  children: ReactNode;
}

export const AuthProvider: React.FC<AuthProviderProps> = ({ children }) => {
  // Initialize authentication state synchronously from localStorage
  const storedUsername = localStorage.getItem('username');
  const storedToken = localStorage.getItem('authToken');

  const [isAuthenticated, setIsAuthenticated] = useState<boolean>(
    Boolean(storedUsername && storedToken)
  );
  const [username, setUsername] = useState<string | null>(storedUsername);
  const [authToken, setAuthToken] = useState<string | null>(storedToken);

  const login = async (username: string, password: string): Promise<boolean> => {
    try {
      // Create base64 encoded credentials for Basic Auth
      const token = btoa(`${username}:${password}`);

      // Test authentication by making a request to the API
      // The backend code has a controller/AuthenticationController.java that exposes this endpoint
      const response = await fetch(`${config.BACKEND_URL}/${config.BACKEND_API_PATH}/authenticate`, {
        headers: {
          'Authorization': `Basic ${token}`
        }
      });

      if (response.ok) {
        // Store authentication info
        localStorage.setItem('username', username);
        localStorage.setItem('authToken', token);

        // Update state synchronously by using the callback form
        // This ensures state is updated before we return
        await new Promise<void>((resolve) => {
          setUsername(username);
          setAuthToken(token);
          setIsAuthenticated(true);
          // Use setTimeout to ensure state updates are flushed
          setTimeout(() => resolve(), 0);
        });

        return true;
      } else {
        return false;
      }
    } catch (error) {
      console.error('Login error:', error);
      return false;
    }
  };

  const logout = () => {
    localStorage.removeItem('username');
    localStorage.removeItem('authToken');
    setUsername(null);
    setAuthToken(null);
    setIsAuthenticated(false);
  };

  const authHeader = () => {
    return authToken ? { 'Authorization': `Basic ${authToken}` } : {} as Record<string, never>;
  };

  return (
    <AuthContext.Provider value={{ isAuthenticated, username, login, logout, authHeader }}>
      {children}
    </AuthContext.Provider>
  );
};

// useAuth hook moved to src/hooks/useAuth.ts