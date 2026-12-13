import { describe, expect, it } from 'vitest'
import { initials } from './initials'

describe('initials', () => {
  it.each([
    ['Ana Martínez', 'AM'],
    ['ana maría pérez', 'AM'],
    ['  Distribuidora   Corripio ', 'DC'],
    ['Claro', 'C'],
    ['', ''],
  ])('%s → %s', (name, expected) => {
    expect(initials(name)).toBe(expected)
  })
})
