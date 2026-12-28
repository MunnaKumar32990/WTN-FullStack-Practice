import { useState } from 'react'

// Counter component: the count lives in state with useState.
// Clicking a button calls the setter with a new value, React
// re-renders the component, and the updated count is shown.
// The count variable itself is never changed directly.
function Counter() {
  const [count, setCount] = useState(0)

  return (
    <section className="counter-panel">
      <h2>Counter (useState)</h2>
      <p className="counter-value">Count: {count}</p>
      <div className="counter-buttons">
        <button type="button" onClick={() => setCount(count - 1)}>
          Decrement
        </button>
        <button type="button" onClick={() => setCount(0)}>
          Reset
        </button>
        <button type="button" onClick={() => setCount(count + 1)}>
          Increment
        </button>
      </div>
    </section>
  )
}

export default Counter
