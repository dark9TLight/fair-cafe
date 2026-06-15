import { useState, useEffect } from 'react';
import { Card } from '../../components/ui/Card';
import { Badge } from '../../components/ui/Badge';
import { inventoryService } from '../../services/inventoryService';
import { Package, AlertTriangle } from 'lucide-react';

interface InventoryItem {
  id: number;
  name: string;
  unit: string;
  stockQuantity: number;
  lowStockThreshold: number;
  isLowStock: boolean;
}

export function InventoryPage() {
  const [items, setItems] = useState<InventoryItem[]>([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    loadInventory();
  }, []);

  const loadInventory = async () => {
    try {
      const data = await inventoryService.getAll();
      setItems(data);
    } finally {
      setLoading(false);
    }
  };

  if (loading) {
    return (
      <div className="flex justify-center py-12">
        <div className="animate-spin h-8 w-8 border-4 border-cafe-600 border-t-transparent rounded-full" />
      </div>
    );
  }

  const lowStockItems = items.filter((i) => i.isLowStock);

  return (
    <div>
      <div className="flex items-center justify-between mb-6">
        <h1 className="text-2xl font-bold text-gray-900">Inventory</h1>
        {lowStockItems.length > 0 && (
          <div className="flex items-center gap-2 text-sm text-red-600 bg-red-50 px-3 py-1.5 rounded-lg">
            <AlertTriangle className="w-4 h-4" />
            {lowStockItems.length} item(s) low on stock
          </div>
        )}
      </div>

      <div className="grid gap-4 md:grid-cols-2 lg:grid-cols-3">
        {items.map((item) => (
          <Card key={item.id} className="p-4">
            <div className="flex items-start gap-3">
              <div className="w-10 h-10 bg-gray-100 rounded-lg flex items-center justify-center shrink-0">
                <Package className="w-5 h-5 text-gray-500" />
              </div>
              <div className="flex-1 min-w-0">
                <h3 className="font-medium text-gray-900 truncate">{item.name}</h3>
                <p className="text-sm text-gray-500">Unit: {item.unit}</p>
              </div>
            </div>
            <div className="mt-3 flex items-center justify-between">
              <div>
                <span className="text-lg font-bold">{item.stockQuantity}</span>
                <span className="text-sm text-gray-500 ml-1">{item.unit}</span>
              </div>
              {item.isLowStock && <Badge className="bg-red-100 text-red-800">Low Stock</Badge>}
            </div>
          </Card>
        ))}
      </div>
    </div>
  );
}
