import api from './api';
import type { ApiResponse, Category, MenuItem, Category as CategoryType } from '../types';

export const menuService = {
  getCategories: async () => {
    const res = await api.get<ApiResponse<Category[]>>('/menu/categories');
    return res.data.data!;
  },
  getMenuItems: async (categoryId?: number) => {
    const params = categoryId ? { categoryId } : {};
    const res = await api.get<ApiResponse<MenuItem[]>>('/menu/items', { params });
    return res.data.data!;
  },
  getMenuItem: async (id: number) => {
    const res = await api.get<ApiResponse<MenuItem>>(`/menu/items/${id}`);
    return res.data.data!;
  },
  createCategory: async (data: Partial<CategoryType>) => {
    const res = await api.post<ApiResponse<CategoryType>>('/menu/categories', data);
    return res.data.data!;
  },
  createMenuItem: async (data: Partial<MenuItem>) => {
    const res = await api.post<ApiResponse<MenuItem>>('/menu/items', data);
    return res.data.data!;
  },
};
