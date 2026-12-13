import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { describe, expect, it, vi } from 'vitest'
import type { Customer } from '../api/types'
import { aCustomer, anAddress } from '../test/fixtures'
import { CustomerRow, type RowMode } from './CustomerRow'

function renderRow(customer: Customer, props: { expanded?: boolean; mode?: RowMode; search?: string } = {}) {
  const handlers = {
    onToggle: vi.fn(),
    onModeChange: vi.fn(),
    onSaved: vi.fn(),
    onDelete: vi.fn(),
    onRemoveAddress: vi.fn(),
  }
  render(
    <ul>
      <CustomerRow customer={customer} expanded={props.expanded ?? false} mode={props.mode ?? { kind: 'view' }}
        search={props.search} {...handlers} />
    </ul>,
  )
  return handlers
}

describe('CustomerRow', () => {
  it('summarizes the customer and toggles on click', async () => {
    const handlers = renderRow(aCustomer({ addresses: [anAddress(), anAddress({ id: 11 })] }))

    const toggle = screen.getByRole('button', { name: /Ana Martínez/ })
    expect(toggle).toHaveAttribute('aria-expanded', 'false')
    expect(toggle).toHaveTextContent('ana@example.com')
    expect(toggle).toHaveTextContent('2 direcciones')

    await userEvent.click(toggle)
    expect(handlers.onToggle).toHaveBeenCalledOnce()
  })

  it('highlights the current search', () => {
    renderRow(aCustomer(), { search: 'martí' })

    expect(screen.getByText('Martí', { selector: 'mark' })).toBeInTheDocument()
  })

  it('shows contact links and the addresses when expanded', () => {
    renderRow(aCustomer(), { expanded: true })

    expect(screen.getByRole('link', { name: 'ana@example.com' })).toHaveAttribute('href', 'mailto:ana@example.com')
    expect(screen.getByRole('link', { name: '809-555-0101' })).toHaveAttribute('href', 'tel:8095550101')
    expect(screen.getByText('Cliente desde').nextElementSibling).toHaveTextContent('15 de enero de 2026')
    const address = screen.getByText(/Calle El Conde 101/).closest('li')!
    expect(address).toHaveTextContent('Santo Domingo, Distrito Nacional, 10210')
  })

  it('says when there is no phone or address', () => {
    renderRow(aCustomer({ phone: null, addresses: [] }), { expanded: true })

    expect(screen.getByText('Sin teléfono')).toBeInTheDocument()
    expect(screen.getByText('Sin direcciones.')).toBeInTheDocument()
  })

  it('switches to the inline forms and asks to delete', async () => {
    const user = userEvent.setup()
    const address = anAddress({ id: 42, label: 'Oficina' })
    const handlers = renderRow(aCustomer({ addresses: [address] }), { expanded: true })
    await user.click(screen.getByRole('button', { name: 'Editar' }))
    expect(handlers.onModeChange).toHaveBeenLastCalledWith({ kind: 'editCustomer' })

    await user.click(screen.getByRole('button', { name: 'Editar Oficina' }))
    expect(handlers.onModeChange).toHaveBeenLastCalledWith({ kind: 'editAddress', addressId: 42 })

    await user.click(screen.getByRole('button', { name: /Agregar dirección/ }))
    expect(handlers.onModeChange).toHaveBeenLastCalledWith({ kind: 'addAddress' })

    await user.click(screen.getByRole('button', { name: 'Eliminar Oficina' }))
    expect(handlers.onRemoveAddress).toHaveBeenCalledWith(address)

    await user.click(screen.getByRole('button', { name: 'Eliminar' }))
    expect(handlers.onDelete).toHaveBeenCalledOnce()
  })

  it('replaces the address card by its form while editing it', () => {
    renderRow(aCustomer({ addresses: [anAddress({ id: 42 })] }), {
      expanded: true,
      mode: { kind: 'editAddress', addressId: 42 },
    })

    expect(screen.getByRole('heading', { name: 'Editar dirección' })).toBeInTheDocument()
    expect(screen.getByLabelText(/Calle y número/)).toHaveValue('Calle El Conde 101')
  })
})
