// Shared HTTP client for the backend APIs.
//
// Every request goes through apiRequest(), which adds the base
// URL, JSON headers and a timeout, and turns failures into an
// ApiError carrying the HTTP status and the message from the
// response body. Pages only deal with data or an ApiError -
// they never touch fetch() directly.
//
// The base URL comes from VITE_API_BASE_URL (see .env.example)
// and defaults to the Spring Cloud Gateway from the Day 12
// backend mini-project: http://localhost:8080/api, where
// /students, /courses and /marks are routed to the student,
// course and marks services.

export const API_BASE_URL = (
  import.meta.env?.VITE_API_BASE_URL ?? 'http://localhost:8080/api'
).replace(/\/$/, '')

const TIMEOUT_MS = 8000

export class ApiError extends Error {
  constructor(message, status = 0) {
    super(message)
    this.name = 'ApiError'
    this.status = status
  }
}

// Reads the message out of an error response body. The backend
// returns { status, error, message } for known errors (404,
// 409) and Spring's default body for validation failures.
async function readErrorMessage(response) {
  try {
    const body = await response.json()
    if (body && typeof body.message === 'string') {
      return body.message
    }
    if (body && typeof body.error === 'string') {
      return body.error
    }
  } catch {
    // Body was not JSON; fall through to the status text.
  }
  return response.statusText || 'Request failed'
}

export async function apiRequest(path, options = {}) {
  const controller = new AbortController()
  const timer = setTimeout(() => controller.abort(), TIMEOUT_MS)

  let response
  try {
    response = await fetch(`${API_BASE_URL}${path}`, {
      ...options,
      signal: options.signal ?? controller.signal,
      headers: {
        'Content-Type': 'application/json',
        ...options.headers,
      },
    })
  } catch (error) {
    if (error.name === 'AbortError') {
      throw new ApiError(
        `The request timed out after ${TIMEOUT_MS / 1000} seconds. ` +
          'Is the backend running?',
      )
    }
    // fetch() rejects with a TypeError when the server cannot
    // be reached at all (backend down, wrong port, CORS block).
    throw new ApiError(
      `Could not reach the backend at ${API_BASE_URL}. ` +
        'Check that the gateway and services are running.',
    )
  } finally {
    clearTimeout(timer)
  }

  if (!response.ok) {
    throw new ApiError(await readErrorMessage(response), response.status)
  }

  // 204 No Content (successful DELETE) has no body to parse.
  if (response.status === 204) {
    return null
  }
  return response.json()
}
