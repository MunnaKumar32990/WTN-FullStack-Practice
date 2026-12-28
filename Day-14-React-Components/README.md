# Day 14 - React Components and JSX

Today I broke the Student Management System page from Day 13 into
small, reusable components and displayed five student records using
component composition. The app lives in
[`student-react-app/`](student-react-app/) and continues from the Vite
project set up on Day 13.

## Exercises covered

1. Created `Header`, `Footer`, `StudentList` and `StudentDetails`
   components.
2. Displayed all the components inside `App.jsx`.
3. Created a reusable `StudentCard` component.
4. Displayed 5 student records using component composition.

## Component tree

```text
App (src/App.jsx)
├── Header           page title and topic
├── Welcome          student information card (from Day 13)
├── StudentList      heading + grid of cards
│   └── StudentCard  one card per student (x5, via map)
├── StudentDetails   full details of the first student
└── Footer           closing note
```

| Component | File | What it renders |
| --- | --- | --- |
| `Header` | `src/components/Header.jsx` | "Student Management System" title and the day's topic |
| `Welcome` | `src/components/Welcome.jsx` | Welcome card with my student information (Day 13) |
| `StudentList` | `src/components/StudentList.jsx` | "Students (5)" heading and the card grid |
| `StudentCard` | `src/components/StudentCard.jsx` | One student's name, department, email and marks |
| `StudentDetails` | `src/components/StudentDetails.jsx` | Full details panel for one student |
| `Footer` | `src/components/Footer.jsx` | Closing note |

The five records are kept in
[`src/data/students.js`](student-react-app/src/data/students.js) -
`id`, `name`, `department`, `email` and `marks`, the same fields as
the backend `Student` entity. The first two records match the
students seeded in the backend services.

## How composition works here

`App.jsx` does not contain page markup of its own; it composes the
page out of components:

```jsx
function App() {
  return (
    <main className="app">
      <Header />
      <Welcome />
      <StudentList students={students} />
      <StudentDetails student={students[0]} />
      <Footer />
    </main>
  )
}
```

`StudentList` turns the records into cards with `map()`. Each card
receives its student as a prop, and `key` gives React a stable
identity for every item in the list:

```jsx
{students.map((student) => (
  <StudentCard key={student.id} student={student} />
))}
```

Because `StudentCard` is written once and reused, adding a sixth
student is just one more record in `students.js` - no new markup.

## JSX rules I followed

- **One root element** per component return (here a semantic element
  like `<header>`, `<section>` or `<article>`; a fragment `<>...</>`
  works when no wrapper element is wanted).
- **`className`, not `class`** - JSX attributes use the DOM property
  names, so `className="student-card"`, and camelCase for others
  such as `onClick`.
- **Expressions in curly braces** - `{student.name}` and
  `{students.length}` insert JavaScript values into the markup.
- **Every tag closes** - components and empty elements are
  self-closing: `<Header />`, `<StudentCard ... />`.
- **Component names start with a capital letter** - `<StudentCard />`
  is a component, while `<article>` is a plain HTML element. React
  uses the capital letter to tell them apart.
- **`key` on list items** - items rendered from `map()` need a stable
  unique key (the student `id`) so React can update the list
  efficiently.

## Run it

```bash
cd student-react-app
npm install
npm run dev
```

Open http://localhost:5173. You should see the header, the Welcome
card, five student cards in a grid, the Student Details panel for
the first student, and the footer. `npm run build` creates the
production bundle in `dist/`, and `npm run lint` checks the code.

## Output

Screenshots of the run are in [`screenshots/`](screenshots/): the
component tree output, the five student cards, the details panel,
and the dev server / production build results.

## Explanation points

- A **component** is a JavaScript function that returns JSX. Splitting
  a page into components keeps each piece small, named by what it
  shows, and reusable.
- **JSX** is syntax that looks like HTML inside JavaScript. Vite
  compiles it to plain JavaScript function calls; the browser never
  sees JSX.
- **Composition** means building bigger UI from smaller components:
  `App` composes sections, `StudentList` composes `StudentCard`s.
  This is preferred over inheritance in React.
- **Props** pass data down from parent to child (`students` into
  `StudentList`, one `student` into each `StudentCard`). Props are
  read-only for the child.
- Rendering a list with **`map()` + `key`** is the standard React
  pattern; the key must be stable and unique among siblings, so a
  record id is better than the array index.
