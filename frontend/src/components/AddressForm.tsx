import { useState } from 'react'
import { customersApi } from '../api/customersApi'
import type { Address, AddressInput } from '../api/types'
import { useFormSubmit } from '../hooks/useFormSubmit'
import { messages } from '../i18n/messages'
import { AddressFields } from './AddressFields'
import { emptyAddress, toAddressInput } from './emptyAddress'
import { Form } from './Form'

interface AddressFormProps {
  customerId: number
  address?: Address
  onSaved: () => void
  onCancel: () => void
}

export function AddressForm({ customerId, address, onSaved, onCancel }: Readonly<AddressFormProps>) {
  const [value, setValue] = useState<AddressInput>(() => (address ? toAddressInput(address) : emptyAddress()))
  const form = useFormSubmit(
    () => (address
      ? customersApi.updateAddress(customerId, address.id, value)
      : customersApi.addAddress(customerId, value)),
    onSaved,
  )

  return (
    <Form form={form} onCancel={onCancel} submitLabel={address ? messages.common.save : messages.addressForm.add}>
      <AddressFields value={value} onChange={setValue} errors={form.fieldErrors} autoFocus />
    </Form>
  )
}
