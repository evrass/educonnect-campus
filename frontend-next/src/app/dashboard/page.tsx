// ==================== src/app/dashboard/page.tsx ====================
'use client';

import { useAuth } from '@/hooks/useAuth';
import { useStudent } from '@/hooks/useStudent';
import { useEnrollments } from '@/hooks/useEnrollments';
import { Badge } from '@/components/ui/Badge';
import { LoadingSpinner } from '@/components/layout/LoadingSpinner';
import Link from 'next/link';
import {
  BookOpen, GraduationCap, CreditCard, FileText,
  TrendingUp, ArrowRight, User, AlertCircle, ChevronRight,
} from 'lucide-react';
import { clsx } from 'clsx';

export default function DashboardPage() {
  const { user } = useAuth();
  const { profile, isLoading: profileLoading } = useStudent();
  const { enrollments, isLoading: enrollmentsLoading } = useEnrollments();

  if (profileLoading || enrollmentsLoading) return <LoadingSpinner />;

  const activeEnrollments = enrollments.filter(e => e.status === 'ACTIVE');
  const pendingPayments   = enrollments.filter(e => e.paymentStatus !== 'PAID');
  const totalPaid  = enrollments.reduce((s, e) => s + e.amountPaid, 0);
  const totalDue   = enrollments.reduce((s, e) => s + e.amountDue,  0);

  const STATS = [
    {
      label:   'Inscriptions Actives',
      value:   activeEnrollments.length,
      icon:    BookOpen,
      iconBg:  'bg-primary-100',
      iconClr: 'text-primary-600',
      trend:   null,
    },
    {
      label:   'Total Cours',
      value:   enrollments.length,
      icon:    GraduationCap,
      iconBg:  'bg-success-100',
      iconClr: 'text-success-600',
      trend:   null,
    },
    {
      label:   'Paiements en attente',
      value:   pendingPayments.length,
      icon:    CreditCard,
      iconBg:  'bg-amber-100',
      iconClr: 'text-amber-600',
      trend:   pendingPayments.length > 0 ? 'warn' : null,
    },
    {
      label:   'Total Payé',
      value:   `${totalPaid.toFixed(0)} €`,
      icon:    TrendingUp,
      iconBg:  'bg-accent-100',
      iconClr: 'text-accent-600',
      trend:   null,
    },
  ];

  const QUICK_ACTIONS = [
    { href: '/courses',     label: 'Parcourir les cours',   icon: BookOpen,     bg: 'bg-primary-50',  clr: 'text-primary-700',  border: 'border-primary-100' },
    { href: '/enrollments', label: 'Mes inscriptions',      icon: GraduationCap,bg: 'bg-success-50',  clr: 'text-success-700',  border: 'border-success-100' },
    { href: '/documents',   label: 'Mes documents',         icon: FileText,     bg: 'bg-amber-50',    clr: 'text-amber-700',    border: 'border-amber-100' },
    { href: '/profile',     label: 'Mon profil',            icon: User,         bg: 'bg-accent-50',   clr: 'text-accent-700',   border: 'border-accent-100' },
  ];

  return (
    <div className="min-h-screen bg-neutral-50">

      {/* ── Header ──────────────────────────────────────────── */}
      <div className="relative overflow-hidden bg-gradient-to-br from-primary-950 via-primary-900 to-accent-900">
        <div className="absolute inset-0 bg-[linear-gradient(rgba(255,255,255,0.04)_1px,transparent_1px),linear-gradient(90deg,rgba(255,255,255,0.04)_1px,transparent_1px)] bg-[size:28px_28px]" />
        <div className="absolute top-0 right-0 w-80 h-80 bg-accent-600/20 rounded-full blur-[100px] pointer-events-none" />

        <div className="relative max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-10">
          <div className="flex items-center gap-4">
            <div className="w-12 h-12 rounded-2xl bg-white/10 border border-white/20 flex items-center justify-center text-white text-lg font-bold shrink-0">
              {user?.firstName?.[0]?.toUpperCase() ?? '?'}
            </div>
            <div>
              <p className="text-sm text-white/60 font-medium">Bonjour 👋</p>
              <h1 className="text-2xl font-bold text-white leading-tight">
                {user?.firstName} {user?.lastName}
              </h1>
            </div>
          </div>
        </div>

        <div className="absolute bottom-0 left-0 right-0">
          <svg viewBox="0 0 1440 32" fill="none"><path d="M0 32L1440 32L1440 16C1200 0 960 32 720 16C480 0 240 32 0 16L0 32Z" fill="#f8fafc" /></svg>
        </div>
      </div>

      <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8">

        {/* ── Alerte paiements en attente ──────────────────── */}
        {totalDue > 0 && (
          <div className="mb-6 flex items-start gap-3 p-4 bg-amber-50 border border-amber-200 rounded-2xl animate-fade-in">
            <AlertCircle size={18} className="text-amber-600 shrink-0 mt-0.5" />
            <div className="flex-1 min-w-0">
              <p className="text-sm font-semibold text-amber-900">
                {pendingPayments.length} paiement{pendingPayments.length > 1 ? 's' : ''} en attente —{' '}
                {totalDue.toFixed(0)} € à régler
              </p>
              <p className="text-xs text-amber-700 mt-0.5">Réglez vos frais pour éviter la suspension de votre inscription.</p>
            </div>
            <Link
              href="/enrollments"
              className="shrink-0 px-3.5 py-1.5 text-xs font-semibold text-amber-700 bg-amber-100 hover:bg-amber-200 rounded-lg transition-colors"
            >
              Payer maintenant
            </Link>
          </div>
        )}

        {/* ── Stats ───────────────────────────────────────── */}
        <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4 mb-8">
          {STATS.map(({ label, value, icon: Icon, iconBg, iconClr, trend }) => (
            <div
              key={label}
              className="bg-white rounded-2xl border border-neutral-200/80 p-5
                shadow-[0_1px_3px_0_rgba(15,23,42,0.06)]
                hover:shadow-[0_6px_16px_-2px_rgba(15,23,42,0.08)] hover:-translate-y-0.5
                transition-all duration-200"
            >
              <div className="flex items-center justify-between mb-3">
                <div className={clsx('w-10 h-10 rounded-xl flex items-center justify-center', iconBg)}>
                  <Icon size={18} className={iconClr} />
                </div>
                {trend === 'warn' && (
                  <span className="w-2 h-2 rounded-full bg-amber-500 animate-pulse" />
                )}
              </div>
              <p className="text-2xl font-bold text-neutral-900">{value}</p>
              <p className="text-xs text-neutral-500 mt-1">{label}</p>
            </div>
          ))}
        </div>

        <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">

          {/* ── Colonne principale ──────────────────────────── */}
          <div className="lg:col-span-2 space-y-6">

            {/* Profil étudiant */}
            <div className="bg-white rounded-2xl border border-neutral-200/80 shadow-[0_1px_3px_0_rgba(15,23,42,0.06)]">
              <div className="px-6 py-4 border-b border-neutral-100 flex items-center justify-between">
                <h2 className="text-base font-semibold text-neutral-900">Profil Étudiant</h2>
                <Link href="/profile" className="text-xs font-medium text-primary-600 hover:text-primary-700 flex items-center gap-1 transition-colors">
                  Voir complet <ChevronRight size={12} />
                </Link>
              </div>
              <div className="p-6">
                {profile ? (
                  <div className="space-y-0 divide-y divide-neutral-50">
                    {[
                      { label: "Numéro d'étudiant", value: profile.studentNumber },
                      { label: "Niveau d'études",   value: profile.currentStudyLevel },
                      { label: 'Nationalité',       value: profile.nationality },
                    ].map(({ label, value }) => (
                      <div key={label} className="flex items-center justify-between py-3 first:pt-0 last:pb-0">
                        <span className="text-sm text-neutral-500">{label}</span>
                        <span className="text-sm font-medium text-neutral-900">{value}</span>
                      </div>
                    ))}
                    <div className="flex items-center justify-between py-3">
                      <span className="text-sm text-neutral-500">Statut</span>
                      <Badge
                        variant={profile.status === 'ACTIVE' ? 'success' : 'warning'}
                        dot
                      >
                        {profile.status}
                      </Badge>
                    </div>
                  </div>
                ) : (
                  <div className="text-center py-10">
                    <div className="w-14 h-14 bg-neutral-100 rounded-full flex items-center justify-center mx-auto mb-4">
                      <FileText size={24} className="text-neutral-400" />
                    </div>
                    <p className="text-sm text-neutral-600 mb-4">Votre profil n'est pas encore complet</p>
                    <Link
                      href="/profile/complete"
                      className="inline-flex items-center gap-2 px-5 py-2.5 text-sm font-semibold text-white rounded-[10px]
                        bg-gradient-to-r from-primary-600 to-accent-600
                        shadow-[0_1px_2px_rgba(0,0,0,0.12),inset_0_1px_0_rgba(255,255,255,0.12)]
                        hover:from-primary-700 hover:to-accent-700 transition-all"
                    >
                      Compléter mon profil
                      <ArrowRight size={14} />
                    </Link>
                  </div>
                )}
              </div>
            </div>

            {/* Inscriptions récentes */}
            <div className="bg-white rounded-2xl border border-neutral-200/80 shadow-[0_1px_3px_0_rgba(15,23,42,0.06)]">
              <div className="px-6 py-4 border-b border-neutral-100 flex items-center justify-between">
                <h2 className="text-base font-semibold text-neutral-900">Mes Inscriptions</h2>
                <Link href="/enrollments" className="text-xs font-medium text-primary-600 hover:text-primary-700 flex items-center gap-1 transition-colors">
                  Voir tout <ChevronRight size={12} />
                </Link>
              </div>
              <div className="divide-y divide-neutral-50">
                {enrollments.length > 0 ? (
                  enrollments.slice(0, 3).map(enrollment => (
                    <div key={enrollment.id} className="px-6 py-4 hover:bg-neutral-50/60 transition-colors">
                      <div className="flex items-start justify-between gap-3 mb-3">
                        <div className="min-w-0">
                          <h3 className="text-sm font-semibold text-neutral-900 truncate">{enrollment.courseName}</h3>
                          <p className="text-xs text-neutral-400 mt-0.5 font-mono">
                            {enrollment.enrollmentNumber} · {enrollment.academicYear}
                          </p>
                        </div>
                        <Badge variant={enrollment.status === 'ACTIVE' ? 'success' : 'warning'} dot size="sm">
                          {enrollment.status}
                        </Badge>
                      </div>

                      {/* Barre de progression paiement */}
                      <div className="mb-2">
                        <div className="flex items-center justify-between text-xs text-neutral-500 mb-1.5">
                          <span>Paiement</span>
                          <span className="font-semibold text-neutral-700">
                            {enrollment.paymentPercentage?.toFixed(0)}%
                          </span>
                        </div>
                        <div className="h-1.5 bg-neutral-100 rounded-full overflow-hidden">
                          <div
                            className="h-full rounded-full bg-gradient-to-r from-primary-500 to-accent-500 transition-all duration-500"
                            style={{ width: `${Math.min(enrollment.paymentPercentage ?? 0, 100)}%` }}
                          />
                        </div>
                        <div className="flex items-center justify-between text-xs text-neutral-400 mt-1">
                          <span>{enrollment.amountPaid?.toLocaleString('fr-FR')} {enrollment.currency} payé</span>
                          <span>{enrollment.totalAmount?.toLocaleString('fr-FR')} {enrollment.currency} total</span>
                        </div>
                      </div>

                      {enrollment.paymentStatus !== 'PAID' && (
                        <Link
                          href={`/enrollments/${enrollment.id}/payment`}
                          className="inline-flex items-center gap-1.5 text-xs font-semibold text-primary-600 hover:text-primary-700 transition-colors mt-1"
                        >
                          Régler le solde
                          <ArrowRight size={11} />
                        </Link>
                      )}
                    </div>
                  ))
                ) : (
                  <div className="px-6 py-10 text-center">
                    <div className="w-12 h-12 bg-neutral-100 rounded-full flex items-center justify-center mx-auto mb-3">
                      <GraduationCap size={22} className="text-neutral-400" />
                    </div>
                    <p className="text-sm text-neutral-600 mb-4">Aucune inscription pour le moment</p>
                    <Link
                      href="/courses"
                      className="inline-flex items-center gap-2 px-4 py-2 text-sm font-semibold text-primary-600 bg-primary-50 hover:bg-primary-100 rounded-xl transition-colors"
                    >
                      Parcourir les cours <ArrowRight size={14} />
                    </Link>
                  </div>
                )}
              </div>
            </div>
          </div>

          {/* ── Sidebar ─────────────────────────────────────── */}
          <div className="space-y-6">
            {/* Actions rapides */}
            <div className="bg-white rounded-2xl border border-neutral-200/80 shadow-[0_1px_3px_0_rgba(15,23,42,0.06)]">
              <div className="px-5 py-4 border-b border-neutral-100">
                <h2 className="text-base font-semibold text-neutral-900">Actions Rapides</h2>
              </div>
              <div className="p-4 space-y-2">
                {QUICK_ACTIONS.map(({ href, label, icon: Icon, bg, clr, border }) => (
                  <Link
                    key={href}
                    href={href}
                    className={clsx(
                      'flex items-center gap-3 px-4 py-3 rounded-xl border transition-all duration-150 group',
                      bg, border,
                      'hover:shadow-[0_2px_8px_rgba(0,0,0,0.06)] hover:-translate-y-0.5',
                    )}
                  >
                    <Icon size={16} className={clr} />
                    <span className={clsx('text-sm font-medium flex-1', clr)}>{label}</span>
                    <ChevronRight size={13} className={clsx('transition-transform group-hover:translate-x-0.5', clr, 'opacity-60')} />
                  </Link>
                ))}
              </div>
            </div>

            {/* Progression globale */}
            {enrollments.length > 0 && (
              <div className="bg-white rounded-2xl border border-neutral-200/80 shadow-[0_1px_3px_0_rgba(15,23,42,0.06)] p-5">
                <h2 className="text-sm font-semibold text-neutral-900 mb-4">Vue d'ensemble financière</h2>
                <div className="space-y-4">
                  <div>
                    <div className="flex justify-between text-xs text-neutral-500 mb-1.5">
                      <span>Montant total</span>
                      <span className="font-semibold text-neutral-700">
                        {(totalPaid + totalDue).toFixed(0)} €
                      </span>
                    </div>
                    <div className="h-2 bg-neutral-100 rounded-full overflow-hidden">
                      <div
                        className="h-full rounded-full bg-gradient-to-r from-primary-500 to-accent-500"
                        style={{
                          width: totalPaid + totalDue > 0
                            ? `${(totalPaid / (totalPaid + totalDue)) * 100}%`
                            : '0%'
                        }}
                      />
                    </div>
                    <div className="flex justify-between text-xs mt-1.5">
                      <span className="text-success-600 font-medium">{totalPaid.toFixed(0)} € payé</span>
                      <span className="text-amber-600 font-medium">{totalDue.toFixed(0)} € restant</span>
                    </div>
                  </div>
                </div>
              </div>
            )}
          </div>
        </div>
      </div>
    </div>
  );
}
