import type { Result } from './types'

export const NETWORK_ERROR = 'NETWORK_ERROR'
export const INVALID_RESPONSE = 'INVALID_RESPONSE'

export function failure<T>(code: string, message: string): Result<T> {
  return { success: false, data: null, error: { code, message, violations: [] } }
}

function isResult(body: unknown): body is Result<unknown> {
  return typeof body === 'object' && body !== null && 'success' in body
}

export async function request<T>(url: string, init?: RequestInit): Promise<Result<T>> {
  let response: Response
  try {
    response = await fetch(url, {
      ...init,
      headers: { 'Content-Type': 'application/json', Accept: 'application/json', ...init?.headers },
    })
  } catch {
    return failure(NETWORK_ERROR, 'Could not reach the server')
  }

  const body: unknown = await response.json().catch(() => null)
  return isResult(body)
    ? (body as Result<T>)
    : failure(INVALID_RESPONSE, `Unexpected response from the server (HTTP ${response.status})`)
}
