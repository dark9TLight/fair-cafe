import { create } from 'zustand';
import type { CartItem, MenuItem, Modifier } from '../types';

interface CartState {
  items: CartItem[];
  addItem: (menuItem: MenuItem, quantity?: number, modifiers?: Modifier[]) => void;
  removeItem: (index: number) => void;
  updateQuantity: (index: number, quantity: number) => void;
  clearCart: () => void;
  getSubtotal: () => number;
  getItemCount: () => number;
}

export const useCartStore = create<CartState>((set, get) => ({
  items: [],
  addItem: (menuItem, quantity = 1, modifiers = []) => {
    set((state) => ({
      items: [...state.items, { menuItem, quantity, selectedModifiers: modifiers, notes: '' }],
    }));
  },
  removeItem: (index) => {
    set((state) => ({
      items: state.items.filter((_, i) => i !== index),
    }));
  },
  updateQuantity: (index, quantity) => {
    set((state) => ({
      items: state.items.map((item, i) => (i === index ? { ...item, quantity } : item)),
    }));
  },
  clearCart: () => set({ items: [] }),
  getSubtotal: () => {
    return get().items.reduce((sum, item) => {
      const modifierPrice = item.selectedModifiers.reduce((m, mod) => m + mod.priceAdjustment, 0);
      return sum + (item.menuItem.price + modifierPrice) * item.quantity;
    }, 0);
  },
  getItemCount: () => get().items.reduce((sum, item) => sum + item.quantity, 0),
}));
