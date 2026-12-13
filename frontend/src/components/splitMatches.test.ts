import { describe, expect, it } from 'vitest'
import { splitMatches } from './splitMatches'

describe('splitMatches', () => {
  it('returns the whole text when there is no query', () => {
    expect(splitMatches('Ana Martínez', '  ')).toEqual([{ text: 'Ana Martínez', match: false, start: 0 }])
  })

  it('marks every case-insensitive occurrence', () => {
    expect(splitMatches('Ana Banana', 'ana')).toEqual([
      { text: 'Ana', match: true, start: 0 },
      { text: ' B', match: false, start: 3 },
      { text: 'ana', match: true, start: 5 },
      { text: 'na', match: false, start: 8 },
    ])
  })

  it('treats regular expression characters literally', () => {
    expect(splitMatches('(809) 555-0101', '(809)')).toEqual([
      { text: '(809)', match: true, start: 0 },
      { text: ' 555-0101', match: false, start: 5 },
    ])
  })

  it('returns nothing for empty text', () => {
    expect(splitMatches('', 'ana')).toEqual([])
  })
})
