import type { ChangeEvent } from 'react'
import type { AddressInput } from '../api/types'
import { messages } from '../i18n/messages'
import { TextField } from './TextField'

interface AddressFieldsProps {
  value: AddressInput
  onChange: (address: AddressInput) => void
  errors: Record<string, string>
  errorPrefix?: string
  autoFocus?: boolean
}

export function AddressFields({ value, onChange, errors, errorPrefix = '', autoFocus = false }: Readonly<AddressFieldsProps>) {
  const t = messages.addressForm
  const update = (field: keyof AddressInput) => (event: ChangeEvent<HTMLInputElement>) =>
    onChange({ ...value, [field]: event.target.value })
  const errorFor = (field: keyof AddressInput) => errors[errorPrefix + field]

  return (
    <div className="grid gap-4 sm:grid-cols-2">
      <TextField label={t.label} placeholder={t.labelPlaceholder} maxLength={50} autoFocus={autoFocus}
        value={value.label ?? ''} onChange={update('label')} error={errorFor('label')} />
      <TextField label={t.street} required wide maxLength={200} autoComplete="street-address"
        value={value.street} onChange={update('street')} error={errorFor('street')} />
      <TextField label={t.city} required maxLength={100} autoComplete="address-level2"
        value={value.city} onChange={update('city')} error={errorFor('city')} />
      <TextField label={t.state} maxLength={100} autoComplete="address-level1"
        value={value.state ?? ''} onChange={update('state')} error={errorFor('state')} />
      <TextField label={t.postalCode} maxLength={20} autoComplete="postal-code" inputMode="numeric"
        value={value.postalCode ?? ''} onChange={update('postalCode')} error={errorFor('postalCode')} />
      <TextField label={t.country} required maxLength={100} autoComplete="country-name"
        value={value.country} onChange={update('country')} error={errorFor('country')} />
    </div>
  )
}
