import type { Address, Customer, Page, Result, ResultError } from '../api/types'

export function anAddress(overrides: Partial<Address> = {}): Address {
  return {
    id: 10,
    label: 'Casa',
    street: 'Calle El Conde 101',
    city: 'Santo Domingo',
    state: 'Distrito Nacional',
    postalCode: '10210',
    country: 'República Dominicana',
    ...overrides,
  }
}

export function aCustomer(overrides: Partial<Customer> = {}): Customer {
  return {
    id: 1,
    name: 'Ana Martínez',
    email: 'ana@example.com',
    phone: '809-555-0101',
    createdAt: '2026-01-15T10:00:00Z',
    updatedAt: '2026-01-15T10:00:00Z',
    addresses: [anAddress()],
    ...overrides,
  }
}

export function aPage(items: Customer[], overrides: Partial<Page<Customer>> = {}): Page<Customer> {
  return { items, page: 0, size: 10, totalItems: items.length, totalPages: items.length ? 1 : 0, ...overrides }
}

export const ok = <T>(data: T): Result<T> => ({ success: true, data, error: null })

export const fail = <T = never>(error: Partial<ResultError> & { code: string }): Result<T> => ({
  success: false,
  data: null,
  error: { message: error.code, violations: [], ...error },
})

export function deferred<T>() {
  let resolve!: (value: T) => void
  const promise = new Promise<T>((res) => {
    resolve = res
  })
  return { promise, resolve }
}
