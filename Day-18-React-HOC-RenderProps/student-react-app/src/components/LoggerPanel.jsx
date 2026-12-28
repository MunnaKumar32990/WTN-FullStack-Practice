// LoggerPanel shows the entries reported by the withLogger HOC,
// so the prop logging is visible on the page as well as in the
// browser console. App keeps only the latest entries, and the
// Clear button empties the panel.
function LoggerPanel({ entries, onClear }) {
  return (
    <section className="logger-panel">
      <div className="logger-panel-header">
        <h2>withLogger output ({entries.length})</h2>
        <button type="button" className="btn" onClick={onClear}>
          Clear log
        </button>
      </div>
      <p>
        Each student card is wrapped by the <code>withLogger</code> HOC.
        Every render logs the card&apos;s props to the console and here.
        Searching re-renders the matching cards, so new entries appear.
      </p>
      {entries.length === 0 ? (
        <p className="logger-empty">No log entries yet.</p>
      ) : (
        <ol className="logger-entries">
          {entries.map((entry, index) => (
            <li key={`${index}-${entry}`}>{entry}</li>
          ))}
        </ol>
      )}
    </section>
  )
}

export default LoggerPanel
