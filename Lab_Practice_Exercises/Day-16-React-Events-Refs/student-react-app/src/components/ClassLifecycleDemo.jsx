import { Component } from 'react'

// ClassLifecycleDemo component: the class-component lifecycle.
// The log on screen shows each phase as it happens:
//   constructor        - state is initialised
//   componentDidMount  - first render is on screen, timer starts
//   componentDidUpdate - runs after every state change
//   componentWillUnmount - cleanup (timer cleared) before removal
// Hide the panel from App to unmount it, then show it again to
// mount a fresh copy. In development, StrictMode mounts, unmounts
// and remounts once to surface missing cleanup, so the mount log
// can appear twice - that does not happen in a production build.
class ClassLifecycleDemo extends Component {
  constructor(props) {
    super(props)
    this.state = {
      count: 0,
      seconds: 0,
      log: ['constructor: state initialised'],
    }
  }

  componentDidMount() {
    this.addLog('componentDidMount: mounted, timer started')
    this.timerId = setInterval(() => {
      this.setState((previous) => ({ seconds: previous.seconds + 1 }))
    }, 1000)
  }

  componentDidUpdate(previousProps, previousState) {
    // Guard on the count so logging an update does not itself
    // trigger another logged update forever.
    if (previousState.count !== this.state.count) {
      this.addLog(
        `componentDidUpdate: count ${previousState.count} -> ${this.state.count}`,
      )
    }
  }

  componentWillUnmount() {
    clearInterval(this.timerId)
    // The component is leaving the screen, so setState is no
    // longer possible here - cleanup only.
    console.log('componentWillUnmount: timer cleared')
  }

  addLog = (entry) => {
    this.setState((previous) => ({
      log: [...previous.log.slice(-7), entry],
    }))
  }

  handleIncrement = () => {
    this.setState((previous) => ({ count: previous.count + 1 }))
  }

  render() {
    const { count, seconds, log } = this.state
    return (
      <section className="lifecycle-panel">
        <h2>Class Component Lifecycle</h2>
        <p>
          Mounted for {seconds} {seconds === 1 ? 'second' : 'seconds'}.
          Count: {count}
        </p>
        <button type="button" className="btn" onClick={this.handleIncrement}>
          Increment count
        </button>
        <ol className="lifecycle-log">
          {log.map((entry, index) => (
            <li key={`${index}-${entry}`}>{entry}</li>
          ))}
        </ol>
      </section>
    )
  }
}

export default ClassLifecycleDemo
