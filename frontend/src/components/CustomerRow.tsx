import type { ReactNode } from 'react'
import type { Address, Customer } from '../api/types'
import { formatDate } from '../i18n/format'
import { messages } from '../i18n/messages'
import { AddressForm } from './AddressForm'
import { Button } from './Button'
import { Collapsible } from './Collapsible'
import { CustomerForm } from './CustomerForm'
import { FormCard } from './FormCard'
import { Highlight } from './Highlight'
import { IconButton } from './IconButton'
import {
  CalendarIcon,
  ChevronDownIcon,
  MailIcon,
  MapPinIcon,
  PencilIcon,
  PhoneIcon,
  PlusIcon,
  TrashIcon,
} from './icons'
import { initials } from './initials'

export type RowMode =
  | { kind: 'view' }
  | { kind: 'editCustomer' }
  | { kind: 'addAddress' }
  | { kind: 'editAddress'; addressId: number }

const VIEW: RowMode = { kind: 'view' }

interface CustomerRowProps {
  customer: Customer
  expanded: boolean
  mode: RowMode
  search?: string
  onToggle: () => void
  onModeChange: (mode: RowMode) => void
  onSaved: (text: string) => void
  onDelete: () => void
  onRemoveAddress: (address: Address) => void
}

const t = messages.detail
const sectionTitle = 'text-xs font-semibold tracking-wide text-zinc-500 uppercase'

export function CustomerRow({
  customer,
  expanded,
  mode,
  search = '',
  onToggle,
  onModeChange,
  onSaved,
  onDelete,
  onRemoveAddress,
}: Readonly<CustomerRowProps>) {
  const backToView = () => onModeChange(VIEW)
  const saved = (text: string) => {
    onSaved(text)
    backToView()
  }
  const panelId = `customer-${customer.id}-panel`
  const addressCount = customer.addresses.length

  return (
    <li className={`relative transition-colors duration-300 ${expanded ? 'bg-indigo-50/40' : ''}`}>
      <span aria-hidden="true"
        className={`absolute inset-y-0 left-0 w-1 bg-indigo-600 transition-opacity duration-300 ${expanded ? 'opacity-100' : 'opacity-0'}`} />

      <button type="button" onClick={onToggle} aria-expanded={expanded} aria-controls={panelId}
        className="group flex w-full cursor-pointer items-center gap-4 px-5 py-4 text-left transition-colors hover:bg-zinc-50 focus-visible:outline-2 focus-visible:-outline-offset-2 focus-visible:outline-indigo-600">
        <span aria-hidden="true"
          className={`grid size-10 shrink-0 place-items-center rounded-full text-sm font-semibold transition-colors ${
            expanded ? 'bg-indigo-600 text-white shadow-sm' : 'bg-indigo-50 text-indigo-700 ring-1 ring-indigo-100'
          }`}>
          {initials(customer.name)}
        </span>
        <span className="min-w-0 flex-1">
          <span className="block truncate text-[15px] font-semibold text-zinc-900">
            <Highlight text={customer.name} query={search} />
          </span>
          <span className="block truncate text-sm text-zinc-500">
            <Highlight text={customer.email} query={search} />
          </span>
        </span>
        <span className="hidden w-36 truncate text-sm text-zinc-600 tabular-nums md:block">
          {customer.phone ?? <span className="text-zinc-400">—</span>}
        </span>
        <span className="flex w-32 shrink-0 items-center justify-end gap-3">
          <span className={`whitespace-nowrap hidden rounded-full px-2.5 py-0.5 text-xs font-medium tabular-nums sm:inline-block ${
            addressCount === 0 ? 'bg-zinc-100 text-zinc-500' : 'bg-zinc-900/5 text-zinc-700'
          }`}>
            {messages.list.addressCount(addressCount)}
          </span>
          <ChevronDownIcon
            className={`size-4 text-zinc-400 transition-transform duration-300 group-hover:text-zinc-700 ${expanded ? 'rotate-180 text-indigo-600' : ''}`} />
        </span>
      </button>

      <Collapsible open={expanded}>
        <div id={panelId} className="px-5 pb-6 sm:pl-[4.75rem]">
          <Collapsible open={mode.kind !== 'editCustomer'}>
            <section aria-label={t.contact} className="rounded-xl bg-white shadow-sm ring-1 ring-zinc-200">
              <div className="flex flex-wrap items-center justify-between gap-3 border-b border-zinc-100 px-4 py-3">
                <h3 className={sectionTitle}>{t.contact}</h3>
                <span className="flex gap-2">
                  <Button variant="secondary" size="sm" onClick={() => onModeChange({ kind: 'editCustomer' })}>
                    <PencilIcon className="size-3.5" /> {t.edit}
                  </Button>
                  <Button variant="dangerSoft" size="sm" onClick={onDelete}>
                    <TrashIcon className="size-3.5" /> {t.delete}
                  </Button>
                </span>
              </div>
              <dl className="grid gap-4 px-4 py-4 sm:grid-cols-3">
                <ContactItem icon={<MailIcon />} label={t.email}>
                  <a href={`mailto:${customer.email}`} className="text-indigo-700 hover:underline">{customer.email}</a>
                </ContactItem>
                <ContactItem icon={<PhoneIcon />} label={t.phone}>
                  {customer.phone ? (
                    <a href={`tel:${customer.phone.replaceAll(/[^\d+]/g, '')}`} className="text-indigo-700 hover:underline">
                      {customer.phone}
                    </a>
                  ) : (
                    <span className="text-zinc-400">{t.noPhone}</span>
                  )}
                </ContactItem>
                <ContactItem icon={<CalendarIcon />} label={t.sinceLabel}>
                  {formatDate(customer.createdAt)}
                </ContactItem>
              </dl>
            </section>
          </Collapsible>
          <Collapsible open={mode.kind === 'editCustomer'}>
            <FormCard title={messages.customerForm.editTitle}>
              <CustomerForm customer={customer} onCancel={backToView}
                onSaved={() => saved(messages.toast.customerUpdated)} />
            </FormCard>
          </Collapsible>

          <div className="mt-6 flex items-center justify-between gap-3">
            <h3 className={sectionTitle}>{t.addresses(addressCount)}</h3>
            {mode.kind !== 'addAddress' && (
              <Button variant="secondary" size="sm" onClick={() => onModeChange({ kind: 'addAddress' })}>
                <PlusIcon className="size-3.5" /> {t.addAddress}
              </Button>
            )}
          </div>
          {addressCount === 0 && mode.kind !== 'addAddress' && (
            <p className="mt-3 rounded-xl border-2 border-dashed border-zinc-200 bg-white/60 px-4 py-6 text-center text-sm text-zinc-500">
              {t.noAddresses}
            </p>
          )}
          <ul className="mt-3 grid gap-3 sm:grid-cols-2">
            {customer.addresses.map((address) =>
              mode.kind === 'editAddress' && mode.addressId === address.id ? (
                <li key={address.id} className="sm:col-span-2">
                  <FormCard title={messages.addressForm.editTitle}>
                    <AddressForm customerId={customer.id} address={address} onCancel={backToView}
                      onSaved={() => saved(messages.toast.addressUpdated)} />
                  </FormCard>
                </li>
              ) : (
                <AddressCard key={address.id} address={address}
                  onEdit={() => onModeChange({ kind: 'editAddress', addressId: address.id })}
                  onRemove={() => onRemoveAddress(address)} />
              ),
            )}
          </ul>

          <Collapsible open={mode.kind === 'addAddress'}>
            <div className="pt-3">
              <FormCard title={messages.addressForm.newTitle}>
                <AddressForm customerId={customer.id} onCancel={backToView}
                  onSaved={() => saved(messages.toast.addressAdded)} />
              </FormCard>
            </div>
          </Collapsible>
        </div>
      </Collapsible>
    </li>
  )
}

function ContactItem({ icon, label, children }: Readonly<{ icon: ReactNode; label: string; children: ReactNode }>) {
  return (
    <div className="flex min-w-0 items-start gap-3">
      <span className="grid size-8 shrink-0 place-items-center rounded-lg bg-zinc-100 text-zinc-500 [&>svg]:size-4">
        {icon}
      </span>
      <div className="min-w-0">
        <dt className="text-xs text-zinc-500">{label}</dt>
        <dd className="truncate text-sm font-medium text-zinc-900">{children}</dd>
      </div>
    </div>
  )
}

function AddressCard({ address, onEdit, onRemove }: Readonly<{ address: Address; onEdit: () => void; onRemove: () => void }>) {
  const label = address.label ?? t.defaultAddressLabel
  return (
    <li className="flex gap-3 rounded-xl bg-white p-4 shadow-sm ring-1 ring-zinc-200 transition-shadow hover:shadow-md">
      <span className="grid size-8 shrink-0 place-items-center rounded-lg bg-indigo-50 text-indigo-600">
        <MapPinIcon />
      </span>
      <div className="min-w-0 flex-1">
        <div className="flex items-start justify-between gap-2">
          <p className="truncate pt-1 text-sm font-semibold text-zinc-900">{label}</p>
          <span className="-mt-0.5 -mr-1.5 flex">
            <IconButton label={t.editAddress(label)} onClick={onEdit}><PencilIcon /></IconButton>
            <IconButton label={t.deleteAddress(label)} tone="danger" onClick={onRemove}><TrashIcon /></IconButton>
          </span>
        </div>
        <address className="mt-1 text-sm leading-relaxed text-zinc-600 not-italic">
          {address.street}
          <br />
          {[address.city, address.state, address.postalCode].filter(Boolean).join(', ')}
          <br />
          <span className="text-zinc-400">{address.country}</span>
        </address>
      </div>
    </li>
  )
}
