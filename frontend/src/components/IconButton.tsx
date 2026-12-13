import type { ButtonHTMLAttributes } from 'react'

interface IconButtonProps extends ButtonHTMLAttributes<HTMLButtonElement> {
  label: string
  tone?: 'neutral' | 'danger'
}

const tones = {
  neutral: 'hover:bg-zinc-100 hover:text-zinc-900',
  danger: 'hover:bg-red-50 hover:text-red-600',
}

export function IconButton({ label, tone = 'neutral', type = 'button', className = '', ...props }: Readonly<IconButtonProps>) {
  return (
    <button type={type} aria-label={label} title={label}
      className={`inline-grid cursor-pointer place-items-center rounded-md p-1.5 text-zinc-400 transition-colors focus-visible:outline-2 focus-visible:outline-indigo-600 ${tones[tone]} ${className}`}
      {...props} />
  )
}
