import { API_URL } from './apiUrl'
import { request } from './httpClient'
import type { Address, AddressInput, Customer, CustomerInput, NewCustomerInput, Page } from './types'

const BASE_URL = `${API_URL}/api/customers`

const jsonBody = (method: 'POST' | 'PUT', body: unknown): RequestInit => ({ method, body: JSON.stringify(body) })

export const customersApi = {
  list: (search: string, page: number, size: number, signal?: AbortSignal) => {
    const params = new URLSearchParams({ page: String(page), size: String(size) })
    if (search) params.set('search', search)
    return request<Page<Customer>>(`${BASE_URL}?${params}`, { signal })
  },

  create: (customer: NewCustomerInput) => request<Customer>(BASE_URL, jsonBody('POST', customer)),

  update: (customerId: number, customer: CustomerInput) =>
    request<Customer>(`${BASE_URL}/${customerId}`, jsonBody('PUT', customer)),

  remove: (customerId: number) => request<null>(`${BASE_URL}/${customerId}`, { method: 'DELETE' }),

  addAddress: (customerId: number, address: AddressInput) =>
    request<Address>(`${BASE_URL}/${customerId}/addresses`, jsonBody('POST', address)),

  updateAddress: (customerId: number, addressId: number, address: AddressInput) =>
    request<Address>(`${BASE_URL}/${customerId}/addresses/${addressId}`, jsonBody('PUT', address)),

  removeAddress: (customerId: number, addressId: number) =>
    request<null>(`${BASE_URL}/${customerId}/addresses/${addressId}`, { method: 'DELETE' }),
}
