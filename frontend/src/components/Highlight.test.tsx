import { render } from '@testing-library/react'
import { describe, expect, it } from 'vitest'
import { Highlight } from './Highlight'

describe('Highlight', () => {
  it('marks the matching parts and keeps the full text', () => {
    const { container } = render(<p><Highlight text="Ana Martínez" query="mart" /></p>)

    expect(container).toHaveTextContent('Ana Martínez')
    expect([...container.querySelectorAll('mark')].map((mark) => mark.textContent)).toEqual(['Mart'])
  })
})
