import { useEffect, useRef } from 'react'
import { messages } from '../i18n/messages'
import { CloseIcon, SearchIcon, Spinner } from './icons'

interface SearchFieldProps {
  value: string
  onChange: (value: string) => void
  busy?: boolean
}

const t = messages.list

function isTyping(target: EventTarget | null): boolean {
  return target instanceof HTMLElement && (target.isContentEditable || /^(INPUT|TEXTAREA|SELECT)$/.test(target.tagName))
}

export function SearchField({ value, onChange, busy = false }: Readonly<SearchFieldProps>) {
  const inputRef = useRef<HTMLInputElement>(null)

  useEffect(() => {
    function focusOnSlash(event: KeyboardEvent) {
      if (event.key !== '/' || event.ctrlKey || event.metaKey || event.altKey || isTyping(event.target)) return
      event.preventDefault()
      inputRef.current?.focus()
    }
    document.addEventListener('keydown', focusOnSlash)
    return () => document.removeEventListener('keydown', focusOnSlash)
  }, [])

  function clear() {
    onChange('')
    inputRef.current?.focus()
  }

  return (
    <div className="relative">
      <label htmlFor="customer-search" className="sr-only">{t.searchLabel}</label>
      <span className="pointer-events-none absolute top-1/2 left-3 -translate-y-1/2 text-zinc-400">
        {busy ? <Spinner /> : <SearchIcon />}
      </span>
      <input
        ref={inputRef}
        id="customer-search"
        type="search"
        autoComplete="off"
        spellCheck={false}
        placeholder={t.searchPlaceholder}
        value={value}
        onChange={(event) => onChange(event.target.value)}
        onKeyDown={(event) => {
          if (event.key === 'Escape' && value) {
            event.preventDefault()
            onChange('')
          }
        }}
        className="h-10 w-full rounded-lg bg-white pr-11 pl-9 text-sm shadow-sm ring-1 ring-zinc-300 transition-shadow ring-inset placeholder:text-zinc-400 hover:ring-zinc-400 focus:ring-2 focus:ring-indigo-500 focus:outline-none"
      />
      <span className="absolute top-1/2 right-2.5 -translate-y-1/2">
        {value ? (
          <button type="button" onClick={clear} aria-label={t.clearSearch} title={t.clearSearch}
            className="grid size-6 cursor-pointer place-items-center rounded-full text-zinc-400 transition-colors hover:bg-zinc-100 hover:text-zinc-700 focus-visible:outline-2 focus-visible:outline-indigo-600">
            <CloseIcon className="size-3.5" />
          </button>
        ) : (
          <kbd aria-hidden="true"
            className="hidden rounded border border-zinc-200 px-1.5 font-sans text-[11px] leading-5 text-zinc-400 sm:block">
            /
          </kbd>
        )}
      </span>
    </div>
  )
}
