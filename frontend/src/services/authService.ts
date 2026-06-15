import api from './api';
import type { ApiResponse } from '../types';

interface LoginResponse {
  token: string;
  userId: number;
  username: string;
  fullName: string;
  role: string;
}

export const authService = {
  login: async (username: string, password: string) => {
    const res = await api.post<ApiResponse<LoginResponse>>('/auth/login', { username, password });
    return res.data.data!;
  },
};
