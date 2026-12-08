import { createContext } from 'react';

export interface AuthContextType {
  isAuthenticated: boolean;
  username: string | null;
  login: (username: string, password: string) => Promise<boolean>;
  logout: () => void;
  authHeader: () => { Authorization: string } | Record<string, never>;
}

export const AuthContext = createContext<AuthContextType | undefined>(undefined);
