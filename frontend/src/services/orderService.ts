import api from './api';
import type { ApiResponse, Order, PageResponse } from '../types';

interface CreateOrderRequest {
  tableNumber?: string;
  orderType: string;
  customerId?: number;
  notes?: string;
  items: { menuItemId: number; quantity: number; notes?: string; modifierIds: number[] }[];
}

export const orderService = {
  createOrder: async (data: CreateOrderRequest) => {
    const res = await api.post<ApiResponse<Order>>('/orders', data);
    return res.data.data!;
  },
  getOrder: async (id: number) => {
    const res = await api.get<ApiResponse<Order>>(`/orders/${id}`);
    return res.data.data!;
  },
  getOrders: async (page = 0, status?: string) => {
    const params: Record<string, string | number> = { page, size: 20 };
    if (status) params.status = status;
    const res = await api.get<ApiResponse<PageResponse<Order>>>('/orders', { params });
    return res.data.data!;
  },
  getOrdersByStatus: async (status: string) => {
    const res = await api.get<ApiResponse<Order[]>>('/orders', { params: { status } });
    return res.data.data!;
  },
  updateStatus: async (id: number, status: string) => {
    const res = await api.patch<ApiResponse<Order>>(`/orders/${id}/status`, { status });
    return res.data.data!;
  },
  getTodayOrders: async () => {
    const res = await api.get<ApiResponse<Order[]>>('/orders/today');
    return res.data.data!;
  },
};
