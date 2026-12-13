import { act, renderHook, waitFor } from '@testing-library/react'
import { describe, expect, it, vi } from 'vitest'
import { customersApi } from '../api/customersApi'
import type { Customer, Page, Result } from '../api/types'
import { aCustomer, aPage, deferred, ok } from '../test/fixtures'
import { useCustomerPage } from './useCustomerPage'

vi.mock('../api/customersApi', () => ({ customersApi: { list: vi.fn() } }))
const list = vi.mocked(customersApi.list)

describe('useCustomerPage', () => {
  it('loads the requested page', async () => {
    const page = ok(aPage([aCustomer()]))
    list.mockResolvedValue(page)

    const { result } = renderHook(() => useCustomerPage('ana', 0, 10, 0))

    expect(result.current).toEqual({ result: null, loading: true })
    await waitFor(() => expect(result.current.loading).toBe(false))
    expect(result.current.result).toEqual(page)
    expect(list).toHaveBeenCalledWith('ana', 0, 10, expect.any(AbortSignal))
  })

  it('keeps the previous page visible while the next one loads', async () => {
    const first = ok(aPage([aCustomer()]))
    const second = deferred<Result<Page<Customer>>>()
    list.mockResolvedValueOnce(first).mockReturnValueOnce(second.promise)

    const { result, rerender } = renderHook(({ page }) => useCustomerPage('', page, 10, 0), {
      initialProps: { page: 0 },
    })
    await waitFor(() => expect(result.current.loading).toBe(false))

    rerender({ page: 1 })
    expect(result.current).toEqual({ result: first, loading: true })

    await act(async () => second.resolve(ok(aPage([], { page: 1 }))))
    expect(result.current.loading).toBe(false)
  })

  it('aborts and ignores a request superseded by a newer one', async () => {
    const stale = deferred<Result<Page<Customer>>>()
    const fresh = ok(aPage([aCustomer({ name: 'Luis' })]))
    list.mockReturnValueOnce(stale.promise).mockResolvedValueOnce(fresh)

    const { result, rerender } = renderHook(({ search }) => useCustomerPage(search, 0, 10, 0), {
      initialProps: { search: 'a' },
    })
    rerender({ search: 'lu' })
    await waitFor(() => expect(result.current.result).toEqual(fresh))

    const staleSignal = list.mock.calls[0][3]
    expect(staleSignal?.aborted).toBe(true)
    await act(async () => stale.resolve(ok(aPage([aCustomer({ name: 'Stale' })]))))
    expect(result.current.result).toEqual(fresh)
  })

  it('reloads the same page when the reload token changes', async () => {
    list.mockResolvedValue(ok(aPage([])))
    const { rerender } = renderHook(({ token }) => useCustomerPage('', 0, 10, token), { initialProps: { token: 0 } })
    await waitFor(() => expect(list).toHaveBeenCalledTimes(1))

    rerender({ token: 1 })

    await waitFor(() => expect(list).toHaveBeenCalledTimes(2))
  })
})
