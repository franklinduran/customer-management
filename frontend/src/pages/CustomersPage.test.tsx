import { render, screen, waitFor, within } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { beforeEach, describe, expect, it, vi } from 'vitest'
import { customersApi } from '../api/customersApi'
import { aCustomer, aPage, anAddress, fail, ok } from '../test/fixtures'
import { CustomersPage } from './CustomersPage'

vi.mock('../api/customersApi', () => ({
  customersApi: {
    list: vi.fn(),
    create: vi.fn(),
    update: vi.fn(),
    remove: vi.fn(),
    addAddress: vi.fn(),
    updateAddress: vi.fn(),
    removeAddress: vi.fn(),
  },
}))
const api = vi.mocked(customersApi)

const ana = aCustomer()
const luis = aCustomer({ id: 2, name: 'Luis Peña', email: 'luis@example.com', addresses: [] })

describe('CustomersPage', () => {
  beforeEach(() => {
    api.list.mockResolvedValue(ok(aPage([ana, luis])))
  })

  it('lists the customers with their count', async () => {
    render(<CustomersPage />)

    expect(await screen.findByRole('button', { name: /Ana Martínez/ })).toBeInTheDocument()
    expect(screen.getByRole('button', { name: /Luis Peña/ })).toBeInTheDocument()
    expect(screen.getByText('2 clientes')).toBeInTheDocument()
  })

  it('invites to create the first customer when there are none', async () => {
    const user = userEvent.setup()
    api.list.mockResolvedValue(ok(aPage([])))
    render(<CustomersPage />)

    expect(await screen.findByText('Aún no hay clientes')).toBeInTheDocument()
    await user.click(screen.getByRole('button', { name: 'Crear cliente' }))

    expect(screen.getByRole('heading', { name: 'Nuevo cliente' })).toBeInTheDocument()
  })

  it('searches and offers to clear a search without results', async () => {
    const user = userEvent.setup()
    render(<CustomersPage />)
    await screen.findByRole('button', { name: /Ana Martínez/ })
    api.list.mockResolvedValue(ok(aPage([])))

    await user.type(screen.getByRole('searchbox'), 'zzz')

    expect(await screen.findByText('Sin resultados para «zzz»')).toBeInTheDocument()
    expect(api.list).toHaveBeenLastCalledWith('zzz', 0, 10, expect.any(AbortSignal))
    expect(screen.getByText('0 resultados')).toBeInTheDocument()

    api.list.mockResolvedValue(ok(aPage([ana, luis])))
    await user.click(screen.getAllByRole('button', { name: 'Limpiar búsqueda' })[0])
    expect(await screen.findByRole('button', { name: /Ana Martínez/ })).toBeInTheDocument()
  })

  it('shows load errors with a retry button', async () => {
    const user = userEvent.setup()
    api.list.mockResolvedValueOnce(fail({ code: 'NETWORK_ERROR' }))
    render(<CustomersPage />)

    expect(await screen.findByText('No se pudo cargar la lista')).toBeInTheDocument()
    expect(screen.getByText(/No se pudo conectar con el servidor/)).toBeInTheDocument()

    await user.click(screen.getByRole('button', { name: 'Reintentar' }))
    expect(await screen.findByRole('button', { name: /Ana Martínez/ })).toBeInTheDocument()
  })

  it('paginates', async () => {
    const user = userEvent.setup()
    api.list.mockResolvedValue(ok(aPage([ana], { size: 1, totalItems: 2, totalPages: 2 })))
    render(<CustomersPage />)

    const pagination = await screen.findByRole('navigation', { name: 'Paginación' })
    expect(pagination).toHaveTextContent('1–1 de 2')
    expect(within(pagination).getByRole('button', { name: 'Anterior' })).toBeDisabled()

    await user.click(within(pagination).getByRole('button', { name: 'Siguiente' }))
    expect(api.list).toHaveBeenLastCalledWith('', 1, 10, expect.any(AbortSignal))
  })

  it('creates a customer, confirms it and shows it expanded', async () => {
    const user = userEvent.setup()
    const created = aCustomer({ id: 3, name: 'Marta Gómez', email: 'marta@example.com' })
    api.create.mockResolvedValue(ok(created))
    render(<CustomersPage />)
    await screen.findByRole('button', { name: /Ana Martínez/ })

    await user.click(screen.getByRole('button', { name: 'Nuevo cliente' }))
    await user.type(screen.getByLabelText(/Nombre o razón social/), 'Marta Gómez')
    api.list.mockResolvedValue(ok(aPage([ana, luis, created])))
    await user.click(screen.getByRole('button', { name: 'Crear cliente' }))

    expect(await screen.findByText('Cliente creado')).toBeInTheDocument()
    expect(await screen.findByRole('button', { name: /Marta Gómez/ })).toHaveAttribute('aria-expanded', 'true')
  })

  it('deletes a customer only after confirmation', async () => {
    const user = userEvent.setup()
    api.remove.mockResolvedValue(ok(null))
    render(<CustomersPage />)

    await user.click(await screen.findByRole('button', { name: /Ana Martínez/ }))
    await user.click(screen.getAllByRole('button', { name: 'Eliminar' })[0])

    const dialog = screen.getByRole('dialog', { name: '¿Eliminar?' })
    expect(dialog).toHaveTextContent('Se eliminará a Ana Martínez junto con su dirección.')
    expect(api.remove).not.toHaveBeenCalled()

    api.list.mockResolvedValue(ok(aPage([luis])))
    await user.click(within(dialog).getByRole('button', { name: 'Eliminar' }))

    expect(api.remove).toHaveBeenCalledWith(1)
    expect(await screen.findByText('Cliente eliminado')).toBeInTheDocument()
    await waitFor(() => expect(screen.queryByRole('button', { name: /Ana Martínez/ })).not.toBeInTheDocument())
  })

  it('reports a failed deletion', async () => {
    const user = userEvent.setup()
    api.removeAddress.mockResolvedValue(fail({ code: 'ADDRESS_NOT_FOUND' }))
    api.list.mockResolvedValue(ok(aPage([aCustomer({ addresses: [anAddress({ label: 'Casa' })] })])))
    render(<CustomersPage />)

    await user.click(await screen.findByRole('button', { name: /Ana Martínez/ }))
    await user.click(screen.getByRole('button', { name: 'Eliminar Casa' }))
    await user.click(within(screen.getByRole('dialog')).getByRole('button', { name: 'Eliminar' }))

    expect(await screen.findByText('La dirección ya no existe.')).toBeInTheDocument()
  })
})
