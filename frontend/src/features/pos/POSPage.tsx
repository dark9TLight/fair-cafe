import { useState, useEffect } from 'react';
import { Coffee, Search } from 'lucide-react';
import { Card } from '../../components/ui/Card';
import { Button } from '../../components/ui/Button';
import { Modal } from '../../components/ui/Modal';
import { menuService } from '../../services/menuService';
import { orderService } from '../../services/orderService';
import { useCartStore } from '../../store/cartStore';
import { useAuthStore } from '../../store/authStore';
import { formatCurrency, getStatusColor } from '../../utils/formatters';
import type { Category, MenuItem, ModifierGroup, Modifier } from '../../types';

export function POSPage() {
  const [categories, setCategories] = useState<Category[]>([]);
  const [items, setItems] = useState<MenuItem[]>([]);
  const [selectedCategory, setSelectedCategory] = useState<number | null>(null);
  const [search, setSearch] = useState('');
  const [loading, setLoading] = useState(true);
  const [selectedItem, setSelectedItem] = useState<MenuItem | null>(null);
  const [showModifierModal, setShowModifierModal] = useState(false);
  const [selectedModifiers, setSelectedModifiers] = useState<Record<number, Modifier>>({});
  const [orderType, setOrderType] = useState<'DINE_IN' | 'TAKEAWAY'>('DINE_IN');
  const [tableNumber, setTableNumber] = useState('');
  const [showCheckout, setShowCheckout] = useState(false);
  const [paymentMethod, setPaymentMethod] = useState<'CASH' | 'QRIS'>('CASH');
  const [processing, setProcessing] = useState(false);

  const { items: cartItems, addItem, removeItem, updateQuantity, clearCart, getSubtotal, getItemCount } = useCartStore();
  const userId = useAuthStore((s) => s.userId!);

  useEffect(() => {
    loadData();
  }, []);

  const loadData = async () => {
    try {
      const [cats, menuItems] = await Promise.all([menuService.getCategories(), menuService.getMenuItems()]);
      setCategories(cats);
      setItems(menuItems);
      if (cats.length > 0) setSelectedCategory(cats[0].id);
    } finally {
      setLoading(false);
    }
  };

  const filteredItems = items.filter(
    (i) =>
      i.isAvailable &&
      (selectedCategory ? i.categoryId === selectedCategory : true) &&
      (search ? i.name.toLowerCase().includes(search.toLowerCase()) : true)
  );

  const handleItemClick = (item: MenuItem) => {
    if (item.modifierGroups.length > 0) {
      setSelectedItem(item);
      setSelectedModifiers({});
      setShowModifierModal(true);
    } else {
      addItem(item);
    }
  };

  const handleAddWithModifiers = () => {
    if (!selectedItem) return;
    const mods = Object.values(selectedModifiers);
    addItem(selectedItem, 1, mods);
    setShowModifierModal(false);
    setSelectedItem(null);
  };

  const handleCheckout = async () => {
    setProcessing(true);
    try {
      const orderItems = cartItems.map((ci) => ({
        menuItemId: ci.menuItem.id,
        quantity: ci.quantity,
        modifierIds: ci.selectedModifiers.map((m) => m.id),
      }));

      const order = await orderService.createOrder({
        orderType,
        tableNumber: orderType === 'DINE_IN' ? tableNumber || undefined : undefined,
        items: orderItems,
      });

      clearCart();
      setShowCheckout(false);
      alert(`Order #${order.orderNumber} created successfully!`);
    } catch (err) {
      alert('Failed to create order');
    } finally {
      setProcessing(false);
    }
  };

  if (loading) {
    return (
      <div className="flex items-center justify-center h-64">
        <div className="animate-spin h-8 w-8 border-4 border-cafe-600 border-t-transparent rounded-full" />
      </div>
    );
  }

  return (
    <div className="flex gap-6 h-full">
      <div className="flex-1 flex flex-col min-w-0">
        <div className="flex items-center gap-4 mb-4">
          <div className="relative flex-1">
            <Search className="absolute left-3 top-1/2 -translate-y-1/2 w-4 h-4 text-gray-400" />
            <input
              type="text"
              placeholder="Search menu..."
              value={search}
              onChange={(e) => setSearch(e.target.value)}
              className="w-full pl-10 pr-4 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-cafe-500"
            />
          </div>
        </div>

        <div className="flex gap-2 mb-4 overflow-x-auto pb-2">
          {categories.map((cat) => (
            <button
              key={cat.id}
              onClick={() => setSelectedCategory(cat.id)}
              className={`px-4 py-2 rounded-lg text-sm font-medium whitespace-nowrap transition-colors ${
                selectedCategory === cat.id ? 'bg-cafe-600 text-white' : 'bg-white text-gray-600 hover:bg-gray-100 border border-gray-200'
              }`}
            >
              {cat.name}
            </button>
          ))}
        </div>

        <div className="grid grid-cols-2 md:grid-cols-3 lg:grid-cols-4 gap-3 overflow-auto pb-4">
          {filteredItems.map((item) => (
            <Card key={item.id} onClick={() => handleItemClick(item)} className="p-3 flex flex-col">
              <div className="w-full h-24 bg-cafe-50 rounded-lg mb-2 flex items-center justify-center">
                <Coffee className="w-8 h-8 text-cafe-400" />
              </div>
              <h3 className="font-medium text-sm truncate">{item.name}</h3>
              <p className="text-cafe-600 font-semibold text-sm mt-1">{formatCurrency(item.price)}</p>
            </Card>
          ))}
        </div>
      </div>

      <div className="w-80 shrink-0 bg-white rounded-xl border border-gray-200 flex flex-col">
        <div className="p-4 border-b border-gray-200">
          <h2 className="font-semibold text-gray-900">Current Order</h2>
          <div className="flex gap-2 mt-2">
            <button
              onClick={() => setOrderType('DINE_IN')}
              className={`px-3 py-1 rounded text-xs font-medium ${orderType === 'DINE_IN' ? 'bg-cafe-600 text-white' : 'bg-gray-100 text-gray-600'}`}
            >
              Dine In
            </button>
            <button
              onClick={() => setOrderType('TAKEAWAY')}
              className={`px-3 py-1 rounded text-xs font-medium ${orderType === 'TAKEAWAY' ? 'bg-cafe-600 text-white' : 'bg-gray-100 text-gray-600'}`}
            >
              Takeaway
            </button>
          </div>
          {orderType === 'DINE_IN' && (
            <input
              type="text"
              placeholder="Table #"
              value={tableNumber}
              onChange={(e) => setTableNumber(e.target.value)}
              className="mt-2 w-full px-2 py-1 text-sm border border-gray-200 rounded"
            />
          )}
        </div>

        <div className="flex-1 overflow-auto p-4 space-y-3">
          {cartItems.length === 0 && (
            <p className="text-gray-400 text-sm text-center py-8">No items yet. Click on a menu item to add.</p>
          )}
          {cartItems.map((item, index) => (
            <div key={index} className="flex items-start gap-3 pb-3 border-b border-gray-100">
              <div className="flex items-center gap-1 mt-1">
                <button onClick={() => updateQuantity(index, item.quantity - 1)} className="w-6 h-6 rounded bg-gray-100 text-xs font-bold">-</button>
                <span className="w-6 text-center text-sm font-medium">{item.quantity}</span>
                <button onClick={() => updateQuantity(index, item.quantity + 1)} className="w-6 h-6 rounded bg-gray-100 text-xs font-bold">+</button>
              </div>
              <div className="flex-1 min-w-0">
                <p className="text-sm font-medium truncate">{item.menuItem.name}</p>
                {item.selectedModifiers.length > 0 && (
                  <p className="text-xs text-gray-500 truncate">{item.selectedModifiers.map((m) => m.name).join(', ')}</p>
                )}
                <p className="text-xs text-cafe-600 font-medium">{formatCurrency((item.menuItem.price + item.selectedModifiers.reduce((s, m) => s + m.priceAdjustment, 0)) * item.quantity)}</p>
              </div>
              <button onClick={() => removeItem(index)} className="text-red-400 hover:text-red-600 text-xs font-bold">&times;</button>
            </div>
          ))}
        </div>

        <div className="p-4 border-t border-gray-200">
          <div className="flex justify-between text-sm mb-1">
            <span className="text-gray-500">Items:</span>
            <span>{getItemCount()}</span>
          </div>
          <div className="flex justify-between font-semibold text-base mb-3">
            <span>Total:</span>
            <span className="text-cafe-600">{formatCurrency(getSubtotal())}</span>
          </div>
          <Button className="w-full" size="lg" disabled={cartItems.length === 0} onClick={() => setShowCheckout(true)}>
            Proceed to Payment
          </Button>
        </div>
      </div>

      <Modal open={showModifierModal} onClose={() => setShowModifierModal(false)} title={`Customize ${selectedItem?.name}`} size="sm">
        {selectedItem?.modifierGroups.map((group) => (
          <div key={group.id} className="mb-4">
            <p className="text-sm font-medium text-gray-700 mb-2">
              {group.name} {group.isRequired && <span className="text-red-500">*</span>}
            </p>
            <div className="space-y-2">
              {group.modifiers.map((mod) => (
                <label key={mod.id} className="flex items-center gap-2 p-2 rounded hover:bg-gray-50 cursor-pointer">
                  <input
                    type={group.selectionType === 'SINGLE' ? 'radio' : 'checkbox'}
                    name={`group-${group.id}`}
                    checked={selectedModifiers[group.id]?.id === mod.id || (group.selectionType === 'MULTIPLE' && Object.values(selectedModifiers).some((m) => m.id === mod.id))}
                    onChange={() => setSelectedModifiers((prev) => ({ ...prev, [group.id]: mod }))}
                    className="text-cafe-600 focus:ring-cafe-500"
                  />
                  <span className="text-sm flex-1">{mod.name}</span>
                  {mod.priceAdjustment > 0 && <span className="text-xs text-gray-500">+{formatCurrency(mod.priceAdjustment)}</span>}
                </label>
              ))}
            </div>
          </div>
        ))}
        <Button className="w-full" onClick={handleAddWithModifiers}>Add to Order</Button>
      </Modal>

      <Modal open={showCheckout} onClose={() => setShowCheckout(false)} title="Payment" size="sm">
        <div className="space-y-4">
          <div className="bg-gray-50 p-4 rounded-lg">
            <div className="flex justify-between text-sm mb-2">
              <span className="text-gray-500">Subtotal</span>
              <span>{formatCurrency(getSubtotal())}</span>
            </div>
            <div className="flex justify-between text-sm mb-2">
              <span className="text-gray-500">Tax (10%)</span>
              <span>{formatCurrency(getSubtotal() * 0.1)}</span>
            </div>
            <div className="flex justify-between font-bold text-lg border-t border-gray-200 pt-2">
              <span>Total</span>
              <span className="text-cafe-600">{formatCurrency(getSubtotal() * 1.1)}</span>
            </div>
          </div>

          <div>
            <label className="block text-sm font-medium text-gray-700 mb-2">Payment Method</label>
            <div className="flex gap-2">
              {(['CASH', 'QRIS'] as const).map((method) => (
                <button
                  key={method}
                  onClick={() => setPaymentMethod(method)}
                  className={`flex-1 py-2 rounded-lg text-sm font-medium border ${
                    paymentMethod === method ? 'border-cafe-600 bg-cafe-50 text-cafe-700' : 'border-gray-200 text-gray-600 hover:bg-gray-50'
                  }`}
                >
                  {method === 'CASH' ? 'Cash' : 'QRIS'}
                </button>
              ))}
            </div>
          </div>

          <Button className="w-full" loading={processing} onClick={handleCheckout}>
            Pay {formatCurrency(getSubtotal() * 1.1)}
          </Button>
        </div>
      </Modal>
    </div>
  );
}
