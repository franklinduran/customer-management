import { useEffect, useRef, useState, type SubmitEvent } from 'react'
import type { Result, ResultError } from '../api/types'
import { violationsByField } from '../i18n/messages'

export function useFormSubmit<T>(send: () => Promise<Result<T>>, onSuccess: (data: T) => void) {
  const formRef = useRef<HTMLFormElement>(null)
  const [error, setError] = useState<ResultError | null>(null)
  const [submitting, setSubmitting] = useState(false)

  useEffect(() => {
    if (error) formRef.current?.querySelector<HTMLElement>('[aria-invalid="true"]')?.focus()
  }, [error])

  function onSubmit(event: SubmitEvent<HTMLFormElement>) {
    event.preventDefault()
    if (!submitting) void submit()
  }

  async function submit() {
    setSubmitting(true)
    const result = await send()
    setSubmitting(false)
    if (result.success) onSuccess(result.data)
    else setError(result.error)
  }

  return { formRef, error, submitting, onSubmit, fieldErrors: violationsByField(error) }
}

export type FormSubmit = ReturnType<typeof useFormSubmit>
