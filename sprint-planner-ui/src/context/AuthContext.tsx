import { createContext, useContext, useState, useCallback, ReactNode } from 'react';
import { LoginRequest, LoginResponse } from '../types';
import * as authService from '../services/authService';

interface AuthContextType {
  user: LoginResponse | null;
  isLoggedIn: boolean;
  login: (request: LoginRequest) => Promise<void>;
  logout: () => void;
}

const AuthContext = createContext<AuthContextType | undefined>(undefined);

export function AuthProvider({ children }: { children: ReactNode }) {
  const [user, setUser] = useState<LoginResponse | null>(authService.getCurrentUser());

  const login = useCallback(async (request: LoginRequest) => {
    const response = await authService.login(request);
    if (response.id) {
      setUser(response);
    } else {
      throw new Error(response.message);
    }
  }, []);

  const logout = useCallback(() => {
    authService.logout();
    setUser(null);
  }, []);

  return (
    <AuthContext.Provider value={{ user, isLoggedIn: !!user, login, logout }}>
      {children}
    </AuthContext.Provider>
  );
}

export function useAuth(): AuthContextType {
  const context = useContext(AuthContext);
  if (!context) {
    throw new Error('useAuth must be used within an AuthProvider');
  }
  return context;
}
