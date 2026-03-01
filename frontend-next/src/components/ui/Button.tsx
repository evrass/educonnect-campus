// ==================== src/components/ui/Button.tsx ====================
import { ButtonHTMLAttributes, ReactNode } from 'react';
import { clsx } from 'clsx';

interface ButtonProps extends ButtonHTMLAttributes<HTMLButtonElement> {
  variant?: 'primary' | 'secondary' | 'danger' | 'ghost' | 'outline';
  size?: 'xs' | 'sm' | 'md' | 'lg' | 'xl';
  isLoading?: boolean;
  leftIcon?: ReactNode;
  rightIcon?: ReactNode;
  children: ReactNode;
}

export function Button({
  variant = 'primary',
  size = 'md',
  isLoading = false,
  disabled,
  children,
  className,
  leftIcon,
  rightIcon,
  ...props
}: ButtonProps) {
  const base = [
    'inline-flex items-center justify-center gap-2 font-semibold rounded-[10px]',
    'transition-all duration-150 active:scale-[0.98]',
    'focus:outline-none focus:ring-2 focus:ring-offset-2',
    'disabled:opacity-50 disabled:cursor-not-allowed disabled:active:scale-100',
    'select-none',
  ].join(' ');

  const variants = {
    primary: [
      'bg-gradient-to-r from-primary-600 to-accent-600 text-white',
      'shadow-[0_1px_2px_rgba(0,0,0,0.12),inset_0_1px_0_rgba(255,255,255,0.12)]',
      'hover:from-primary-700 hover:to-accent-700',
      'focus:ring-primary-500',
    ].join(' '),
    secondary: [
      'bg-white text-neutral-700 border border-neutral-200',
      'shadow-[0_1px_2px_rgba(0,0,0,0.05)]',
      'hover:bg-neutral-50 hover:border-neutral-300',
      'focus:ring-neutral-400',
    ].join(' '),
    outline: [
      'bg-transparent text-primary-600 border-2 border-primary-500',
      'hover:bg-primary-50',
      'focus:ring-primary-500',
    ].join(' '),
    danger: [
      'bg-gradient-to-r from-red-600 to-red-500 text-white',
      'shadow-[0_1px_2px_rgba(0,0,0,0.12)]',
      'hover:from-red-700 hover:to-red-600',
      'focus:ring-red-500',
    ].join(' '),
    ghost: [
      'bg-transparent text-neutral-600',
      'hover:bg-neutral-100 hover:text-neutral-900',
      'focus:ring-neutral-400',
    ].join(' '),
  };

  const sizes = {
    xs: 'px-2.5 py-1.5 text-xs',
    sm: 'px-3.5 py-2 text-sm',
    md: 'px-5 py-2.5 text-sm',
    lg: 'px-6 py-3 text-base',
    xl: 'px-8 py-4 text-lg',
  };

  return (
    <button
      className={clsx(base, variants[variant], sizes[size], className)}
      disabled={disabled || isLoading}
      {...props}
    >
      {isLoading ? (
        <>
          <svg
            className="animate-spin h-4 w-4 shrink-0"
            viewBox="0 0 24 24"
            fill="none"
          >
            <circle
              className="opacity-25"
              cx="12" cy="12" r="10"
              stroke="currentColor" strokeWidth="4"
            />
            <path
              className="opacity-75"
              fill="currentColor"
              d="M4 12a8 8 0 018-8V0C5.373 0 0 5.373 0 12h4zm2 5.291A7.962 7.962 0 014 12H0c0 3.042 1.135 5.824 3 7.938l3-2.647z"
            />
          </svg>
          <span>Chargement…</span>
        </>
      ) : (
        <>
          {leftIcon && <span className="shrink-0">{leftIcon}</span>}
          {children}
          {rightIcon && <span className="shrink-0">{rightIcon}</span>}
        </>
      )}
    </button>
  );
}
