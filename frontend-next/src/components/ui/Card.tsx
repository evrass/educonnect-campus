// ==================== src/components/ui/Card.tsx ====================
import { ReactNode } from 'react';
import { clsx } from 'clsx';

interface CardProps {
  children: ReactNode;
  className?: string;
  padding?: 'none' | 'sm' | 'md' | 'lg';
  hover?: boolean;
  gradient?: boolean;
}

export function Card({
  children,
  className,
  padding = 'md',
  hover = false,
  gradient = false,
}: CardProps) {
  const paddings = {
    none: '',
    sm: 'p-4',
    md: 'p-6',
    lg: 'p-8',
  };

  return (
    <div
      className={clsx(
        'bg-white rounded-2xl border border-neutral-200/80',
        'shadow-[0_1px_3px_0_rgba(15,23,42,0.06),0_1px_2px_-1px_rgba(15,23,42,0.06)]',
        hover && [
          'transition-all duration-250 cursor-pointer',
          'hover:shadow-[0_10px_25px_-3px_rgba(15,23,42,0.1),0_4px_6px_-4px_rgba(15,23,42,0.08)]',
          'hover:-translate-y-0.5',
        ],
        gradient && 'overflow-hidden',
        paddings[padding],
        className,
      )}
    >
      {children}
    </div>
  );
}
