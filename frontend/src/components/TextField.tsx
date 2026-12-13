import { useId, type InputHTMLAttributes } from 'react'

interface TextFieldProps extends Omit<InputHTMLAttributes<HTMLInputElement>, 'id'> {
  label: string
  error?: string
  wide?: boolean
}

export function TextField({ label, error, wide = false, required, className = '', ...inputProps }: Readonly<TextFieldProps>) {
  const inputId = useId()
  const errorId = useId()
  const ring = error
    ? 'ring-red-300 focus:ring-2 focus:ring-red-500/40'
    : 'ring-zinc-300 hover:ring-zinc-400 focus:ring-2 focus:ring-indigo-500'

  return (
    <div className={`flex flex-col gap-1.5 ${wide ? 'sm:col-span-2' : ''}`}>
      <label htmlFor={inputId} className="text-[13px] font-medium text-zinc-700">
        {label}
        {required && <span className="font-normal text-zinc-400" aria-hidden="true"> *</span>}
      </label>
      <input
        id={inputId}
        required={required}
        aria-invalid={Boolean(error)}
        aria-describedby={error ? errorId : undefined}
        className={`h-9 rounded-md bg-white px-3 text-sm shadow-xs ring-1 transition-shadow ring-inset placeholder:text-zinc-400 focus:outline-none ${ring} ${className}`}
        {...inputProps}
      />
      {error && <p id={errorId} className="animate-fade-in text-xs text-red-600">{error}</p>}
    </div>
  )
}
