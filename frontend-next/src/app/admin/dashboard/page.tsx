// ==================== src/app/admin/dashboard/page.tsx ====================
'use client';

import { useState, useEffect } from 'react';
import { Card } from '@/components/ui/Card';
import { Badge } from '@/components/ui/Badge';
import { LoadingSpinner } from '@/components/layout/LoadingSpinner';
import apiClient from '@/lib/api/client';
import { 
  Users, GraduationCap, BookOpen, CreditCard, 
  TrendingUp, TrendingDown, DollarSign, FileText 
} from 'lucide-react';
import { BarChart, Bar, XAxis, YAxis, CartesianGrid, Tooltip, ResponsiveContainer } from 'recharts';

export default function AdminDashboard() {
  const [stats, setStats] = useState<any>(null);
  const [students, setStudents] = useState<any[]>([]);
  const [enrollments, setEnrollments] = useState<any[]>([]);
  const [isLoading, setIsLoading] = useState(true);

  useEffect(() => {
    loadDashboardData();
  }, []);

  const loadDashboardData = async () => {
    try {
      const [studentsRes, enrollmentsRes] = await Promise.all([
        apiClient.get('/api/students?size=5'),
        apiClient.get('/api/enrollments?size=10'),
      ]);

      setStudents(studentsRes.data.content || []);
      setEnrollments(enrollmentsRes.data.content || []);

      // Calculate stats
      const totalStudents = studentsRes.data.totalElements || 0;
      const activeEnrollments = enrollmentsRes.data.content?.filter((e: any) => 
        e.status === 'ACTIVE'
      ).length || 0;
      const pendingPayments = enrollmentsRes.data.content?.filter((e: any) => 
        e.paymentStatus !== 'PAID'
      ).length || 0;
      const totalRevenue = enrollmentsRes.data.content?.reduce((sum: number, e: any) => 
        sum + e.amountPaid, 0
      ) || 0;

      setStats({
        totalStudents,
        activeEnrollments,
        pendingPayments,
        totalRevenue,
      });

      setIsLoading(false);
    } catch (error) {
      console.error('Error loading dashboard data:', error);
      setIsLoading(false);
    }
  };

  if (isLoading) {
    return <LoadingSpinner />;
  }

  return (
    <div className="min-h-screen bg-gray-50">
      {/* Header */}
      <div className="bg-white shadow-sm border-b">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-6">
          <h1 className="text-3xl font-bold text-gray-900">Dashboard Administrateur</h1>
          <p className="text-gray-600 mt-1">Vue d'ensemble de la plateforme EduConnect</p>
        </div>
      </div>

      <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
        {/* Stats Cards */}
        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-6 mb-8">
          <Card className="bg-gradient-to-br from-blue-500 to-blue-600 text-white">
            <div className="flex items-center justify-between">
              <div>
                <p className="text-blue-100 text-sm">Total Étudiants</p>
                <p className="text-3xl font-bold mt-1">{stats?.totalStudents || 0}</p>
                <div className="flex items-center mt-2 text-blue-100 text-sm">
                  <TrendingUp size={16} className="mr-1" />
                  <span>+12% ce mois</span>
                </div>
              </div>
              <div className="bg-blue-400 bg-opacity-30 p-3 rounded-lg">
                <Users size={32} />
              </div>
            </div>
          </Card>

          <Card className="bg-gradient-to-br from-green-500 to-green-600 text-white">
            <div className="flex items-center justify-between">
              <div>
                <p className="text-green-100 text-sm">Inscriptions Actives</p>
                <p className="text-3xl font-bold mt-1">{stats?.activeEnrollments || 0}</p>
                <div className="flex items-center mt-2 text-green-100 text-sm">
                  <TrendingUp size={16} className="mr-1" />
                  <span>+8% ce mois</span>
                </div>
              </div>
              <div className="bg-green-400 bg-opacity-30 p-3 rounded-lg">
                <GraduationCap size={32} />
              </div>
            </div>
          </Card>

          <Card className="bg-gradient-to-br from-yellow-500 to-yellow-600 text-white">
            <div className="flex items-center justify-between">
              <div>
                <p className="text-yellow-100 text-sm">Paiements en attente</p>
                <p className="text-3xl font-bold mt-1">{stats?.pendingPayments || 0}</p>
                <div className="flex items-center mt-2 text-yellow-100 text-sm">
                  <TrendingDown size={16} className="mr-1" />
                  <span>-3% ce mois</span>
                </div>
              </div>
              <div className="bg-yellow-400 bg-opacity-30 p-3 rounded-lg">
                <CreditCard size={32} />
              </div>
            </div>
          </Card>

          <Card className="bg-gradient-to-br from-purple-500 to-purple-600 text-white">
            <div className="flex items-center justify-between">
              <div>
                <p className="text-purple-100 text-sm">Revenus Totaux</p>
                <p className="text-3xl font-bold mt-1">
                  {stats?.totalRevenue?.toFixed(0) || 0} €
                </p>
                <div className="flex items-center mt-2 text-purple-100 text-sm">
                  <TrendingUp size={16} className="mr-1" />
                  <span>+15% ce mois</span>
                </div>
              </div>
              <div className="bg-purple-400 bg-opacity-30 p-3 rounded-lg">
                <DollarSign size={32} />
              </div>
            </div>
          </Card>
        </div>

        <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
          {/* Recent Students */}
          <div className="lg:col-span-2">
            <Card>
              <div className="flex justify-between items-center mb-4">
                <h2 className="text-xl font-semibold">Étudiants Récents</h2>
                <a href="/admin/students" className="text-primary-600 hover:text-primary-700 text-sm">
                  Voir tous
                </a>
              </div>
              <div className="overflow-x-auto">
                <table className="w-full">
                  <thead className="bg-gray-50 border-b">
                    <tr>
                      <th className="px-4 py-3 text-left text-xs font-medium text-gray-500 uppercase">
                        Étudiant
                      </th>
                      <th className="px-4 py-3 text-left text-xs font-medium text-gray-500 uppercase">
                        Numéro
                      </th>
                      <th className="px-4 py-3 text-left text-xs font-medium text-gray-500 uppercase">
                        Statut
                      </th>
                      <th className="px-4 py-3 text-left text-xs font-medium text-gray-500 uppercase">
                        Date
                      </th>
                    </tr>
                  </thead>
                  <tbody className="divide-y divide-gray-200">
                    {students.map((student) => (
                      <tr key={student.id} className="hover:bg-gray-50">
                        <td className="px-4 py-3">
                          <div>
                            <p className="font-medium text-gray-900">{student.fullName}</p>
                            <p className="text-sm text-gray-500">{student.email}</p>
                          </div>
                        </td>
                        <td className="px-4 py-3 text-sm text-gray-600">
                          {student.studentNumber}
                        </td>
                        <td className="px-4 py-3">
                          <Badge variant={student.status === 'ACTIVE' ? 'success' : 'warning'}>
                            {student.status}
                          </Badge>
                        </td>
                        <td className="px-4 py-3 text-sm text-gray-600">
                          {new Date(student.createdAt).toLocaleDateString()}
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            </Card>

            {/* Revenue Chart */}
            <Card className="mt-6">
              <h2 className="text-xl font-semibold mb-4">Revenus Mensuels</h2>
              <ResponsiveContainer width="100%" height={300}>
                <BarChart data={[
                  { month: 'Jan', revenue: 45000 },
                  { month: 'Fév', revenue: 52000 },
                  { month: 'Mar', revenue: 48000 },
                  { month: 'Avr', revenue: 61000 },
                  { month: 'Mai', revenue: 58000 },
                  { month: 'Juin', revenue: 67000 },
                ]}>
                  <CartesianGrid strokeDasharray="3 3" />
                  <XAxis dataKey="month" />
                  <YAxis />
                  <Tooltip />
                  <Bar dataKey="revenue" fill="#3b82f6" />
                </BarChart>
              </ResponsiveContainer>
            </Card>
          </div>

          {/* Recent Enrollments */}
          <div>
            <Card>
              <h2 className="text-xl font-semibold mb-4">Inscriptions Récentes</h2>
              <div className="space-y-4">
                {enrollments.slice(0, 5).map((enrollment) => (
                  <div key={enrollment.id} className="border-b pb-3 last:border-b-0">
                    <p className="font-medium text-gray-900 text-sm">
                      {enrollment.courseName}
                    </p>
                    <p className="text-xs text-gray-500 mt-1">
                      {enrollment.studentName}
                    </p>
                    <div className="flex justify-between items-center mt-2">
                      <Badge variant={enrollment.paymentStatus === 'PAID' ? 'success' : 'warning'} size="sm">
                        {enrollment.paymentStatus}
                      </Badge>
                      <span className="text-xs text-gray-600">
                        {enrollment.totalAmount} {enrollment.currency}
                      </span>
                    </div>
                  </div>
                ))}
              </div>
            </Card>

            {/* Quick Actions */}
            <Card className="mt-6">
              <h2 className="text-xl font-semibold mb-4">Actions Rapides</h2>
              <div className="space-y-3">
                <a
                  href="/admin/students"
                  className="block p-3 bg-blue-50 rounded-lg hover:bg-blue-100 transition-colors"
                >
                  <div className="flex items-center">
                    <Users className="text-blue-600" size={20} />
                    <span className="ml-3 font-medium text-blue-700">Gérer les étudiants</span>
                  </div>
                </a>

                <a
                  href="/admin/courses"
                  className="block p-3 bg-green-50 rounded-lg hover:bg-green-100 transition-colors"
                >
                  <div className="flex items-center">
                    <BookOpen className="text-green-600" size={20} />
                    <span className="ml-3 font-medium text-green-700">Gérer les cours</span>
                  </div>
                </a>

                <a
                  href="/admin/enrollments"
                  className="block p-3 bg-purple-50 rounded-lg hover:bg-purple-100 transition-colors"
                >
                  <div className="flex items-center">
                    <GraduationCap className="text-purple-600" size={20} />
                    <span className="ml-3 font-medium text-purple-700">Gérer les inscriptions</span>
                  </div>
                </a>

                <a
                  href="/admin/payments"
                  className="block p-3 bg-yellow-50 rounded-lg hover:bg-yellow-100 transition-colors"
                >
                  <div className="flex items-center">
                    <CreditCard className="text-yellow-600" size={20} />
                    <span className="ml-3 font-medium text-yellow-700">Gérer les paiements</span>
                  </div>
                </a>
              </div>
            </Card>
          </div>
        </div>
      </div>
    </div>
  );
}
