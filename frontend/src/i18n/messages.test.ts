import { describe, expect, it } from 'vitest'
import type { ResultError } from '../api/types'
import { errorMessage, violationsByField } from './messages'

const validationError: ResultError = {
  code: 'VALIDATION_FAILED',
  message: 'Request validation failed',
  violations: [
    { field: 'email', code: 'Email', message: 'must be a well-formed email address' },
    { field: 'email', code: 'NotBlank', message: 'must not be blank' },
    { field: 'addresses[0].city', code: 'NotBlank', message: 'must not be blank' },
    { field: 'name', code: 'UnknownConstraint', message: 'server message' },
  ],
}

describe('errorMessage', () => {
  it('localizes known error codes', () => {
    expect(errorMessage({ code: 'EMAIL_ALREADY_EXISTS', message: 'Email exists', violations: [] }))
      .toBe('Ya existe un cliente con ese email.')
  })

  it('falls back to the server message for unknown codes', () => {
    expect(errorMessage({ code: 'SOMETHING_NEW', message: 'Something new happened', violations: [] }))
      .toBe('Something new happened')
  })
})

describe('violationsByField', () => {
  it('returns an empty map when there is no error', () => {
    expect(violationsByField(null)).toEqual({})
  })

  it('keeps the first violation per field and localizes known constraints', () => {
    expect(violationsByField(validationError)).toEqual({
      email: 'Ingrese un email válido.',
      'addresses[0].city': 'Este campo es obligatorio.',
      name: 'server message',
    })
  })
})
