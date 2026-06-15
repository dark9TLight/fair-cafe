import { useState, useEffect } from 'react';
import { Card } from '../../components/ui/Card';
import { Badge } from '../../components/ui/Badge';
import { Modal } from '../../components/ui/Modal';
import { Button } from '../../components/ui/Button';
import { orderService } from '../../services/orderService';
import { formatCurrency, formatDate, getStatusColor } from '../../utils/formatters';
import { Clock, Coffee } from 'lucide-react';
import type { Order } from '../../types';

const statusTabs = ['ALL', 'PENDING', 'PREPARING', 'READY', 'COMPLETED'];

export function OrdersPage() {
  const [orders, setOrders] = useState<Order[]>([]);
  const [activeTab, setActiveTab] = useState('ALL');
  const [loading, setLoading] = useState(true);
  const [selectedOrder, setSelectedOrder] = useState<Order | null>(null);
  const [updating, setUpdating] = useState(false);

  useEffect(() => {
    loadOrders();
  }, [activeTab]);

  const loadOrders = async () => {
    setLoading(true);
    try {
      if (activeTab === 'ALL') {
        const page = await orderService.getOrders(0);
        setOrders(page.content);
      } else {
        const data = await orderService.getOrdersByStatus(activeTab);
        setOrders(data);
      }
    } finally {
      setLoading(false);
    }
  };

  const handleStatusUpdate = async (id: number, status: string) => {
    setUpdating(true);
    try {
      const updated = await orderService.updateStatus(id, status);
      setSelectedOrder(updated);
      loadOrders();
    } finally {
      setUpdating(false);
    }
  };

  const getNextStatus = (current: string): { status: string; label: string; color: string } | null => {
    const flow: Record<string, { status: string; label: string; color: string }> = {
      PENDING: { status: 'PREPARING', label: 'Start Preparing', color: 'bg-blue-600' },
      PREPARING: { status: 'READY', label: 'Mark Ready', color: 'bg-green-600' },
      READY: { status: 'COMPLETED', label: 'Complete', color: 'bg-gray-600' },
    };
    return flow[current] || null;
  };

  return (
    <div>
      <div className="flex items-center justify-between mb-6">
        <h1 className="text-2xl font-bold text-gray-900">Orders</h1>
      </div>

      <div className="flex gap-2 mb-4 overflow-x-auto">
        {statusTabs.map((tab) => (
          <button
            key={tab}
            onClick={() => setActiveTab(tab)}
            className={`px-4 py-2 rounded-lg text-sm font-medium whitespace-nowrap ${
              activeTab === tab ? 'bg-cafe-600 text-white' : 'bg-white text-gray-600 border border-gray-200 hover:bg-gray-50'
            }`}
          >
            {tab === 'ALL' ? 'All Orders' : tab.charAt(0) + tab.slice(1).toLowerCase()}
          </button>
        ))}
      </div>

      {loading ? (
        <div className="flex justify-center py-12">
          <div className="animate-spin h-8 w-8 border-4 border-cafe-600 border-t-transparent rounded-full" />
        </div>
      ) : orders.length === 0 ? (
        <div className="text-center py-12 text-gray-400">
          <Coffee className="w-12 h-12 mx-auto mb-3 opacity-50" />
          <p>No orders found</p>
        </div>
      ) : (
        <div className="grid gap-4 md:grid-cols-2 lg:grid-cols-3">
          {orders.map((order) => (
            <Card key={order.id} onClick={() => setSelectedOrder(order)} className="p-4">
              <div className="flex items-start justify-between mb-3">
                <div>
                  <p className="font-semibold text-gray-900">#{order.orderNumber}</p>
                  <p className="text-xs text-gray-500 flex items-center gap-1 mt-1">
                    <Clock className="w-3 h-3" /> {formatDate(order.createdAt)}
                  </p>
                </div>
                <Badge className={getStatusColor(order.status)}>{order.status}</Badge>
              </div>
              <div className="text-sm text-gray-500 mb-2">
                {order.orderType} {order.tableNumber && `· Table ${order.tableNumber}`} · {order.cashierName}
              </div>
              <div className="text-sm space-y-1 mb-3">
                {order.items.slice(0, 3).map((item) => (
                  <div key={item.id} className="flex justify-between">
                    <span className="text-gray-600">{item.quantity}x {item.menuItemName}</span>
                  </div>
                ))}
                {order.items.length > 3 && <p className="text-xs text-gray-400">+{order.items.length - 3} more items</p>}
              </div>
              <div className="flex justify-between items-center pt-2 border-t border-gray-100">
                <span className="text-sm text-gray-500">{order.items.length} item(s)</span>
                <span className="font-bold text-cafe-600">{formatCurrency(order.total)}</span>
              </div>
            </Card>
          ))}
        </div>
      )}

      <Modal open={!!selectedOrder} onClose={() => setSelectedOrder(null)} title={`Order #${selectedOrder?.orderNumber}`} size="lg">
        {selectedOrder && (
          <div className="space-y-4">
            <div className="flex items-center justify-between bg-gray-50 p-3 rounded-lg">
              <div>
                <Badge className={getStatusColor(selectedOrder.status)}>{selectedOrder.status}</Badge>
                <p className="text-sm text-gray-500 mt-1">
                  {selectedOrder.orderType} {selectedOrder.tableNumber && `· Table ${selectedOrder.tableNumber}`} · {selectedOrder.cashierName}
                </p>
              </div>
              <p className="text-xs text-gray-400">{formatDate(selectedOrder.createdAt)}</p>
            </div>

            <div className="space-y-2">
              <h3 className="font-medium text-sm text-gray-700">Items</h3>
              {selectedOrder.items.map((item) => (
                <div key={item.id} className="flex justify-between text-sm py-2 border-b border-gray-100">
                  <div>
                    <p className="font-medium">{item.quantity}x {item.menuItemName}</p>
                    {item.modifiers.length > 0 && (
                      <p className="text-xs text-gray-500">{item.modifiers.map((m) => m.modifierName).join(', ')}</p>
                    )}
                  </div>
                  <p className="font-medium">{formatCurrency(item.totalPrice)}</p>
                </div>
              ))}
            </div>

            <div className="border-t border-gray-200 pt-3 space-y-1">
              <div className="flex justify-between text-sm"><span className="text-gray-500">Subtotal</span><span>{formatCurrency(selectedOrder.subtotal)}</span></div>
              <div className="flex justify-between text-sm"><span className="text-gray-500">Tax</span><span>{formatCurrency(selectedOrder.tax)}</span></div>
              <div className="flex justify-between font-bold text-base"><span>Total</span><span className="text-cafe-600">{formatCurrency(selectedOrder.total)}</span></div>
            </div>

            {getNextStatus(selectedOrder.status) && (
              <Button
                className="w-full"
                loading={updating}
                onClick={() => handleStatusUpdate(selectedOrder.id, getNextStatus(selectedOrder.status)!.status)}
              >
                {getNextStatus(selectedOrder.status)!.label}
              </Button>
            )}
          </div>
        )}
      </Modal>
    </div>
  );
}
