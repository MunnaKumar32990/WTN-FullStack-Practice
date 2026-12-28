import { API_BASE_URL } from '../api/client.js'

// ApiStatus: the loading and error states every API-backed
// page shares. While loading it shows a plain message; on
// error it shows what went wrong, where the frontend was
// trying to connect, and a Retry button that re-runs the
// load - so a stopped backend is a clear panel, not a
// blank page.
function ApiStatus({ loading, error, onRetry, noun = 'records' }) {
  if (loading) {
    return (
      <p className="loading-message" role="status">
        Loading {noun} from the backend...
      </p>
    )
  }

  if (error) {
    return (
      <section className="error-panel" role="alert">
        <h2>Could not load {noun}</h2>
        <p>{error.message}</p>
        {error.status > 0 && <p>HTTP status: {error.status}</p>}
        <p>
          The frontend connects to <code>{API_BASE_URL}</code>. Start
          the backend (Eureka, student/course/marks services, then
          the gateway on port 8080) and try again.
        </p>
        <button type="button" className="btn" onClick={onRetry}>
          Retry
        </button>
      </section>
    )
  }

  return null
}

export default ApiStatus
