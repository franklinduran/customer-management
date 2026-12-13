import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { useState } from 'react'
import { describe, expect, it } from 'vitest'
import { SearchField } from './SearchField'

function Harness({ initial = '' }: Readonly<{ initial?: string }>) {
  const [value, setValue] = useState(initial)
  return (
    <>
      <input aria-label="Otro campo" />
      <SearchField value={value} onChange={setValue} />
    </>
  )
}

describe('SearchField', () => {
  it('focuses the search box when "/" is pressed outside a field', async () => {
    const user = userEvent.setup()
    render(<Harness />)

    await user.keyboard('/')

    expect(screen.getByRole('searchbox', { name: 'Buscar clientes' })).toHaveFocus()
    expect(screen.getByRole('searchbox')).toHaveValue('')
  })

  it('does not steal "/" while typing in another field', async () => {
    const user = userEvent.setup()
    render(<Harness />)

    await user.type(screen.getByLabelText('Otro campo'), 'a/b')

    expect(screen.getByLabelText('Otro campo')).toHaveValue('a/b')
    expect(screen.getByRole('searchbox')).not.toHaveFocus()
  })

  it('clears the text with the × button', async () => {
    const user = userEvent.setup()
    render(<Harness initial="ana" />)

    await user.click(screen.getByRole('button', { name: 'Limpiar búsqueda' }))

    expect(screen.getByRole('searchbox')).toHaveValue('')
    expect(screen.getByRole('searchbox')).toHaveFocus()
    expect(screen.queryByRole('button', { name: 'Limpiar búsqueda' })).not.toBeInTheDocument()
  })

  it('clears the text with Escape', async () => {
    const user = userEvent.setup()
    render(<Harness initial="ana" />)

    await user.click(screen.getByRole('searchbox'))
    await user.keyboard('{Escape}')

    expect(screen.getByRole('searchbox')).toHaveValue('')
  })
})
