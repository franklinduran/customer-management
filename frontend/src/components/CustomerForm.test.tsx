import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { describe, expect, it, vi } from 'vitest'
import { customersApi } from '../api/customersApi'
import { aCustomer, fail, ok } from '../test/fixtures'
import { CustomerForm } from './CustomerForm'

vi.mock('../api/customersApi', () => ({ customersApi: { create: vi.fn(), update: vi.fn() } }))
const api = vi.mocked(customersApi)

describe('CustomerForm', () => {
  it('creates a customer with several addresses', async () => {
    const user = userEvent.setup()
    const created = aCustomer()
    api.create.mockResolvedValue(ok(created))
    const onSaved = vi.fn()
    render(<CustomerForm onSaved={onSaved} onCancel={vi.fn()} />)

    expect(screen.getByLabelText(/Nombre o razón social/)).toHaveFocus()
    await user.type(screen.getByLabelText(/Nombre o razón social/), 'Ana Martínez')
    await user.type(screen.getByLabelText(/^Email/), 'ana@example.com')
    await user.type(screen.getByLabelText(/Calle y número/), 'Calle 1')
    await user.type(screen.getByLabelText(/Ciudad/), 'Santo Domingo')
    await user.click(screen.getByRole('button', { name: /Agregar otra dirección/ }))
    expect(screen.getByRole('group', { name: 'Direcciones (2)' })).toBeInTheDocument()
    await user.type(screen.getAllByLabelText(/Calle y número/)[1], 'Calle 2')
    await user.type(screen.getAllByLabelText(/Ciudad/)[1], 'Santiago')
    await user.click(screen.getByRole('button', { name: 'Crear cliente' }))

    expect(api.create).toHaveBeenCalledWith({
      name: 'Ana Martínez',
      email: 'ana@example.com',
      phone: '',
      addresses: [
        expect.objectContaining({ street: 'Calle 1', city: 'Santo Domingo', country: 'República Dominicana' }),
        expect.objectContaining({ street: 'Calle 2', city: 'Santiago' }),
      ],
    })
    expect(onSaved).toHaveBeenCalledWith(created)
  })

  it('can create a customer without addresses', async () => {
    const user = userEvent.setup()
    api.create.mockResolvedValue(ok(aCustomer({ addresses: [] })))
    render(<CustomerForm onSaved={vi.fn()} onCancel={vi.fn()} />)

    await user.click(screen.getByRole('button', { name: 'Quitar dirección 1' }))

    expect(screen.getByRole('group', { name: 'Direcciones (0)' })).toBeInTheDocument()
    expect(screen.getByRole('button', { name: /^Agregar dirección$/ })).toBeInTheDocument()
    await user.click(screen.getByRole('button', { name: 'Crear cliente' }))
    expect(api.create).toHaveBeenCalledWith(expect.objectContaining({ addresses: [] }))
  })

  it('shows server validation errors next to their fields and focuses the first one', async () => {
    const user = userEvent.setup()
    api.create.mockResolvedValue(fail({
      code: 'VALIDATION_FAILED',
      violations: [
        { field: 'email', code: 'Email', message: 'must be a well-formed email address' },
        { field: 'addresses[0].city', code: 'NotBlank', message: 'must not be blank' },
      ],
    }))
    const onSaved = vi.fn()
    render(<CustomerForm onSaved={onSaved} onCancel={vi.fn()} />)

    await user.click(screen.getByRole('button', { name: 'Crear cliente' }))

    expect(screen.getByRole('alert')).toHaveTextContent('Revise los campos marcados.')
    expect(screen.getByLabelText(/^Email/)).toHaveAccessibleDescription('Ingrese un email válido.')
    expect(screen.getByLabelText(/Ciudad/)).toHaveAccessibleDescription('Este campo es obligatorio.')
    expect(screen.getByLabelText(/^Email/)).toHaveFocus()
    expect(onSaved).not.toHaveBeenCalled()
  })

  it('edits only the details of an existing customer', async () => {
    const user = userEvent.setup()
    const customer = aCustomer()
    api.update.mockResolvedValue(ok({ ...customer, name: 'Ana M.' }))
    render(<CustomerForm customer={customer} onSaved={vi.fn()} onCancel={vi.fn()} />)

    expect(screen.queryByRole('group', { name: /Direcciones/ })).not.toBeInTheDocument()
    const name = screen.getByLabelText(/Nombre o razón social/)
    await user.clear(name)
    await user.type(name, 'Ana M.')
    await user.click(screen.getByRole('button', { name: 'Guardar cambios' }))

    expect(api.update).toHaveBeenCalledWith(1, { name: 'Ana M.', email: 'ana@example.com', phone: '809-555-0101' })
  })

  it('reports business errors such as a duplicated email', async () => {
    const user = userEvent.setup()
    api.update.mockResolvedValue(fail({ code: 'EMAIL_ALREADY_EXISTS' }))
    render(<CustomerForm customer={aCustomer()} onSaved={vi.fn()} onCancel={vi.fn()} />)

    await user.click(screen.getByRole('button', { name: 'Guardar cambios' }))

    expect(screen.getByRole('alert')).toHaveTextContent('Ya existe un cliente con ese email.')
  })

  it('cancels without saving', async () => {
    const onCancel = vi.fn()
    render(<CustomerForm onSaved={vi.fn()} onCancel={onCancel} />)

    await userEvent.click(screen.getByRole('button', { name: 'Cancelar' }))

    expect(onCancel).toHaveBeenCalledOnce()
    expect(api.create).not.toHaveBeenCalled()
  })
})
