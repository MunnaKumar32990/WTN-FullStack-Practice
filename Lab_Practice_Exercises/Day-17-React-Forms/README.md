# Day 17 - Composable Components and Form Handling

## What I built

I extended the Student Management System React app with form handling,
building the page by composing small components:

1. **Student Registration form** - name, department (select), email and
   marks. Submitting a valid form adds the student to the list with a
   generated id, selects their card, and shows a "Registered
   Successfully" panel with the submitted details.
2. **Controlled components** - the registration form is fully
   controlled: all four values live in one state object and a single
   change handler updates it.
3. **Uncontrolled components using refs** - a smaller Course
   Preference form keeps its values in the DOM and reads them through
   refs only on submit, for contrast.
4. **Form validation** - name required, department must be selected,
   email required and well-formed, marks required and between 0 and
   100, with an error message under each invalid field.
5. **Display submitted student details** - after registering, the
   submitted name, department, email, marks, grade and generated id
   are shown, and the new card appears in the student list.

The reusable `FormField` component is the composition piece: it renders
the label and error message, and the actual control (input, select or
textarea) is passed in as `children`. Both forms use it for every
field, so labelling and error display stay consistent.

## Controlled form: one state object, one handler

```jsx
const [values, setValues] = useState({
  name: '', department: '', email: '', marks: '',
})

function handleChange(event) {
  const { name, value } = event.target
  setValues((previous) => ({ ...previous, [name]: value }))
}
```

Each input has a `name` attribute matching its key in the state
object, and `[name]` is a computed property, so typing in the email
box updates only `values.email`. Every input gets
`value={values.<field>}` and `onChange={handleChange}` - React is the
single source of truth for what the form contains, which is what
makes live validation possible.

## Validation approach

The rules live in `src/utils/validation.js` as a pure function:
`validateStudentForm(values)` returns an errors object with one
message per invalid field, or an empty object when the form is valid.
The component calls it on every render, so an error clears as soon as
the value is fixed.

Errors are shown per field, but only after the field has been visited
(`onBlur` marks it touched) or a submit has been attempted - the form
does not open covered in error messages. On submit, if there are
errors, all fields are marked touched so every problem is visible at
once; if the form is valid, the trimmed values are passed up to `App`
through the `onRegister` callback, the form resets, and `App` assigns
the next id and adds the student to the list state.

| Field | Rule | Message |
| --- | --- | --- |
| Name | required (after trimming) | Name is required. |
| Department | must be selected | Please select a department. |
| Email | required, then `/^[^\s@]+@[^\s@]+\.[^\s@]+$/` | Email is required. / Enter a valid email address. |
| Marks | required, numeric, 0-100 | Marks are required. / Marks must be a number. / Marks must be between 0 and 100. |

## Controlled vs uncontrolled

| | Controlled (registration) | Uncontrolled (course preference) |
| --- | --- | --- |
| Where the value lives | React state (`useState`) | The DOM input itself |
| How it is set | `value={...}` + `onChange` | `defaultValue` for the starting value only |
| How it is read | From state, any time | `ref.current.value`, usually on submit |
| Re-renders while typing | Yes, on every keystroke | No |
| Live validation / formatting | Yes | No - values are known only at submit |
| Reset | Set state back to the empty object | `formRef.current.reset()` |

I used the controlled approach for registration because validation
and the submitted-details display need the values in React. The
uncontrolled form is fine for a simple preference where the values
are only needed once, on submit.

## Composition with children

```jsx
<FormField label="Email" htmlFor="reg-email" error={errorFor('email')}>
  <input id="reg-email" name="email" type="email" ... />
</FormField>
```

`FormField` does not know or care which control it wraps - it renders
the label, then `children`, then the error if there is one. This is
composition: building a bigger UI by nesting small components rather
than configuring one large component with many props. The whole page
is composed the same way in `App.jsx` (Header, Welcome,
StudentRegistrationForm, SubmittedStudent, StudentSearch,
StudentList, StudentDetails, UncontrolledForm, Footer), and state
that more than one component needs - the students list - is owned by
`App` and passed down as props, with changes reported back up through
callbacks like `onRegister` and `onSelect`.

## How to run

```bash
cd student-react-app
npm install
npm run dev
```

Open http://localhost:5173. Other scripts: `npm run build` for the
production build and `npm run lint` for linting.

## Try it

1. Click **Register student** with the form empty - four error
   messages appear, one under each field.
2. Enter a name and department, email `kavya.example` and marks
   `150`, then submit - "Enter a valid email address." and "Marks
   must be between 0 and 100." Fixing each value clears its error as
   you type.
3. Enter Kavya Iyer, CSE, `kavya@example.com`, marks `85` and submit -
   the "Registered Successfully" panel shows id 6 with grade B, a
   sixth card appears in the list and is selected in the details
   panel, and the form is cleared.
4. In the Course Preference form, submit empty to see the ref-based
   validation focus the name field, then fill it in and save - the
   saved preference is read from the refs and displayed.

## Explanation points

- **Controlled component**: the input's value comes from React state
  and every keystroke flows through `onChange` back into state, so
  state and screen can never disagree.
- **Single handler with computed property**: `{ ...previous, [name]:
  value }` updates one field of the state object immutably - a new
  object is created, which is what triggers the re-render.
- **Touched state**: validation always runs, but errors are only
  displayed for fields the user has visited or after a submit
  attempt, which keeps the first view of the form clean.
- **Uncontrolled component**: the DOM owns the value; `defaultValue`
  seeds it and a ref reads it on submit. Less code for simple forms,
  but no live validation.
- **Composition / children**: `FormField` wraps any control passed as
  `children`, so label and error markup is written once and reused
  for inputs, selects and textareas in both forms.
- **Lifting state up**: the form does not own the students list;
  `App` does, and the form reports the new student through the
  `onRegister` callback prop. Data flows down as props, events flow
  up as callbacks.

## Screenshots

Output cards are in the [screenshots](screenshots/README.md) folder,
with the plain text run log in
[screenshots/output-log.txt](screenshots/output-log.txt).
