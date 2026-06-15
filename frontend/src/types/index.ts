export interface User {
  id: number;
  username: string;
  fullName: string;
  role: 'CASHIER' | 'BARISTA' | 'MANAGER' | 'ADMIN';
}

export interface Category {
  id: number;
  name: string;
  description: string | null;
  displayOrder: number;
  isActive: boolean;
}

export interface Modifier {
  id: number;
  name: string;
  priceAdjustment: number;
  isDefault: boolean;
  displayOrder: number;
}

export interface ModifierGroup {
  id: number;
  name: string;
  selectionType: 'SINGLE' | 'MULTIPLE';
  isRequired: boolean;
  displayOrder: number;
  modifiers: Modifier[];
}

export interface MenuItem {
  id: number;
  categoryId: number;
  categoryName: string;
  name: string;
  description: string | null;
  price: number;
  imageUrl: string | null;
  isAvailable: boolean;
  modifierGroups: ModifierGroup[];
}

export interface OrderItemModifier {
  id: number;
  modifierId: number;
  modifierName: string;
  priceAdjustment: number;
}

export interface OrderItem {
  id: number;
  menuItemId: number;
  menuItemName: string;
  quantity: number;
  unitPrice: number;
  totalPrice: number;
  notes: string | null;
  modifiers: OrderItemModifier[];
}

export interface Order {
  id: number;
  orderNumber: string;
  userId: number;
  cashierName: string;
  customerId: number | null;
  customerName: string | null;
  tableNumber: string | null;
  orderType: 'DINE_IN' | 'TAKEAWAY' | 'DELIVERY';
  status: 'PENDING' | 'PREPARING' | 'READY' | 'COMPLETED' | 'CANCELLED';
  subtotal: number;
  tax: number;
  discount: number;
  total: number;
  notes: string | null;
  createdAt: string;
  items: OrderItem[];
}

export interface CartItem {
  menuItem: MenuItem;
  quantity: number;
  selectedModifiers: Modifier[];
  notes: string;
}

export interface ApiResponse<T> {
  success: boolean;
  message?: string;
  data?: T;
}

export interface PageResponse<T> {
  content: T[];
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
  last: boolean;
}
