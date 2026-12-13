import { useEffect } from 'react'
import { messages } from '../i18n/messages'
import { AlertIcon, CheckIcon, CloseIcon } from './icons'

export interface ToastMessage {
  id: number
  kind: 'success' | 'error'
  text: string
}

interface ToastProps {
  toast: ToastMessage | null
  onDismiss: () => void
}

const TOAST_DURATION_MS: Record<ToastMessage['kind'], number> = { success: 3000, error: 6000 }

export function Toast({ toast, onDismiss }: Readonly<ToastProps>) {
  useEffect(() => {
    if (!toast) return
    const timer = setTimeout(onDismiss, TOAST_DURATION_MS[toast.kind])
    return () => clearTimeout(timer)
  }, [toast, onDismiss])

  return (
    <output className="pointer-events-none fixed inset-x-0 bottom-6 z-50 flex justify-center px-4">
      {toast && (
        <span key={toast.id}
          className="pointer-events-auto flex max-w-md animate-toast-in items-center gap-2.5 rounded-lg bg-zinc-900 py-2 pr-2 pl-3.5 text-sm text-white shadow-lg ring-1 ring-black/5">
          {toast.kind === 'success'
            ? <CheckIcon className="size-4 text-emerald-400" />
            : <AlertIcon className="size-4 text-red-400" />}
          <span>{toast.text}</span>
          <button type="button" onClick={onDismiss} aria-label={messages.common.close}
            className="ml-1 grid size-6 cursor-pointer place-items-center rounded text-zinc-400 transition-colors hover:bg-white/10 hover:text-white focus-visible:outline-2 focus-visible:outline-white">
            <CloseIcon className="size-3.5" />
          </button>
        </span>
      )}
    </output>
  )
}
