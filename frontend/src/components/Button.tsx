import type { ButtonHTMLAttributes } from 'react'
import { Spinner } from './icons'

type Variant = 'primary' | 'secondary' | 'danger' | 'dangerSoft' | 'link'

interface ButtonProps extends ButtonHTMLAttributes<HTMLButtonElement> {
  variant?: Variant
  size?: 'sm' | 'md'
  loading?: boolean
}

const base =
  'inline-flex items-center justify-center gap-1.5 rounded-lg text-sm font-medium whitespace-nowrap ' +
  'transition-[color,background-color,box-shadow,transform] cursor-pointer select-none ' +
  'focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-indigo-600 ' +
  'disabled:cursor-not-allowed disabled:opacity-50'

const sizes = {
  sm: 'h-8 px-2.5 text-[13px]',
  md: 'h-9 px-3.5',
}

const solid = 'shadow-sm active:scale-[0.98] disabled:active:scale-100'

const variants: Record<Variant, string> = {
  primary: `${solid} bg-indigo-600 text-white hover:bg-indigo-500`,
  secondary: `${solid} bg-white text-zinc-700 ring-1 ring-zinc-300 ring-inset hover:bg-zinc-50 hover:text-zinc-900`,
  danger: `${solid} bg-red-600 text-white hover:bg-red-500 focus-visible:outline-red-600`,
  dangerSoft: `${solid} bg-white text-red-600 ring-1 ring-red-200 ring-inset hover:bg-red-50 focus-visible:outline-red-600`,
  link: 'text-indigo-600 hover:text-indigo-800',
}

export function Button({
  variant = 'primary',
  size = 'md',
  type = 'button',
  loading = false,
  disabled,
  className = '',
  children,
  ...props
}: Readonly<ButtonProps>) {
  return (
    <button type={type} disabled={disabled || loading} aria-busy={loading || undefined}
      className={`${base} ${variant === 'link' ? '' : sizes[size]} ${variants[variant]} ${className}`} {...props}>
      {loading && <Spinner className="size-3.5" />}
      {children}
    </button>
  )
}
