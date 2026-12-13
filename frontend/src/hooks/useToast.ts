import { useCallback, useState } from 'react'
import type { ToastMessage } from '../components/Toast'

export function useToast() {
  const [toast, setToast] = useState<ToastMessage | null>(null)

  const notify = useCallback((kind: ToastMessage['kind'], text: string) => {
    setToast({ id: Date.now(), kind, text })
  }, [])
  const dismiss = useCallback(() => setToast(null), [])

  return { toast, notify, dismiss }
}
