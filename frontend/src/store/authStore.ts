import { create } from 'zustand';

interface AuthState {
  token: string | null;
  userId: number | null;
  username: string | null;
  fullName: string | null;
  role: string | null;
  setAuth: (data: { token: string; userId: number; username: string; fullName: string; role: string }) => void;
  logout: () => void;
  isAuthenticated: () => boolean;
}

export const useAuthStore = create<AuthState>((set, get) => ({
  token: localStorage.getItem('token'),
  userId: null,
  username: null,
  fullName: null,
  role: null,
  setAuth: (data) => {
    localStorage.setItem('token', data.token);
    set({ token: data.token, userId: data.userId, username: data.username, fullName: data.fullName, role: data.role });
  },
  logout: () => {
    localStorage.removeItem('token');
    set({ token: null, userId: null, username: null, fullName: null, role: null });
  },
  isAuthenticated: () => !!get().token,
}));
