import { useEffect, useRef } from 'react'

// withLogger is a Higher Order Component (HOC): a function that
// takes a component and returns a new, enhanced component.
//
// The wrapped component does not change at all. The wrapper adds
// one cross-cutting behaviour around it: every time it renders
// with props, it logs those props to the console, and - when the
// parent passes an onLog callback - also reports the entry so the
// page can show the log on screen.
//
// Usage:
//   const StudentCardWithLogger = withLogger(StudentCard)
//   <StudentCardWithLogger name="..." marks={92.5} onLog={addLog} />
function withLogger(WrappedComponent) {
  function WithLogger({ onLog, ...props }) {
    // Keep the latest callback in a ref so reporting a log entry
    // never becomes a reason to log again.
    const onLogRef = useRef(onLog)
    onLogRef.current = onLog

    // A stable text form of the props, so the effect below runs
    // when a prop value actually changes, not on every render
    // just because a new object identity was created.
    const propsText = JSON.stringify(props)

    useEffect(() => {
      const entry = `${WrappedComponent.name} rendered with props ${propsText}`
      console.log('[withLogger]', entry)
      onLogRef.current?.(entry)
    }, [propsText])

    // All original props are forwarded untouched.
    return <WrappedComponent {...props} />
  }

  // A readable name helps in React DevTools and error messages:
  // the wrapped StudentCard shows up as withLogger(StudentCard).
  WithLogger.displayName = `withLogger(${WrappedComponent.name})`

  return WithLogger
}

export default withLogger
