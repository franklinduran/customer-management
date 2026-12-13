import { useState, type ReactNode } from 'react'
import { customersApi } from '../api/customersApi'
import type { Address, Customer, Page, Result, ResultError } from '../api/types'
import { Button } from '../components/Button'
import { Collapsible } from '../components/Collapsible'
import { ConfirmDialog } from '../components/ConfirmDialog'
import { CustomerForm } from '../components/CustomerForm'
import { CustomerRow, type RowMode } from '../components/CustomerRow'
import { FormCard } from '../components/FormCard'
import { AlertIcon, PlusIcon, SearchIcon, UsersIcon } from '../components/icons'
import { SearchField } from '../components/SearchField'
import { Toast } from '../components/Toast'
import { useConfirmation } from '../hooks/useConfirmation'
import { useCustomerBrowser } from '../hooks/useCustomerBrowser'
import { useToast } from '../hooks/useToast'
import { errorMessage, messages } from '../i18n/messages'

const PAGE_SIZE = 10
const t = messages.customersPage

interface Expanded {
  customerId: number
  mode: RowMode
}

export function CustomersPage() {
  const { toast, notify, dismiss } = useToast()
  const notifyError = (error: ResultError) => notify('error', errorMessage(error))

  const browser = useCustomerBrowser(PAGE_SIZE)
  const confirmation = useConfirmation(notifyError)
  const [creating, setCreating] = useState(false)
  const [expanded, setExpanded] = useState<Expanded | null>(null)

  function succeed(text: string) {
    notify('success', text)
    browser.reload()
  }

  function toggle(customer: Customer) {
    setExpanded((current) =>
      current?.customerId === customer.id ? null : { customerId: customer.id, mode: { kind: 'view' } })
  }

  function handleCreated(customer: Customer) {
    succeed(messages.toast.customerCreated)
    setCreating(false)
    setExpanded({ customerId: customer.id, mode: { kind: 'view' } })
  }

  function askDeleteCustomer(customer: Customer) {
    confirmation.ask({
      question: messages.confirm.deleteCustomer(customer.name, customer.addresses.length),
      run: () => customersApi.remove(customer.id),
      onSuccess: () => {
        succeed(messages.toast.customerDeleted)
        setExpanded(null)
      },
    })
  }

  function askRemoveAddress(customer: Customer, address: Address) {
    confirmation.ask({
      question: messages.confirm.deleteAddress(address.label ?? address.street),
      run: () => customersApi.removeAddress(customer.id, address.id),
      onSuccess: () => succeed(messages.toast.addressRemoved),
    })
  }

  const { result, query } = browser
  const hasRows = result?.success === true && result.data.totalItems > 0

  return (
    <>
      <header className="flex flex-wrap items-end justify-between gap-4">
        <div>
          <div className="flex items-center gap-3">
            <h1 className="text-3xl font-semibold tracking-tight text-zinc-950">{t.title}</h1>
            {result?.success && (
              <span aria-live="polite"
                className="rounded-full bg-indigo-50 px-2.5 py-0.5 text-xs font-medium text-indigo-700 tabular-nums ring-1 ring-indigo-200/70 ring-inset">
                {query === '' ? t.customerCount(result.data.totalItems) : t.resultCount(result.data.totalItems)}
              </span>
            )}
          </div>
          <p className="mt-1.5 text-sm text-zinc-500">{t.description}</p>
        </div>
        <Button onClick={() => setCreating((open) => !open)} aria-expanded={creating} aria-controls="new-customer"
          variant={creating ? 'secondary' : 'primary'}>
          <PlusIcon className={`size-4 transition-transform duration-300 ${creating ? 'rotate-45' : ''}`} />
          {creating ? t.closeForm : t.newCustomer}
        </Button>
      </header>

      <Collapsible open={creating}>
        <div id="new-customer" className="pt-6">
          <FormCard title={messages.customerForm.newTitle}>
            <CustomerForm onSaved={handleCreated} onCancel={() => setCreating(false)} />
          </FormCard>
        </div>
      </Collapsible>

      <section aria-label={t.title}
        className="mt-6 overflow-hidden rounded-xl bg-white shadow-sm ring-1 ring-zinc-200">
        <div className="border-b border-zinc-200 bg-zinc-50/80 p-3 sm:p-4">
          <SearchField value={browser.search} onChange={browser.setSearch}
            busy={browser.searching && result !== null} />
        </div>

        {hasRows && (
          <div aria-hidden="true"
            className="hidden items-center gap-4 border-b border-zinc-200 px-5 py-2.5 text-xs font-medium tracking-wide text-zinc-500 uppercase sm:flex">
            <span className="flex-1 pl-14">{messages.list.columns.customer}</span>
            <span className="hidden w-36 md:block">{messages.list.columns.phone}</span>
            <span className="w-32 pr-8 text-right">{messages.list.columns.addresses}</span>
          </div>
        )}

        <ListBody result={result} query={query} onRetry={browser.reload} onClearSearch={() => browser.setSearch('')}
          createAction={creating ? null : <Button onClick={() => setCreating(true)}><PlusIcon />{messages.list.createFirst}</Button>}>
          {(page) => (
            <>
              <ul className={`divide-y divide-zinc-200/80 transition-opacity duration-200 ${browser.loading ? 'opacity-60' : ''}`}
                aria-busy={browser.loading}>
                {page.items.map((customer) => {
                  const isExpanded = expanded?.customerId === customer.id
                  return (
                    <CustomerRow
                      key={customer.id}
                      customer={customer}
                      expanded={isExpanded}
                      mode={isExpanded ? expanded.mode : { kind: 'view' }}
                      search={query}
                      onToggle={() => toggle(customer)}
                      onModeChange={(mode) => setExpanded({ customerId: customer.id, mode })}
                      onSaved={succeed}
                      onDelete={() => askDeleteCustomer(customer)}
                      onRemoveAddress={(address) => askRemoveAddress(customer, address)}
                    />
                  )
                })}
              </ul>
              <Pagination page={page.page} totalPages={page.totalPages} size={page.size}
                shown={page.items.length} total={page.totalItems} onPageChange={browser.setPage} />
            </>
          )}
        </ListBody>
      </section>

      <ConfirmDialog question={confirmation.question} busy={confirmation.busy}
        onConfirm={() => void confirmation.confirm()} onCancel={confirmation.cancel} />
      <Toast toast={toast} onDismiss={dismiss} />
    </>
  )
}

interface ListBodyProps {
  result: Result<Page<Customer>> | null
  query: string
  onRetry: () => void
  onClearSearch: () => void
  createAction: ReactNode
  children: (page: Page<Customer>) => ReactNode
}

function ListBody({ result, query, onRetry, onClearSearch, createAction, children }: Readonly<ListBodyProps>) {
  if (result === null) return <ListSkeleton />
  if (!result.success) {
    return (
      <EmptyState tone="danger" icon={<AlertIcon className="size-5" />} title={messages.list.loadErrorTitle}
        hint={errorMessage(result.error)}
        action={<Button variant="secondary" onClick={onRetry}>{messages.list.retry}</Button>} />
    )
  }
  if (result.data.totalItems > 0) return children(result.data)
  if (query !== '') {
    return (
      <EmptyState icon={<SearchIcon className="size-5" />} title={messages.list.noResultsTitle(query)}
        hint={messages.list.noResultsHint}
        action={<Button variant="secondary" onClick={onClearSearch}>{messages.list.clearSearch}</Button>} />
    )
  }
  return <EmptyState icon={<UsersIcon className="size-5" />} title={messages.list.emptyTitle}
    hint={messages.list.emptyHint} action={createAction} />
}

interface EmptyStateProps {
  icon: ReactNode
  title: string
  hint: string
  action?: ReactNode
  tone?: 'neutral' | 'danger'
}

function EmptyState({ icon, title, hint, action, tone = 'neutral' }: Readonly<EmptyStateProps>) {
  const iconTone = tone === 'danger' ? 'bg-red-50 text-red-600 ring-red-100' : 'bg-indigo-50 text-indigo-600 ring-indigo-100'
  return (
    <div className="flex animate-fade-in flex-col items-center px-6 py-16 text-center">
      <span className={`grid size-12 place-items-center rounded-xl ring-1 ${iconTone}`}>{icon}</span>
      <p className="mt-4 text-base font-semibold text-zinc-900">{title}</p>
      <p className="mt-1 max-w-sm text-sm text-zinc-500">{hint}</p>
      {action ? <div className="mt-6">{action}</div> : null}
    </div>
  )
}

interface PaginationProps {
  page: number
  totalPages: number
  size: number
  shown: number
  total: number
  onPageChange: (page: number) => void
}

function Pagination({ page, totalPages, size, shown, total, onPageChange }: Readonly<PaginationProps>) {
  if (totalPages <= 1) return null
  const from = page * size + 1
  return (
    <nav aria-label={messages.list.pagination}
      className="flex items-center justify-between border-t border-zinc-200 bg-zinc-50/80 px-5 py-3 text-sm text-zinc-600">
      <span className="tabular-nums">{messages.list.range(from, from + shown - 1, total)}</span>
      <span className="flex gap-2">
        <Button variant="secondary" size="sm" disabled={page === 0} onClick={() => onPageChange(page - 1)}>{messages.list.previous}</Button>
        <Button variant="secondary" size="sm" disabled={page + 1 >= totalPages} onClick={() => onPageChange(page + 1)}>{messages.list.next}</Button>
      </span>
    </nav>
  )
}

const SKELETON_ROWS = ['first', 'second', 'third', 'fourth']

function ListSkeleton() {
  return (
    <ul className="divide-y divide-zinc-200/80" aria-hidden="true">
      {SKELETON_ROWS.map((row) => (
        <li key={row} className="flex animate-pulse items-center gap-4 px-5 py-4">
          <span className="size-10 rounded-full bg-zinc-200/70" />
          <span className="flex flex-1 flex-col gap-2">
            <span className="h-3 w-40 rounded bg-zinc-200/70" />
            <span className="h-3 w-56 rounded bg-zinc-100" />
          </span>
          <span className="hidden h-5 w-24 rounded-full bg-zinc-100 sm:block" />
        </li>
      ))}
    </ul>
  )
}
