export type Result<T> =
  | { success: true; data: T; error: null }
  | { success: false; data: null; error: ResultError }

export interface ResultError {
  code: string
  message: string
  violations: FieldViolation[]
}

export interface FieldViolation {
  field: string
  code: string
  message: string
}

export interface Address {
  id: number
  label: string | null
  street: string
  city: string
  state: string | null
  postalCode: string | null
  country: string
}

export interface Customer {
  id: number
  name: string
  email: string
  phone: string | null
  createdAt: string
  updatedAt: string
  addresses: Address[]
}

export interface Page<T> {
  items: T[]
  page: number
  size: number
  totalItems: number
  totalPages: number
}

export type AddressInput = Omit<Address, 'id'>

export interface CustomerInput {
  name: string
  email: string
  phone: string
}

export interface NewCustomerInput extends CustomerInput {
  addresses: AddressInput[]
}
