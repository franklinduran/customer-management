import { render, screen } from '@testing-library/react'
import { describe, expect, it, vi } from 'vitest'
import { TextField } from './TextField'

describe('TextField', () => {
  it('labels its input', () => {
    render(<TextField label="Email" required value="" onChange={vi.fn()} />)

    expect(screen.getByLabelText(/Email/)).toBeRequired()
  })

  it('links the error message to the input', () => {
    render(<TextField label="Email" value="x" onChange={vi.fn()} error="Ingrese un email válido." />)

    const input = screen.getByLabelText('Email')
    expect(input).toBeInvalid()
    expect(input).toHaveAccessibleDescription('Ingrese un email válido.')
  })
})
