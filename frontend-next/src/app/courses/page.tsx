// ==================== src/app/courses/page.tsx ====================
'use client';

import { useState, useMemo } from 'react';
import { useCourses } from '@/hooks/useCourses';
import { Badge } from '@/components/ui/Badge';
import { Pagination } from '@/components/ui/Pagination';
import { LoadingSpinner } from '@/components/layout/LoadingSpinner';
import Link from 'next/link';
import {
  Clock, Users, BookOpen, Globe,
  Search, SlidersHorizontal, ArrowRight, GraduationCap,
} from 'lucide-react';
import { clsx } from 'clsx';

const LEVELS = [
  { value: '',           label: 'Tous les cours',  count: null },
  { value: 'LICENCE',    label: 'Licence',          count: null },
  { value: 'MASTER',     label: 'Master',           count: null },
  { value: 'DOCTORAT',   label: 'Doctorat',         count: null },
];

const PAGE_SIZE = 9;

const CARD_GRADIENTS = [
  'from-primary-600 to-accent-600',
  'from-accent-600 to-rose-500',
  'from-success-600 to-primary-500',
  'from-amber-500 to-orange-500',
  'from-sky-500 to-primary-600',
  'from-rose-500 to-accent-600',
];

export default function CoursesPage() {
  const { courses, isLoading } = useCourses();
  const [activeLevel, setActiveLevel] = useState('');
  const [search, setSearch] = useState('');
  const [currentPage, setCurrentPage] = useState(1);

  /* ── Filtrage ────────────────────────────────────────────── */
  const filtered = useMemo(() => {
    let list = courses;
    if (activeLevel) list = list.filter(c => c.level === activeLevel);
    if (search.trim()) {
      const q = search.toLowerCase();
      list = list.filter(
        c =>
          c.courseName?.toLowerCase().includes(q) ||
          c.courseCode?.toLowerCase().includes(q) ||
          c.description?.toLowerCase().includes(q),
      );
    }
    return list;
  }, [courses, activeLevel, search]);

  /* ── Pagination (côté client) ───────────────────────────── */
  const totalPages   = Math.max(1, Math.ceil(filtered.length / PAGE_SIZE));
  const safePage     = Math.min(currentPage, totalPages);
  const paginated    = filtered.slice((safePage - 1) * PAGE_SIZE, safePage * PAGE_SIZE);

  function handleLevelChange(val: string) {
    setActiveLevel(val);
    setCurrentPage(1);
  }
  function handleSearch(val: string) {
    setSearch(val);
    setCurrentPage(1);
  }

  /* Comptage par niveau */
  const levelCounts = useMemo(() => {
    const map: Record<string, number> = {};
    courses.forEach(c => { map[c.level] = (map[c.level] ?? 0) + 1; });
    return map;
  }, [courses]);

  if (isLoading) return <LoadingSpinner />;

  return (
    <div className="min-h-screen bg-neutral-50">

      {/* ── En-tête ─────────────────────────────────────────── */}
      <div className="relative overflow-hidden bg-gradient-to-br from-primary-950 via-primary-900 to-accent-900">
        <div className="absolute inset-0 bg-[linear-gradient(rgba(99,102,241,0.08)_1px,transparent_1px),linear-gradient(90deg,rgba(99,102,241,0.08)_1px,transparent_1px)] bg-[size:32px_32px]" />
        <div className="absolute top-0 right-0 w-96 h-96 bg-accent-600/20 rounded-full blur-[100px] pointer-events-none" />

        <div className="relative max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-16 lg:py-20">
          <div className="max-w-2xl">
            <p className="text-xs font-bold uppercase tracking-widest text-primary-300 mb-3">Catalogue</p>
            <h1 className="text-4xl lg:text-5xl font-bold text-white leading-tight mb-4">
              Nos programmes<br className="hidden sm:block" /> académiques
            </h1>
            <p className="text-lg text-white/60">
              {courses.length} formations disponibles — Licence, Master & Doctorat
            </p>
          </div>
        </div>

        <div className="absolute bottom-0 left-0 right-0">
          <svg viewBox="0 0 1440 40" fill="none"><path d="M0 40L1440 40L1440 20C1200 0 960 40 720 20C480 0 240 40 0 20L0 40Z" fill="#f8fafc" /></svg>
        </div>
      </div>

      <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-10">

        {/* ── Barre de recherche + filtres ─────────────────── */}
        <div className="flex flex-col lg:flex-row gap-4 mb-8">
          {/* Recherche */}
          <div className="relative flex-1 max-w-md">
            <Search size={16} className="absolute left-3.5 top-1/2 -translate-y-1/2 text-neutral-400 pointer-events-none" />
            <input
              type="text"
              placeholder="Rechercher un cours, code, programme…"
              value={search}
              onChange={e => handleSearch(e.target.value)}
              className="w-full pl-10 pr-4 py-2.5 text-sm bg-white border border-neutral-200 rounded-xl
                text-neutral-900 placeholder:text-neutral-400
                shadow-[0_1px_2px_rgba(0,0,0,0.05)]
                focus:outline-none focus:ring-2 focus:ring-primary-500/30 focus:border-primary-400
                transition-all duration-150"
            />
          </div>

          {/* Filtres niveaux */}
          <div className="flex items-center gap-2 flex-wrap">
            <SlidersHorizontal size={15} className="text-neutral-400 shrink-0" />
            {LEVELS.map(({ value, label }) => {
              const count = value ? (levelCounts[value] ?? 0) : courses.length;
              const active = activeLevel === value;
              return (
                <button
                  key={value}
                  onClick={() => handleLevelChange(value)}
                  className={clsx(
                    'px-4 py-2 text-sm font-semibold rounded-full border transition-all duration-150',
                    'focus:outline-none focus:ring-2 focus:ring-primary-500/30',
                    active
                      ? 'bg-primary-600 text-white border-primary-600 shadow-[0_1px_4px_rgba(79,70,229,0.3)]'
                      : 'bg-white text-neutral-600 border-neutral-200 hover:border-primary-300 hover:text-primary-600 hover:bg-primary-50',
                  )}
                >
                  {label}
                  {count > 0 && (
                    <span className={clsx(
                      'ml-1.5 text-xs font-bold',
                      active ? 'text-primary-200' : 'text-neutral-400',
                    )}>
                      {count}
                    </span>
                  )}
                </button>
              );
            })}
          </div>
        </div>

        {/* ── Résultat info ─────────────────────────────────── */}
        {(search || activeLevel) && (
          <p className="text-sm text-neutral-500 mb-6">
            <span className="font-semibold text-neutral-900">{filtered.length}</span>
            {' '}résultat{filtered.length !== 1 ? 's' : ''}
            {activeLevel && <> pour le niveau <span className="text-primary-600 font-medium">{activeLevel.toLowerCase()}</span></>}
            {search && <> correspondant à "<span className="text-primary-600 font-medium">{search}</span>"</>}
          </p>
        )}

        {/* ── Grille de cours ───────────────────────────────── */}
        {paginated.length > 0 ? (
          <>
            <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6 mb-10">
              {paginated.map((course, idx) => {
                const grad = CARD_GRADIENTS[idx % CARD_GRADIENTS.length];
                return (
                  <Link
                    key={course.id}
                    href={`/courses/${course.id}`}
                    className="group block bg-white rounded-2xl border border-neutral-200/80
                      shadow-[0_1px_3px_0_rgba(15,23,42,0.06)]
                      hover:shadow-[0_10px_25px_-3px_rgba(15,23,42,0.1),0_4px_6px_-4px_rgba(15,23,42,0.08)]
                      hover:-translate-y-1 transition-all duration-300 overflow-hidden"
                  >
                    {/* Header coloré */}
                    <div className={clsx('h-44 bg-gradient-to-br', grad, 'flex items-center justify-center relative overflow-hidden')}>
                      {/* Pattern décoratif */}
                      <div className="absolute inset-0 bg-[radial-gradient(circle_at_70%_30%,rgba(255,255,255,0.15),transparent_60%)]" />
                      <div className="absolute bottom-0 left-0 right-0 h-20 bg-gradient-to-t from-black/20 to-transparent" />
                      <BookOpen size={44} className="text-white/90 drop-shadow-sm relative z-10" />
                      {/* Badge niveau */}
                      <span className="absolute top-3 right-3 px-2 py-0.5 bg-white/20 backdrop-blur-sm text-white text-xs font-bold rounded-full border border-white/30">
                        {course.level}
                      </span>
                    </div>

                    <div className="p-5">
                      <div className="mb-3">
                        <h3 className="text-base font-semibold text-neutral-900 leading-snug mb-1 group-hover:text-primary-700 transition-colors line-clamp-2">
                          {course.courseName}
                        </h3>
                        <p className="text-xs text-neutral-400 font-mono">{course.courseCode}</p>
                      </div>

                      <p className="text-sm text-neutral-500 line-clamp-2 mb-4 leading-relaxed">
                        {course.description}
                      </p>

                      {/* Méta infos */}
                      <div className="grid grid-cols-2 gap-x-3 gap-y-2 mb-4">
                        <div className="flex items-center gap-1.5 text-xs text-neutral-500">
                          <Clock size={13} className="text-neutral-400 shrink-0" />
                          {course.durationMonths} mois
                        </div>
                        <div className="flex items-center gap-1.5 text-xs text-neutral-500">
                          <Users size={13} className="text-neutral-400 shrink-0" />
                          {course.availableSeats} places
                        </div>
                        <div className="flex items-center gap-1.5 text-xs text-neutral-500">
                          <Globe size={13} className="text-neutral-400 shrink-0" />
                          {course.language}
                        </div>
                        <div className="flex items-center gap-1.5 text-xs text-neutral-500">
                          <GraduationCap size={13} className="text-neutral-400 shrink-0" />
                          {course.level}
                        </div>
                      </div>

                      {/* Prix + statut */}
                      <div className="flex items-center justify-between pt-4 border-t border-neutral-100">
                        <div>
                          <p className="text-xl font-bold text-neutral-900">
                            {course.tuitionFees?.toLocaleString('fr-FR')} {course.currency}
                          </p>
                          <p className="text-xs text-neutral-400">Frais de scolarité</p>
                        </div>
                        <Badge
                          variant={course.isFull ? 'danger' : 'success'}
                          dot
                        >
                          {course.isFull ? 'Complet' : 'Ouvert'}
                        </Badge>
                      </div>

                      {/* CTA */}
                      <div className="mt-4 flex items-center justify-between">
                        <span className="text-sm font-semibold text-primary-600 group-hover:text-primary-700 flex items-center gap-1 transition-all">
                          Voir les détails
                          <ArrowRight size={14} className="group-hover:translate-x-0.5 transition-transform" />
                        </span>
                      </div>
                    </div>
                  </Link>
                );
              })}
            </div>

            {/* ── Pagination ───────────────────────────────── */}
            <Pagination
              currentPage={safePage}
              totalPages={totalPages}
              totalElements={filtered.length}
              pageSize={PAGE_SIZE}
              onPageChange={setCurrentPage}
            />
          </>
        ) : (
          /* État vide */
          <div className="text-center py-20">
            <div className="inline-flex items-center justify-center w-20 h-20 bg-neutral-100 rounded-full mb-5">
              <BookOpen size={36} className="text-neutral-400" />
            </div>
            <h3 className="text-xl font-semibold text-neutral-900 mb-2">Aucun cours trouvé</h3>
            <p className="text-neutral-500 mb-6">
              {search
                ? `Aucun résultat pour "${search}". Essayez un autre terme.`
                : 'Aucun programme disponible pour ce niveau pour le moment.'}
            </p>
            <button
              onClick={() => { setSearch(''); setActiveLevel(''); }}
              className="px-5 py-2.5 text-sm font-semibold text-primary-600 bg-primary-50 rounded-xl hover:bg-primary-100 transition-colors"
            >
              Réinitialiser les filtres
            </button>
          </div>
        )}
      </div>
    </div>
  );
}
