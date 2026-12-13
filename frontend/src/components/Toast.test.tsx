import { act, render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { afterEach, describe, expect, it, vi } from 'vitest'
import { Toast } from './Toast'

describe('Toast', () => {
  afterEach(() => vi.useRealTimers())

  it('announces the message politely', () => {
    render(<Toast toast={{ id: 1, kind: 'success', text: 'Cliente creado' }} onDismiss={vi.fn()} />)

    expect(screen.getByRole('status')).toHaveTextContent('Cliente creado')
  })

  it('dismisses success messages sooner than errors', () => {
    vi.useFakeTimers()
    const onDismiss = vi.fn()
    const { rerender } = render(<Toast toast={{ id: 1, kind: 'success', text: 'ok' }} onDismiss={onDismiss} />)
    act(() => vi.advanceTimersByTime(3000))
    expect(onDismiss).toHaveBeenCalledOnce()

    onDismiss.mockClear()
    rerender(<Toast toast={{ id: 2, kind: 'error', text: 'falló' }} onDismiss={onDismiss} />)
    act(() => vi.advanceTimersByTime(3000))
    expect(onDismiss).not.toHaveBeenCalled()
    act(() => vi.advanceTimersByTime(3000))
    expect(onDismiss).toHaveBeenCalledOnce()
  })

  it('can be closed by hand', async () => {
    const onDismiss = vi.fn()
    render(<Toast toast={{ id: 1, kind: 'error', text: 'falló' }} onDismiss={onDismiss} />)

    await userEvent.click(screen.getByRole('button', { name: 'Cerrar' }))

    expect(onDismiss).toHaveBeenCalledOnce()
  })
})
