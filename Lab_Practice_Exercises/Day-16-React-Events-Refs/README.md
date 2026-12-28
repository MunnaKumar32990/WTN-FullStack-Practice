# Day 16 - React Events, Refs and Lifecycle

## What I built

I extended the Student Management System React app from Day 15 with
events, refs and lifecycle:

1. **Click, change and submit events** - clicking **View details** on a
   student card selects that student for the details panel; typing in
   the search box (`onChange`) filters the list; the **Student Enquiry**
   form handles `onSubmit` with `event.preventDefault()`, validates the
   name and message, and adds the enquiry to a list below the form
   without reloading the page. **Reload students** and **Hide/Show
   lifecycle demo** are click events too.
2. **useRef to focus an input** - the **Focus search box** button calls
   `searchInputRef.current.focus()`. The enquiry form also refocuses
   the name field after a successful submit.
3. **useEffect** - on mount, an effect loads the mock student records
   after a short timer that stands in for a fetch call, showing
   "Loading students..." meanwhile; clicking Reload runs it again. A
   second effect keeps the browser tab title in step with the search
   result, for example `1 student for "pri" - Student Management
   System`.
4. **Class component lifecycle** - `ClassLifecycleDemo` is a class
   component whose on-screen log shows `constructor`,
   `componentDidMount`, `componentDidUpdate` (when its count changes)
   and cleanup in `componentWillUnmount` (its one-second timer is
   cleared). Hiding the panel unmounts it; showing it mounts a fresh
   copy.

The Counter and MarksCalculator from Day 15 are still on the page.

## Events

React attaches handlers with camelCase props: `onClick`, `onChange`,
`onSubmit`. The handler receives a **synthetic event** - React's
cross-browser wrapper around the browser event, with the same
properties I need, such as `event.target.value` for an input and
`event.preventDefault()` to stop the browser's default action (for a
form, reloading the page). I pass the function itself
(`onClick={handleIncrement}`), not a call to it
(`onClick={handleIncrement()}` would run during render). To pass an
argument I wrap it in an arrow function, as in the card's
`onSelect={() => onSelect(student)}`.

**Controlled inputs**: the search box and enquiry fields get their
`value` from state and update that state in `onChange`, so React state
is the single source of truth for what the input shows.

## Refs vs state

| | State (`useState`) | Ref (`useRef`) |
| --- | --- | --- |
| Changing it | Re-renders the component | Does not re-render |
| Used for | Values shown on screen | DOM nodes, timers, mutable values that are not rendered |
| Example here | `searchText`, `selectedId`, enquiries | `searchInputRef` pointing at the search input |

The previous search text is shown on screen, so it is state; the input
element itself renders nothing, so it is a ref. Reading
`ref.current` during render is avoided - refs are for event handlers
and effects.

## useEffect, dependencies and cleanup

`useEffect(fn, deps)` runs `fn` after render. The dependency array
controls when it re-runs: `[loadCount]` re-runs the student load only
when Reload is clicked, `[filteredStudents.length, searchText]`
updates the tab title when the result changes, and `[]` would run
once after mount. If `fn` returns a function, React calls it as
**cleanup** before re-running the effect and when the component
unmounts - here it cancels the load timer (`clearTimeout`) and
restores the plain tab title. Cleanup is what prevents a late timer
or subscription from updating a component that is already gone.

The loading flag is derived (`loadedFor !== loadCount`) instead of
being set inside the effect, so the effect only synchronises with
the outside world (the timer) and does not trigger extra renders.

## Class lifecycle vs hooks

| Class component | Hooks equivalent |
| --- | --- |
| `constructor` - initialise `this.state` | `useState` initial values |
| `componentDidMount` - after first render | `useEffect(fn, [])` |
| `componentDidUpdate` - after a state/props change | `useEffect(fn, [value])` |
| `componentWillUnmount` - cleanup | The function returned from `useEffect` |
| `this.setState(...)` | The setter from `useState` |

In `ClassLifecycleDemo`, `componentDidUpdate` compares
`previousState.count` with the current count before logging, so
logging an update does not trigger another logged update forever.
`componentWillUnmount` can only clean up (clear the timer) - the
component is leaving the screen, so `setState` is no longer possible.

One development-only note: `main.jsx` wraps the app in `StrictMode`,
which in development mounts, unmounts and remounts components once
to surface missing cleanup. The lifecycle log and the student load
can therefore appear to run twice in `npm run dev`; a production
build does not do this.

## Project structure

```text
student-react-app/
  src/
    App.jsx                       events, refs, effects, composition
    components/
      Header.jsx                  page title
      Welcome.jsx                 welcome card from Day 13
      StudentSearch.jsx           controlled search box + focus button
      StudentList.jsx             grid of StudentCards / no-results
      StudentCard.jsx             one student, View details button
      StudentDetails.jsx          details of the selected student
      EnquiryForm.jsx             submit event, validation, refocus
      ClassLifecycleDemo.jsx      class lifecycle with on-screen log
      Counter.jsx                 useState counter from Day 15
      MarksCalculator.jsx         marks calculator from Day 15
      Footer.jsx                  closing note
    data/students.js              mock student records
    utils/marks.js                grade and percentage calculation
    utils/students.js             search filter and tab title helpers
    utils/enquiry.js              enquiry form validation
```

## How to run

```bash
cd student-react-app
npm install
npm run dev
```

Then open http://localhost:5173 in the browser.

Things to try:

- Watch "Loading students..." appear briefly, then the five cards.
  Click **Reload students** to run the load again.
- Click **View details** on Priya Nair's card - the details panel
  switches to her and her card is highlighted.
- Type `pri` in the search box - only Priya Nair remains, the tab
  title becomes `1 student for "pri" - Student Management System`,
  and the previous search text is shown under the box. Click
  **Focus search box** from elsewhere on the page to jump back in.
- Submit the enquiry form empty - a validation message appears.
  Fill in name and message and submit - the enquiry is listed, the
  fields clear, and focus returns to the name field, with no reload.
- In the lifecycle panel, click **Increment count** and watch
  `componentDidUpdate` entries appear in the log. Click **Hide
  lifecycle demo**, then **Show lifecycle demo** - a fresh panel
  mounts with a new constructor/mount log and the timer restarts.

Production build and lint:

```bash
npm run build
npm run lint
```

## Output

See the [screenshots](screenshots/README.md) folder for output cards
and the run log.

## Explanation points

- React event handlers are camelCase props (`onClick`, `onChange`,
  `onSubmit`) receiving a synthetic event; `event.target.value` reads
  an input, `event.preventDefault()` stops the browser default such
  as a form reload. Pass the function, not a call to it.
- A controlled input takes its `value` from state and updates state
  in `onChange`, so state is the single source of truth.
- `useRef` holds a mutable value (usually a DOM node) whose change
  does not re-render; `useState` holds values that are rendered.
  Focusing an input is a ref job, showing the previous search is a
  state job.
- `useEffect` runs after render for work outside React - loading
  data, timers, `document.title`. The dependency array decides when
  it re-runs, and the returned cleanup function runs before re-runs
  and on unmount.
- Class lifecycle maps to hooks: constructor to `useState`,
  `componentDidMount`/`componentDidUpdate` to `useEffect` with
  dependencies, and `componentWillUnmount` to the effect cleanup.
- StrictMode double-invokes effects and mounts in development only,
  to expose missing cleanup; production builds are unaffected.
