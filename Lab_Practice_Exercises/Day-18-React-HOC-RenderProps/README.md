# Day 18 - Higher Order Components and Render Props

React frontend for the Student Management System, continued from
Day 17. Today's exercises are about **reusing logic** across
components: first with a Higher Order Component, then with
render props, and finally comparing both with custom hooks.

## Exercises

1. **withLogger HOC** - `src/hoc/withLogger.jsx` is a function
   that takes a component and returns a new component. The
   wrapper logs the props it receives on every render - to the
   browser console, and through an optional `onLog` callback so
   the page can show the same entries in a log panel. It sets a
   readable `displayName` (`withLogger(StudentCard)`) and
   forwards every original prop untouched.
2. **HOC applied to StudentCard** - `StudentList` creates
   `StudentCardWithLogger = withLogger(StudentCard)` once,
   outside the component, and renders every card through it.
   `StudentCard` itself is unchanged. Searching re-renders the
   matching cards, so new log entries appear; the panel keeps
   the latest 12 and has a Clear log button.
3. **Render props DataProvider** -
   `src/components/StudentDataProvider.jsx` takes `children` as
   a function and calls it with the student data:
   `{ students, loading, search, setSearch, filtered, topper }`.
   The provider owns the data; the caller decides what to
   render. In `App.jsx` the same data feeds the search box, the
   card list, the details panel and a Topper summary.
4. **Compare HOC vs render props vs hooks** - see the table
   below. The reusable logic itself lives in a custom hook,
   `src/hooks/useStudents.js`, and the provider shares it
   through the render prop.

## How the pieces fit

```text
App
└── StudentDataProvider          (render prop, uses useStudents)
    └── ({ filtered, search, setSearch, topper }) => (
          StudentSearch, StudentList, StudentDetails, Topper
        )
StudentList
└── withLogger(StudentCard)      (HOC, one per student)
LoggerPanel                      (shows the HOC log entries)
```

The hook holds the state and effects (simulated loading with a
timer and cleanup, search text, filtered list, topper). The
render prop is one way of handing that logic to components that
need to decide their own markup. The HOC adds behaviour
(logging) around a component without changing it.

## HOC vs render props vs custom hooks

| | Higher Order Component | Render props | Custom hook |
| --- | --- | --- | --- |
| Shape | `withLogger(StudentCard)` returns a component | `<Provider>{(data) => ...}</Provider>` | `const data = useStudents()` |
| Good for | Adding behaviour around a component (logging, auth checks, styling) | Sharing state/logic while the caller controls rendering | Sharing stateful logic between components |
| Data flow | Injected as props | Passed to the child function | Returned as values |
| Watch out for | Prop name collisions, wrapper nesting ("wrapper hell"), unclear where a prop came from | Nesting when several providers combine, re-renders of the child function | Must follow the rules of hooks (top level only) |
| In this app | `withLogger` around each card | `StudentDataProvider` feeding list/search/topper | `useStudents` holding the actual logic |

In modern React, hooks are usually the first choice for sharing
logic because they compose without extra components in the tree.
HOCs and render props are still common in existing codebases and
libraries, so it is worth recognising all three.

## Notes

- Apply a HOC **once, outside render**. Creating
  `withLogger(StudentCard)` inside a component would produce a
  new component type on every render and remount every card.
- The wrapper logs in `useEffect`, comparing the props as text,
  so an entry is added when a prop value actually changes.
- In development, React StrictMode mounts components twice to
  surface bugs, so log entries can appear in pairs while running
  `npm run dev`. The panel skips identical consecutive entries,
  and the production build does not double-invoke.
- The student records are still mock data with a simulated
  loading delay, until the backend integration exercise.

## Run

```bash
cd student-react-app
npm install
npm run dev
```

Open http://localhost:5173. You should see "Loading
students..." briefly, then five student cards, and five
`withLogger` entries in the log panel (also in the browser
console). Search for `pri` - one card remains and a new log
entry appears. Click **View details** on a card and watch the
`isSelected` prop change in the log. **Clear log** empties the
panel.

Other scripts: `npm run build` for a production build,
`npm run lint` for linting.

## Output

See the [screenshots](screenshots/README.md) folder and the
[run log](screenshots/output-log.txt).

## Explanation points

- A Higher Order Component is a function that takes a component
  and returns an enhanced component; the original is not
  modified, and props are forwarded through the wrapper.
- Render props invert control: the provider owns the logic and
  calls the child function with the data, so rendering stays
  with the caller and one provider can feed many different UIs.
- A custom hook packages stateful logic as a plain function;
  it is the simplest to compose and test, which is why the
  provider here is built on `useStudents`.
- All three patterns solve the same problem - reusing logic
  without copying it - and differ in how the logic reaches the
  component: injected props, a child function, or a return
  value.
