import { useState } from 'react'
import type { Result, ResultError } from '../api/types'

export interface ConfirmableAction {
  question: string
  run: () => Promise<Result<unknown>>
  onSuccess: () => void
}

export function useConfirmation(onError: (error: ResultError) => void) {
  const [pending, setPending] = useState<ConfirmableAction | null>(null)
  const [busy, setBusy] = useState(false)

  async function confirm() {
    if (!pending || busy) return
    setBusy(true)
    const result = await pending.run()
    setBusy(false)
    setPending(null)
    if (result.success) pending.onSuccess()
    else onError(result.error)
  }

  function cancel() {
    if (!busy) setPending(null)
  }

  return { question: pending?.question ?? null, busy, ask: setPending, confirm, cancel }
}
