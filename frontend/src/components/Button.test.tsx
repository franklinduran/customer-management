import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { describe, expect, it, vi } from 'vitest'
import { Button } from './Button'

describe('Button', () => {
  it('is a non-submitting button by default', () => {
    render(<form><Button>Guardar</Button></form>)

    expect(screen.getByRole('button', { name: 'Guardar' })).toHaveAttribute('type', 'button')
  })

  it('cannot be pressed while loading', async () => {
    const onClick = vi.fn()
    render(<Button loading onClick={onClick}>Guardando…</Button>)

    const button = screen.getByRole('button', { name: 'Guardando…' })
    await userEvent.click(button)

    expect(button).toBeDisabled()
    expect(button).toHaveAttribute('aria-busy', 'true')
    expect(onClick).not.toHaveBeenCalled()
  })
})
