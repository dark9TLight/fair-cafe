import api from './api';
import type { ApiResponse } from '../types';

interface PaymentResponse {
  id: number;
  orderId: number;
  amount: number;
  paymentMethod: string;
  referenceNumber: string | null;
  paidAt: string;
}

export const paymentService = {
  processPayment: async (orderId: number, amount: number, paymentMethod: string, referenceNumber?: string) => {
    const res = await api.post<ApiResponse<PaymentResponse>>('/payments', { orderId, amount, paymentMethod, referenceNumber });
    return res.data.data!;
  },
};
