import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { describe, expect, it, vi } from 'vitest'
import { customersApi } from '../api/customersApi'
import { anAddress, fail, ok } from '../test/fixtures'
import { AddressForm } from './AddressForm'

vi.mock('../api/customersApi', () => ({ customersApi: { addAddress: vi.fn(), updateAddress: vi.fn() } }))
const api = vi.mocked(customersApi)

describe('AddressForm', () => {
  it('adds an address with the default country', async () => {
    const user = userEvent.setup()
    api.addAddress.mockResolvedValue(ok(anAddress()))
    const onSaved = vi.fn()
    render(<AddressForm customerId={5} onSaved={onSaved} onCancel={vi.fn()} />)

    expect(screen.getByLabelText('Etiqueta')).toHaveFocus()
    await user.type(screen.getByLabelText(/Calle y número/), 'Av. Winston Churchill 25')
    await user.type(screen.getByLabelText(/Ciudad/), 'Santo Domingo')
    await user.click(screen.getByRole('button', { name: 'Agregar dirección' }))

    expect(api.addAddress).toHaveBeenCalledWith(5, {
      label: '',
      street: 'Av. Winston Churchill 25',
      city: 'Santo Domingo',
      state: '',
      postalCode: '',
      country: 'República Dominicana',
    })
    expect(onSaved).toHaveBeenCalledOnce()
  })

  it('edits an existing address, prefilled with its values', async () => {
    const user = userEvent.setup()
    const address = anAddress({ id: 8, state: null })
    api.updateAddress.mockResolvedValue(ok(address))
    render(<AddressForm customerId={5} address={address} onSaved={vi.fn()} onCancel={vi.fn()} />)

    expect(screen.getByLabelText(/Calle y número/)).toHaveValue(address.street)
    expect(screen.getByLabelText('Provincia')).toHaveValue('')
    await user.click(screen.getByRole('button', { name: 'Guardar cambios' }))

    expect(api.updateAddress).toHaveBeenCalledWith(5, 8, expect.objectContaining({ street: address.street }))
  })

  it('keeps the form open when the address no longer exists', async () => {
    const user = userEvent.setup()
    api.updateAddress.mockResolvedValue(fail({ code: 'ADDRESS_NOT_FOUND' }))
    const onSaved = vi.fn()
    render(<AddressForm customerId={5} address={anAddress()} onSaved={onSaved} onCancel={vi.fn()} />)

    await user.click(screen.getByRole('button', { name: 'Guardar cambios' }))

    expect(screen.getByRole('alert')).toHaveTextContent('La dirección ya no existe.')
    expect(onSaved).not.toHaveBeenCalled()
  })
})
