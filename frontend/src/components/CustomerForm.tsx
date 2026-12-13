import { useState } from 'react'
import { customersApi } from '../api/customersApi'
import type { AddressInput, Customer } from '../api/types'
import { useFormSubmit } from '../hooks/useFormSubmit'
import { messages } from '../i18n/messages'
import { AddressFields } from './AddressFields'
import { Button } from './Button'
import { emptyAddress } from './emptyAddress'
import { Form } from './Form'
import { IconButton } from './IconButton'
import { CloseIcon, PlusIcon } from './icons'
import { TextField } from './TextField'

interface CustomerFormProps {
  customer?: Customer
  onSaved: (customer: Customer) => void
  onCancel: () => void
}

interface DraftAddress {
  key: number
  value: AddressInput
}

const t = messages.customerForm
const legendClass = 'mb-4 text-xs font-medium tracking-wide text-zinc-400 uppercase'

export function CustomerForm({ customer, onSaved, onCancel }: Readonly<CustomerFormProps>) {
  const [name, setName] = useState(customer?.name ?? '')
  const [email, setEmail] = useState(customer?.email ?? '')
  const [phone, setPhone] = useState(customer?.phone ?? '')
  const [addresses, setAddresses] = useState<DraftAddress[]>(customer ? [] : [{ key: 0, value: emptyAddress() }])
  const [nextKey, setNextKey] = useState(1)

  const form = useFormSubmit(
    () => (customer
      ? customersApi.update(customer.id, { name, email, phone })
      : customersApi.create({ name, email, phone, addresses: addresses.map((address) => address.value) })),
    onSaved,
  )
  const errors = form.fieldErrors

  function addAddress() {
    setAddresses((current) => [...current, { key: nextKey, value: emptyAddress() }])
    setNextKey((key) => key + 1)
  }

  function updateAddress(key: number, value: AddressInput) {
    setAddresses((current) => current.map((address) => (address.key === key ? { key, value } : address)))
  }

  function removeAddress(key: number) {
    setAddresses((current) => current.filter((address) => address.key !== key))
  }

  return (
    <Form form={form} onCancel={onCancel} submitLabel={customer ? messages.common.save : t.create}>
      <fieldset>
        <legend className={legendClass}>{t.detailsLegend}</legend>
        <div className="grid gap-4 sm:grid-cols-2">
          <TextField label={t.name} required wide maxLength={120} autoFocus autoComplete="name"
            value={name} onChange={(e) => setName(e.target.value)} error={errors.name} />
          <TextField label={t.email} type="email" required maxLength={150} autoComplete="email"
            value={email} onChange={(e) => setEmail(e.target.value)} error={errors.email} />
          <TextField label={t.phone} type="tel" maxLength={30} placeholder={t.phonePlaceholder} autoComplete="tel"
            value={phone} onChange={(e) => setPhone(e.target.value)} error={errors.phone} />
        </div>
      </fieldset>

      {!customer && (
        <fieldset className="mt-8">
          <legend className={legendClass}>{t.addressesLegend(addresses.length)}</legend>
          {addresses.length === 0 && <p className="text-sm text-zinc-400">{t.noAddresses}</p>}
          <ol className="flex flex-col gap-3">
            {addresses.map((address, index) => (
              <li key={address.key} className="animate-fade-in rounded-lg bg-zinc-50/80 p-4 ring-1 ring-zinc-200/60">
                <div className="mb-3 flex items-center justify-between">
                  <span className="text-[13px] font-medium text-zinc-500">{t.addressHeading(index + 1)}</span>
                  <IconButton label={t.removeAddress(index + 1)} className="-m-1.5 hover:text-red-600"
                    onClick={() => removeAddress(address.key)}>
                    <CloseIcon className="size-3.5" />
                  </IconButton>
                </div>
                <AddressFields value={address.value} onChange={(value) => updateAddress(address.key, value)}
                  errors={errors} errorPrefix={`addresses[${index}].`} />
              </li>
            ))}
          </ol>
          <Button variant="link" className="mt-4" onClick={addAddress}>
            <PlusIcon /> {addresses.length === 0 ? t.addFirstAddress : t.addAnotherAddress}
          </Button>
        </fieldset>
      )}
    </Form>
  )
}
