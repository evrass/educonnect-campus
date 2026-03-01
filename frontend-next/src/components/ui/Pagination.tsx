// ==================== src/components/ui/Pagination.tsx ====================
'use client';

import { ChevronLeft, ChevronRight, ChevronsLeft, ChevronsRight } from 'lucide-react';
import { clsx } from 'clsx';

interface PaginationProps {
  currentPage: number;       // 0-indexed (Spring convention) or 1-indexed
  totalPages: number;
  totalElements?: number;
  pageSize?: number;
  onPageChange: (page: number) => void;
  /** Utiliser la convention 0-indexed (Spring). Par défaut : false (1-indexed) */
  zeroBased?: boolean;
  className?: string;
}

export function Pagination({
  currentPage,
  totalPages,
  totalElements,
  pageSize,
  onPageChange,
  zeroBased = false,
  className,
}: PaginationProps) {
  if (totalPages <= 1) return null;

  // Normalise en 1-indexed pour l'affichage
  const displayPage  = zeroBased ? currentPage + 1 : currentPage;
  const maxPage      = totalPages;
  const isFirst      = displayPage <= 1;
  const isLast       = displayPage >= maxPage;

  function goTo(page: number) {
    const clamped = Math.max(1, Math.min(page, maxPage));
    onPageChange(zeroBased ? clamped - 1 : clamped);
  }

  /* Génère les numéros à afficher avec des ellipses */
  function pageNumbers(): (number | '…')[] {
    const delta  = 1;   // fenêtre autour de la page courante
    const range: (number | '…')[] = [];
    let prev = 0;

    for (let i = 1; i <= maxPage; i++) {
      if (i === 1 || i === maxPage || (i >= displayPage - delta && i <= displayPage + delta)) {
        if (prev && i - prev > 1) range.push('…');
        range.push(i);
        prev = i;
      }
    }
    return range;
  }

  const numbers = pageNumbers();

  const startItem = totalElements && pageSize
    ? (displayPage - 1) * pageSize + 1
    : undefined;
  const endItem = totalElements && pageSize
    ? Math.min(displayPage * pageSize, totalElements)
    : undefined;

  return (
    <nav
      role="navigation"
      aria-label="Pagination"
      className={clsx('flex flex-col sm:flex-row items-center justify-between gap-4', className)}
    >
      {/* Info résultats */}
      {totalElements !== undefined && startItem !== undefined && endItem !== undefined && (
        <p className="text-sm text-neutral-500 order-2 sm:order-1">
          Affichage{' '}
          <span className="font-semibold text-neutral-700">{startItem}–{endItem}</span>
          {' '}sur{' '}
          <span className="font-semibold text-neutral-700">{totalElements}</span>
          {' '}résultats
        </p>
      )}

      {/* Contrôles pagination */}
      <div className="flex items-center gap-1 order-1 sm:order-2">
        {/* Première page */}
        <button
          onClick={() => goTo(1)}
          disabled={isFirst}
          aria-label="Première page"
          className={clsx(
            'h-9 w-9 rounded-lg flex items-center justify-center border text-sm transition-all duration-150',
            isFirst
              ? 'border-neutral-200 text-neutral-300 cursor-not-allowed'
              : 'border-neutral-200 text-neutral-600 hover:bg-neutral-50 hover:border-neutral-300',
          )}
        >
          <ChevronsLeft size={14} />
        </button>

        {/* Page précédente */}
        <button
          onClick={() => goTo(displayPage - 1)}
          disabled={isFirst}
          aria-label="Page précédente"
          className={clsx(
            'h-9 w-9 rounded-lg flex items-center justify-center border text-sm transition-all duration-150',
            isFirst
              ? 'border-neutral-200 text-neutral-300 cursor-not-allowed'
              : 'border-neutral-200 text-neutral-600 hover:bg-neutral-50 hover:border-neutral-300',
          )}
        >
          <ChevronLeft size={14} />
        </button>

        {/* Numéros */}
        {numbers.map((num, idx) =>
          num === '…' ? (
            <span
              key={`ellipsis-${idx}`}
              className="h-9 w-9 flex items-center justify-center text-neutral-400 text-sm select-none"
            >
              …
            </span>
          ) : (
            <button
              key={num}
              onClick={() => goTo(num)}
              aria-label={`Page ${num}`}
              aria-current={num === displayPage ? 'page' : undefined}
              className={clsx(
                'h-9 min-w-[2.25rem] px-2 rounded-lg flex items-center justify-center text-sm font-medium border transition-all duration-150',
                num === displayPage
                  ? 'bg-primary-600 text-white border-primary-600 shadow-[0_1px_2px_rgba(79,70,229,0.3)]'
                  : 'border-neutral-200 text-neutral-600 hover:bg-neutral-50 hover:border-neutral-300',
              )}
            >
              {num}
            </button>
          ),
        )}

        {/* Page suivante */}
        <button
          onClick={() => goTo(displayPage + 1)}
          disabled={isLast}
          aria-label="Page suivante"
          className={clsx(
            'h-9 w-9 rounded-lg flex items-center justify-center border text-sm transition-all duration-150',
            isLast
              ? 'border-neutral-200 text-neutral-300 cursor-not-allowed'
              : 'border-neutral-200 text-neutral-600 hover:bg-neutral-50 hover:border-neutral-300',
          )}
        >
          <ChevronRight size={14} />
        </button>

        {/* Dernière page */}
        <button
          onClick={() => goTo(maxPage)}
          disabled={isLast}
          aria-label="Dernière page"
          className={clsx(
            'h-9 w-9 rounded-lg flex items-center justify-center border text-sm transition-all duration-150',
            isLast
              ? 'border-neutral-200 text-neutral-300 cursor-not-allowed'
              : 'border-neutral-200 text-neutral-600 hover:bg-neutral-50 hover:border-neutral-300',
          )}
        >
          <ChevronsRight size={14} />
        </button>
      </div>
    </nav>
  );
}
