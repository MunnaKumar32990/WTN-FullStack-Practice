# Day 15 - React Props and State

## What I built

I extended the Student Management System React app from Day 14 with props
and state:

1. **Props to StudentCard** - `StudentList` now passes each value as an
   individual prop (`name`, `department`, `email`, `marks`), and the card
   derives the grade (A/B/C/D/E/F) and Pass/Fail result from the marks prop.
2. **Counter component** - `Counter.jsx` keeps a count in state with
   `useState`, with Increment, Decrement and Reset buttons.
3. **Marks calculator** - `MarksCalculator.jsx` takes marks for three
   subjects (Java, Spring Boot, React) and shows total, percentage, grade
   and result live as I type. Blank fields are ignored, and with no marks
   entered it asks for at least one subject mark.
4. **Student search** - a search box filters the five students by name or
   department as I type, shows how many students were found, and shows
   "No students match your search." when nothing matches.

The grade/percentage calculation lives in `src/utils/marks.js` so the card
and the calculator always follow the same rule: A from 90, B from 80,
C from 70, D from 60, E from 50, otherwise F; Pass is 50% or more.

## Props vs state

| | Props | State |
| --- | --- | --- |
| Where it comes from | Passed in by the parent component | Owned by the component itself (`useState`) |
| Can the component change it? | No, props are read-only | Yes, through the setter function |
| Example here | `StudentCard` receives `name`, `marks` | `Counter` owns `count`; `App` owns `searchText` |
| What happens on change | Parent re-renders and passes new props | Component re-renders with the new value |

## How the state works in this app

- **useState** returns the current value and a setter:
  `const [count, setCount] = useState(0)`. Calling `setCount(count + 1)`
  does not change `count` directly - it asks React to re-render the
  component with the new value.
- **Immutability**: in the marks calculator I build a new array with
  `map()` instead of editing the old one, so React can see the state
  changed. Changing the old array in place would not trigger a re-render
  reliably.
- **Lifted state**: the search text is state in `App`, not in the search
  box, because both `StudentSearch` (to show the text) and `StudentList`
  (to show only matching students) need it. `App` passes the value and
  the setter down as props - this is called lifting state up.
- **Derived values are not state**: the filtered list, the grade on a
  card, and the calculator result are calculated during render from
  props/state instead of being stored separately, so they can never go
  out of sync.

## Project structure

```text
student-react-app/
  src/
    App.jsx                  search state (lifted), page composition
    components/
      Header.jsx             page title
      Welcome.jsx            welcome card from Day 13
      StudentSearch.jsx      search box (controlled by props)
      StudentList.jsx        grid of StudentCards / no-results message
      StudentCard.jsx        one student, individual props, grade
      StudentDetails.jsx     full details of the first student
      Counter.jsx            useState counter
      MarksCalculator.jsx    subject marks -> total/percentage/grade
      Footer.jsx             closing note
    data/students.js         the five student records
    utils/marks.js           grade, pass/fail and percentage calculation
```

## How to run

```bash
cd student-react-app
npm install
npm run dev
```

Then open http://localhost:5173 in the browser.

Things to try:

- Type `pri` in the search box - only Priya Nair remains, "1 student
  found". Type `cse` - three students. Type `xyz` - the no-results
  message appears. Clear the box - all five students come back.
- Click Increment/Decrement/Reset on the counter.
- Enter `90`, `80`, `70` in the marks calculator - total 240 / 300,
  80.00%, grade B, Pass. Clear a field and watch the result update.

Production build and lint:

```bash
npm run build
npm run lint
```

## Output

See the [screenshots](screenshots/README.md) folder for output cards and
the run log.

## Explanation points

- **Props** are how a parent passes data down to a child. They are
  read-only for the child - `StudentCard` displays the name and marks it
  receives but never changes them.
- **State** is data a component owns and can change over time, created
  with the `useState` hook. When state changes through the setter, React
  re-renders the component so the screen matches the new data.
- Never change state directly (`count = count + 1` will not re-render);
  always use the setter, and for arrays/objects pass a new copy.
- If two components need the same data, lift the state up to their
  closest common parent and pass it down as props - that is why the
  search text lives in `App`.
- Values that can be calculated from props or state (filtered list,
  grade, percentage) should be calculated during render, not stored in
  separate state.
