import { useState, useEffect } from 'react';
import { Card } from '../../components/ui/Card';
import { BarChart3, TrendingUp, ShoppingBag, DollarSign } from 'lucide-react';
import { formatCurrency } from '../../utils/formatters';

interface DailyReport {
  date: string;
  totalOrders: number;
  completedOrders: number;
  totalRevenue: number;
  averageOrderValue: number;
}

export function ReportsPage() {
  const [report, setReport] = useState<DailyReport | null>(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    fetchReport();
  }, []);

  const fetchReport = async () => {
    try {
      const res = await fetch('/api/v1/reports/daily-sales', {
        headers: { Authorization: `Bearer ${localStorage.getItem('token')}` },
      });
      const json = await res.json();
      setReport(json.data);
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

  if (!report) return <p className="text-gray-500">No report data available</p>;

  const stats = [
    { label: 'Total Orders', value: report.totalOrders, icon: ShoppingBag, color: 'bg-blue-500' },
    { label: 'Completed', value: report.completedOrders, icon: TrendingUp, color: 'bg-green-500' },
    { label: 'Revenue', value: formatCurrency(report.totalRevenue), icon: DollarSign, color: 'bg-cafe-600' },
    { label: 'Avg Order', value: formatCurrency(report.averageOrderValue), icon: BarChart3, color: 'bg-purple-500' },
  ];

  return (
    <div>
      <h1 className="text-2xl font-bold text-gray-900 mb-2">Daily Report</h1>
      <p className="text-gray-500 mb-6">{report.date}</p>

      <div className="grid gap-4 md:grid-cols-2 lg:grid-cols-4">
        {stats.map((stat) => (
          <Card key={stat.label} className="p-4">
            <div className="flex items-center gap-3">
              <div className={`w-10 h-10 ${stat.color} rounded-lg flex items-center justify-center`}>
                <stat.icon className="w-5 h-5 text-white" />
              </div>
              <div>
                <p className="text-sm text-gray-500">{stat.label}</p>
                <p className="text-lg font-bold text-gray-900">{stat.value}</p>
              </div>
            </div>
          </Card>
        ))}
      </div>
    </div>
  );
}
