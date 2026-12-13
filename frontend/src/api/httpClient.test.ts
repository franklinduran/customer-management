import { afterEach, describe, expect, it, vi } from 'vitest'
import { INVALID_RESPONSE, NETWORK_ERROR, request } from './httpClient'

function mockFetch(implementation: () => Promise<Response>) {
  vi.stubGlobal('fetch', vi.fn(implementation))
}

describe('request', () => {
  afterEach(() => vi.unstubAllGlobals())

  it('returns the Result envelope sent by the server', async () => {
    const body = { success: true, data: { id: 1 }, error: null }
    mockFetch(async () => new Response(JSON.stringify(body), { status: 200 }))

    await expect(request('/api/customers/1')).resolves.toEqual(body)
  })

  it('keeps business failures as returned by the server', async () => {
    const body = { success: false, data: null, error: { code: 'CUSTOMER_NOT_FOUND', message: 'Not found', violations: [] } }
    mockFetch(async () => new Response(JSON.stringify(body), { status: 404 }))

    await expect(request('/api/customers/9')).resolves.toEqual(body)
  })

  it('turns network errors into a failed Result', async () => {
    mockFetch(async () => {
      throw new TypeError('Failed to fetch')
    })

    const result = await request('/api/customers')

    expect(result.success).toBe(false)
    expect(result.error?.code).toBe(NETWORK_ERROR)
  })

  it('turns responses without the envelope into a failed Result', async () => {
    mockFetch(async () => new Response('<html>Bad gateway</html>', { status: 502 }))

    const result = await request('/api/customers')

    expect(result.success).toBe(false)
    expect(result.error?.code).toBe(INVALID_RESPONSE)
    expect(result.error?.message).toContain('502')
  })
})
