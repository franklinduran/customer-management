import { act, renderHook } from '@testing-library/react'
import { describe, expect, it, vi } from 'vitest'
import { deferred, fail, ok } from '../test/fixtures'
import type { Result } from '../api/types'
import { useConfirmation } from './useConfirmation'

describe('useConfirmation', () => {
  it('runs the action only after confirmation and reports success', async () => {
    const run = vi.fn(async () => ok(null))
    const onSuccess = vi.fn()
    const { result } = renderHook(() => useConfirmation(vi.fn()))

    act(() => result.current.ask({ question: '¿Eliminar?', run, onSuccess }))
    expect(result.current.question).toBe('¿Eliminar?')
    expect(run).not.toHaveBeenCalled()

    await act(() => result.current.confirm())

    expect(run).toHaveBeenCalledOnce()
    expect(onSuccess).toHaveBeenCalledOnce()
    expect(result.current.question).toBeNull()
  })

  it('reports failures to the error handler', async () => {
    const onError = vi.fn()
    const onSuccess = vi.fn()
    const { result } = renderHook(() => useConfirmation(onError))

    act(() => result.current.ask({ question: 'q', run: async () => fail({ code: 'CUSTOMER_NOT_FOUND' }), onSuccess }))
    await act(() => result.current.confirm())

    expect(onError).toHaveBeenCalledWith(expect.objectContaining({ code: 'CUSTOMER_NOT_FOUND' }))
    expect(onSuccess).not.toHaveBeenCalled()
  })

  it('keeps the question open and ignores cancel while the action runs', async () => {
    const response = deferred<Result<null>>()
    const { result } = renderHook(() => useConfirmation(vi.fn()))
    act(() => result.current.ask({ question: 'q', run: () => response.promise, onSuccess: vi.fn() }))

    let confirmed!: Promise<void>
    act(() => {
      confirmed = result.current.confirm()
    })
    expect(result.current.busy).toBe(true)

    act(() => result.current.cancel())
    expect(result.current.question).toBe('q')

    await act(async () => {
      response.resolve(ok(null))
      await confirmed
    })
    expect(result.current.busy).toBe(false)
    expect(result.current.question).toBeNull()
  })

  it('cancel discards the pending action', () => {
    const run = vi.fn(async () => ok(null))
    const { result } = renderHook(() => useConfirmation(vi.fn()))

    act(() => result.current.ask({ question: 'q', run, onSuccess: vi.fn() }))
    act(() => result.current.cancel())

    expect(result.current.question).toBeNull()
    expect(run).not.toHaveBeenCalled()
  })
})
