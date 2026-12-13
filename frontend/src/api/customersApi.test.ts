import { beforeEach, describe, expect, it, vi } from 'vitest'
import { customersApi } from './customersApi'

const fetchMock = vi.fn(async () => new Response(JSON.stringify({ success: true, data: null, error: null })))

function lastCall() {
  const [url, init] = fetchMock.mock.lastCall as unknown as [string, RequestInit | undefined]
  return { url, method: init?.method ?? 'GET', body: init?.body ? JSON.parse(init.body as string) : undefined }
}

describe('customersApi', () => {
  beforeEach(() => {
    fetchMock.mockClear()
    vi.stubGlobal('fetch', fetchMock)
  })

  it('lists customers with search and paging parameters', async () => {
    await customersApi.list('ana m', 2, 10)

    expect(lastCall()).toMatchObject({ url: '/api/customers?page=2&size=10&search=ana+m', method: 'GET' })
  })

  it('omits an empty search and forwards the abort signal', async () => {
    const controller = new AbortController()

    await customersApi.list('', 0, 10, controller.signal)

    expect(lastCall().url).toBe('/api/customers?page=0&size=10')
    const [, init] = fetchMock.mock.lastCall as unknown as [string, RequestInit]
    expect(init.signal).toBe(controller.signal)
  })

  it('creates a customer with its addresses', async () => {
    const input = { name: 'Ana', email: 'ana@example.com', phone: '', addresses: [] }

    await customersApi.create(input)

    expect(lastCall()).toEqual({ url: '/api/customers', method: 'POST', body: input })
  })

  it('updates and deletes a customer by id', async () => {
    await customersApi.update(7, { name: 'Ana', email: 'ana@example.com', phone: '' })
    expect(lastCall()).toMatchObject({ url: '/api/customers/7', method: 'PUT' })

    await customersApi.remove(7)
    expect(lastCall()).toMatchObject({ url: '/api/customers/7', method: 'DELETE' })
  })

  it('manages the addresses of a customer', async () => {
    const address = { label: null, street: 'Calle 1', city: 'Santiago', state: null, postalCode: null, country: 'DR' }

    await customersApi.addAddress(7, address)
    expect(lastCall()).toEqual({ url: '/api/customers/7/addresses', method: 'POST', body: address })

    await customersApi.updateAddress(7, 3, address)
    expect(lastCall()).toMatchObject({ url: '/api/customers/7/addresses/3', method: 'PUT' })

    await customersApi.removeAddress(7, 3)
    expect(lastCall()).toMatchObject({ url: '/api/customers/7/addresses/3', method: 'DELETE' })
  })
})
