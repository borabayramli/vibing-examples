import { LoginRequest, LoginResponse } from '../types';
import { post } from './api';

export async function login(request: LoginRequest): Promise<LoginResponse> {
  localStorage.setItem('credentials', btoa(`${request.email}:${request.password}`));
  try {
    const response = await post<LoginResponse>('/auth/login', request);
    if (response.id) {
      localStorage.setItem('user', JSON.stringify(response));
    } else {
      localStorage.removeItem('credentials');
    }
    return response;
  } catch {
    localStorage.removeItem('credentials');
    throw new Error('Giriş başarısız');
  }
}

export function logout(): void {
  localStorage.removeItem('credentials');
  localStorage.removeItem('user');
}

export function getCurrentUser(): LoginResponse | null {
  const user = localStorage.getItem('user');
  return user ? JSON.parse(user) : null;
}

export function isAuthenticated(): boolean {
  return !!localStorage.getItem('credentials');
}
