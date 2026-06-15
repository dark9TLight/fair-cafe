import { BrowserRouter, Routes, Route, Navigate } from 'react-router-dom';
import { AppShell } from './components/layout/AppShell';
import { POSPage } from './features/pos/POSPage';
import { OrdersPage } from './features/orders/OrdersPage';
import { InventoryPage } from './features/inventory/InventoryPage';
import { ReportsPage } from './features/reports/ReportsPage';

export default function App() {
  return (
    <BrowserRouter>
      <Routes>
        <Route path="/" element={<AppShell><POSPage /></AppShell>} />
        <Route path="/pos" element={<AppShell><POSPage /></AppShell>} />
        <Route path="/orders" element={<AppShell><OrdersPage /></AppShell>} />
        <Route path="/inventory" element={<AppShell><InventoryPage /></AppShell>} />
        <Route path="/reports" element={<AppShell><ReportsPage /></AppShell>} />
        <Route path="*" element={<Navigate to="/" replace />} />
      </Routes>
    </BrowserRouter>
  );
}
