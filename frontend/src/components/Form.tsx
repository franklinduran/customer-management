import type { ReactNode } from 'react'
import type { FormSubmit } from '../hooks/useFormSubmit'
import { errorMessage, messages } from '../i18n/messages'
import { Button } from './Button'
import { AlertIcon } from './icons'

interface FormProps {
  form: FormSubmit
  submitLabel: string
  onCancel: () => void
  children: ReactNode
}

export function Form({ form, submitLabel, onCancel, children }: Readonly<FormProps>) {
  return (
    <form ref={form.formRef} onSubmit={form.onSubmit} noValidate>
      {form.error && (
        <div role="alert" className="mb-5 flex animate-fade-in items-start gap-2 rounded-md bg-red-50 px-3 py-2.5 text-sm text-red-700">
          <AlertIcon className="mt-px size-4" />
          <p>{errorMessage(form.error)}</p>
        </div>
      )}
      {children}
      <div className="mt-8 flex justify-end gap-2 border-t border-zinc-100 pt-5">
        <Button variant="secondary" onClick={onCancel} disabled={form.submitting}>{messages.common.cancel}</Button>
        <Button type="submit" loading={form.submitting}>
          {form.submitting ? messages.common.saving : submitLabel}
        </Button>
      </div>
    </form>
  )
}
