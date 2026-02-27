// ==================== src/app/dashboard/page.tsx ====================
'use client';

import { useAuth } from '@/hooks/useAuth';
import { useStudent } from '@/hooks/useStudent';
import { useEnrollments } from '@/hooks/useEnrollments';
import { Card } from '@/components/ui/Card';
import { Badge } from '@/components/ui/Badge';
import { LoadingSpinner } from '@/components/layout/LoadingSpinner';
import Link from 'next/link';
import { BookOpen, GraduationCap, CreditCard, FileText, TrendingUp } from 'lucide-react';

export default function DashboardPage() {
  const { user } = useAuth();
  const { profile, isLoading: profileLoading } = useStudent();
  const { enrollments, isLoading: enrollmentsLoading } = useEnrollments();

  if (profileLoading || enrollmentsLoading) {
    return <LoadingSpinner />;
  }

  const activeEnrollments = enrollments.filter((e) => e.status === 'ACTIVE');
  const pendingPayments = enrollments.filter((e) => e.paymentStatus !== 'PAID');
  const totalPaid = enrollments.reduce((sum, e) => sum + e.amountPaid, 0);
  const totalDue = enrollments.reduce((sum, e) => sum + e.amountDue, 0);

  return (
    <div className="min-h-screen bg-gray-50">
      {/* Header */}
      <div className="bg-white shadow-sm border-b">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-6">
          <h1 className="text-3xl font-bold text-gray-900">
            Bonjour, {user?.firstName} ! 👋
          </h1>
          <p className="text-gray-600 mt-1">
            Bienvenue sur votre tableau de bord EduConnect Campus
          </p>
        </div>
      </div>

      <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
        {/* Stats Cards */}
        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-6 mb-8">
          <Card className="hover:shadow-md transition-shadow">
            <div className="flex items-center">
              <div className="bg-blue-100 p-3 rounded-lg">
                <BookOpen className="text-blue-600" size={24} />
              </div>
              <div className="ml-4">
                <p className="text-sm text-gray-600">Inscriptions Actives</p>
                <p className="text-2xl font-bold text-gray-900">{activeEnrollments.length}</p>
              </div>
            </div>
          </Card>

          <Card className="hover:shadow-md transition-shadow">
            <div className="flex items-center">
              <div className="bg-green-100 p-3 rounded-lg">
                <GraduationCap className="text-green-600" size={24} />
              </div>
              <div className="ml-4">
                <p className="text-sm text-gray-600">Total Cours</p>
                <p className="text-2xl font-bold text-gray-900">{enrollments.length}</p>
              </div>
            </div>
          </Card>

          <Card className="hover:shadow-md transition-shadow">
            <div className="flex items-center">
              <div className="bg-yellow-100 p-3 rounded-lg">
                <CreditCard className="text-yellow-600" size={24} />
              </div>
              <div className="ml-4">
                <p className="text-sm text-gray-600">Paiements en attente</p>
                <p className="text-2xl font-bold text-gray-900">{pendingPayments.length}</p>
              </div>
            </div>
          </Card>

          <Card className="hover:shadow-md transition-shadow">
            <div className="flex items-center">
              <div className="bg-purple-100 p-3 rounded-lg">
                <TrendingUp className="text-purple-600" size={24} />
              </div>
              <div className="ml-4">
                <p className="text-sm text-gray-600">Total Payé</p>
                <p className="text-2xl font-bold text-gray-900">{totalPaid.toFixed(0)} €</p>
              </div>
            </div>
          </Card>
        </div>

        <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
          {/* Profile Status */}
          <div className="lg:col-span-2">
            <Card>
              <h2 className="text-xl font-semibold mb-4">Profil Étudiant</h2>
              {profile ? (
                <div className="space-y-3">
                  <div className="flex justify-between items-center">
                    <span className="text-gray-600">Numéro d'étudiant</span>
                    <span className="font-medium">{profile.studentNumber}</span>
                  </div>
                  <div className="flex justify-between items-center">
                    <span className="text-gray-600">Statut</span>
                    <Badge variant={profile.status === 'ACTIVE' ? 'success' : 'warning'}>
                      {profile.status}
                    </Badge>
                  </div>
                  <div className="flex justify-between items-center">
                    <span className="text-gray-600">Niveau d'études</span>
                    <span className="font-medium">{profile.currentStudyLevel}</span>
                  </div>
                  <div className="flex justify-between items-center">
                    <span className="text-gray-600">Nationalité</span>
                    <span className="font-medium">{profile.nationality}</span>
                  </div>
                  <Link
                    href="/profile"
                    className="block w-full text-center mt-4 px-4 py-2 bg-primary-50 text-primary-700 rounded-lg hover:bg-primary-100"
                  >
                    Voir mon profil complet
                  </Link>
                </div>
              ) : (
                <div className="text-center py-8">
                  <FileText className="mx-auto text-gray-400 mb-4" size={48} />
                  <p className="text-gray-600 mb-4">Votre profil n'est pas encore complet</p>
                  <Link
                    href="/profile/complete"
                    className="inline-block px-6 py-3 bg-primary-600 text-white rounded-lg hover:bg-primary-700"
                  >
                    Compléter mon profil
                  </Link>
                </div>
              )}
            </Card>

            {/* Recent Enrollments */}
            <Card className="mt-6">
              <div className="flex justify-between items-center mb-4">
                <h2 className="text-xl font-semibold">Mes Inscriptions</h2>
                <Link href="/enrollments" className="text-primary-600 hover:text-primary-700 text-sm">
                  Voir tout
                </Link>
              </div>
              {enrollments.length > 0 ? (
                <div className="space-y-3">
                  {enrollments.slice(0, 3).map((enrollment) => (
                    <div key={enrollment.id} className="border rounded-lg p-4 hover:bg-gray-50">
                      <div className="flex justify-between items-start">
                        <div>
                          <h3 className="font-medium">{enrollment.courseName}</h3>
                          <p className="text-sm text-gray-600">
                            {enrollment.academicYear} • {enrollment.enrollmentNumber}
                          </p>
                        </div>
                        <Badge variant={enrollment.status === 'ACTIVE' ? 'success' : 'warning'}>
                          {enrollment.status}
                        </Badge>
                      </div>
                      <div className="mt-3 flex items-center justify-between">
                        <div className="text-sm">
                          <span className="text-gray-600">Paiement: </span>
                          <span className="font-medium">
                            {enrollment.paymentPercentage.toFixed(0)}% ({enrollment.amountPaid} / {enrollment.totalAmount} {enrollment.currency})
                          </span>
                        </div>
                        {enrollment.paymentStatus !== 'PAID' && (
                          <Link
                            href={`/enrollments/${enrollment.id}/payment`}
                            className="text-primary-600 hover:text-primary-700 text-sm font-medium"
                          >
                            Payer →
                          </Link>
                        )}
                      </div>
                    </div>
                  ))}
                </div>
              ) : (
                <div className="text-center py-8">
                  <p className="text-gray-600 mb-4">Vous n'avez aucune inscription</p>
                  <Link
                    href="/courses"
                    className="inline-block px-6 py-3 bg-primary-600 text-white rounded-lg hover:bg-primary-700"
                  >
                    Parcourir les cours
                  </Link>
                </div>
              )}
            </Card>
          </div>

          {/* Quick Actions */}
          <div>
            <Card>
              <h2 className="text-xl font-semibold mb-4">Actions Rapides</h2>
              <div className="space-y-3">
                <Link
                  href="/courses"
                  className="block p-4 bg-primary-50 rounded-lg hover:bg-primary-100 transition-colors"
                >
                  <div className="flex items-center">
                    <BookOpen className="text-primary-600" size={20} />
                    <span className="ml-3 font-medium text-primary-700">Parcourir les cours</span>
                  </div>
                </Link>

                <Link
                  href="/enrollments"
                  className="block p-4 bg-green-50 rounded-lg hover:bg-green-100 transition-colors"
                >
                  <div className="flex items-center">
                    <GraduationCap className="text-green-600" size={20} />
                    <span className="ml-3 font-medium text-green-700">Mes inscriptions</span>
                  </div>
                </Link>

                <Link
                  href="/documents"
                  className="block p-4 bg-yellow-50 rounded-lg hover:bg-yellow-100 transition-colors"
                >
                  <div className="flex items-center">
                    <FileText className="text-yellow-600" size={20} />
                    <span className="ml-3 font-medium text-yellow-700">Mes documents</span>
                  </div>
                </Link>

                <Link
                  href="/profile"
                  className="block p-4 bg-purple-50 rounded-lg hover:bg-purple-100 transition-colors"
                >
                  <div className="flex items-center">
                    <FileText className="text-purple-600" size={20} />
                    <span className="ml-3 font-medium text-purple-700">Mon profil</span>
                  </div>
                </Link>
              </div>
            </Card>

            {/* Payment Reminder */}
            {totalDue > 0 && (
              <Card className="mt-6 bg-yellow-50 border-yellow-200">
                <div className="flex items-start">
                  <CreditCard className="text-yellow-600 mt-1" size={20} />
                  <div className="ml-3">
                    <h3 className="font-semibold text-yellow-900">Paiements en attente</h3>
                    <p className="text-sm text-yellow-800 mt-1">
                      Vous avez {totalDue.toFixed(0)} € à régler
                    </p>
                    <Link
                      href="/enrollments"
                      className="inline-block mt-3 px-4 py-2 bg-yellow-600 text-white rounded-lg hover:bg-yellow-700 text-sm"
                    >
                      Voir les paiements
                    </Link>
                  </div>
                </div>
              </Card>
            )}
          </div>
        </div>
      </div>
    </div>
  );
}
