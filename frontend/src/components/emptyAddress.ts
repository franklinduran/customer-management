import type { Address, AddressInput } from '../api/types'
import { messages } from '../i18n/messages'

export function emptyAddress(): AddressInput {
  return {
    label: '',
    street: '',
    city: '',
    state: '',
    postalCode: '',
    country: messages.addressForm.defaultCountry,
  }
}

export function toAddressInput({ label, street, city, state, postalCode, country }: Address): AddressInput {
  return { label, street, city, state, postalCode, country }
}
