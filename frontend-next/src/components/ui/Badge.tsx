// ==================== src/components/ui/Badge.tsx ====================
import { ReactNode } from 'react';
import { clsx } from 'clsx';

interface BadgeProps {
  children: ReactNode;
  variant?: 'default' | 'success' | 'warning' | 'danger' | 'info' | 'purple';
  size?: 'sm' | 'md';
  dot?: boolean;
}

export function Badge({
  children,
  variant = 'default',
  size = 'md',
  dot = false,
}: BadgeProps) {
  const variants = {
    default: 'bg-neutral-100 text-neutral-700 ring-neutral-200',
    success: 'bg-success-50 text-success-700 ring-success-200',
    warning: 'bg-amber-50 text-amber-700 ring-amber-200',
    danger:  'bg-red-50 text-red-700 ring-red-200',
    info:    'bg-primary-50 text-primary-700 ring-primary-200',
    purple:  'bg-accent-50 text-accent-700 ring-accent-200',
  };

  const dotColors = {
    default: 'bg-neutral-400',
    success: 'bg-success-500',
    warning: 'bg-amber-500',
    danger:  'bg-red-500',
    info:    'bg-primary-500',
    purple:  'bg-accent-500',
  };

  const sizes = {
    sm: 'px-2 py-0.5 text-xs gap-1',
    md: 'px-2.5 py-1 text-xs gap-1.5',
  };

  return (
    <span
      className={clsx(
        'inline-flex items-center font-semibold rounded-full ring-1',
        variants[variant],
        sizes[size],
      )}
    >
      {dot && (
        <span className={clsx('w-1.5 h-1.5 rounded-full shrink-0', dotColors[variant])} />
      )}
      {children}
    </span>
  );
}
