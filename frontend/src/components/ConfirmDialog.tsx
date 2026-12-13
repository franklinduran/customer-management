import { useEffect, useId, useRef } from 'react'
import { messages } from '../i18n/messages'
import { Button } from './Button'
import { IconButton } from './IconButton'
import { CloseIcon } from './icons'

interface ConfirmDialogProps {
  question: string | null
  busy?: boolean
  onConfirm: () => void
  onCancel: () => void
}

export function ConfirmDialog({ question, busy = false, onConfirm, onCancel }: Readonly<ConfirmDialogProps>) {
  const dialogRef = useRef<HTMLDialogElement>(null)
  const titleId = useId()
  const open = question !== null

  useEffect(() => {
    const dialog = dialogRef.current
    if (open && !dialog?.open) dialog?.showModal()
    if (!open && dialog?.open) dialog.close()
  }, [open])

  return (
    <dialog ref={dialogRef} aria-labelledby={titleId}
      onCancel={(event) => {
        event.preventDefault()
        onCancel()
      }}
      className="m-auto w-[min(26rem,calc(100vw-2rem))] rounded-xl bg-white p-0 shadow-2xl ring-1 ring-zinc-900/5 open:animate-fade-in backdrop:bg-zinc-900/25 backdrop:backdrop-blur-[2px]">
      <header className="flex items-center justify-between px-6 pt-5">
        <h2 id={titleId} className="text-base font-semibold">{messages.common.confirmTitle}</h2>
        <IconButton label={messages.common.close} onClick={onCancel}><CloseIcon /></IconButton>
      </header>
      {open && (
        <div className="px-6 pt-3 pb-6">
          <p className="text-sm leading-relaxed text-zinc-600">{question}</p>
          <div className="mt-6 flex justify-end gap-2">
            <Button variant="secondary" onClick={onCancel} disabled={busy} autoFocus>{messages.common.cancel}</Button>
            <Button variant="danger" onClick={onConfirm} loading={busy}>
              {busy ? messages.common.deleting : messages.common.confirmDelete}
            </Button>
          </div>
        </div>
      )}
    </dialog>
  )
}
