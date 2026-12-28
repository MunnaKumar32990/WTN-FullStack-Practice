# Day 18 - Output Screenshots

Output cards for the Higher Order Components and render props
exercises, in order:

1. withLogger HOC - wraps a component and logs its props on
   every render, with a readable displayName

   ![withLogger HOC](01-withlogger-hoc.svg)

2. withLogger applied to StudentCard - one log entry per card,
   shown on the page through the onLog callback

   ![Logger panel](02-logger-panel.svg)

3. Render props StudentDataProvider - children as a function
   receiving students, loading, search and filtered data

   ![Render props provider](03-render-props-provider.svg)

4. HOC vs render props vs custom hooks comparison

   ![Pattern comparison](04-pattern-comparison.svg)

5. Dev server, production build and lint results

   ![Dev server and build](05-dev-server-and-build.svg)

The plain text run log is in [output-log.txt](output-log.txt).
