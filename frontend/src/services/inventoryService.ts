import api from './api';
import type { ApiResponse } from '../types';

interface InventoryItem {
  id: number;
  name: string;
  unit: string;
  stockQuantity: number;
  lowStockThreshold: number;
  isLowStock: boolean;
}

export const inventoryService = {
  getAll: async () => {
    const res = await api.get<ApiResponse<InventoryItem[]>>('/inventory');
    return res.data.data!;
  },
  getLowStock: async () => {
    const res = await api.get<ApiResponse<InventoryItem[]>>('/inventory/low-stock');
    return res.data.data!;
  },
};
