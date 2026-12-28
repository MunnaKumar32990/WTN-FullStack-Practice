# Day 24 - Angular Components and Data Binding

Building on the Day 23 application: split the page into components
and use every form of data binding - interpolation, property
binding, event binding and two-way binding.

## What I built

- Components under `src/app/components/`: `Header`, `Footer`,
  `StudentList`, `StudentCard` and `StudentDetails`, each a
  standalone component with its own selector, template and styles.
- `src/app/models/student.ts` - the `Student` interface, the five
  student records used since the React days, and a `gradeFor()`
  helper.
- A search box that filters the cards by name or department as I
  type, a Clear button, and a details panel that follows the
  selected student.

## Data binding used

| Type | Syntax | Where |
| --- | --- | --- |
| Interpolation | `{{ student().name }}` | Card and details text |
| Property binding | `[student]="student"`, `[disabled]`, `[style.width]`, `[attr.aria-label]` | Passing data into cards, marks bar, search input |
| Event binding | `(click)="clearSearch()"`, `(view)="onView($event)"` | Buttons and card selection |
| Two-way binding | `[(ngModel)]="searchText"` | Search box (needs `FormsModule`) |
| Class binding | `[class.selected]="selected()"`, `[class]="gradeClass()"` | Highlighted card, grade colours |

## How it fits together

- `App` owns the student records, the search text and the selected
  student. It passes data down to `StudentList` and
  `StudentDetails` through inputs.
- `StudentList` repeats one `StudentCard` per student with
  `@for (student of students(); track student.id)`.
- Clicking **View details** on a card emits the student up to
  `App`, which updates the selected student; the details panel and
  the card highlight re-render automatically.
- `searchText` is a plain field bound with `[(ngModel)]`; the
  filtered list is computed from it on every change detection
  cycle, so the count and cards update while typing.

## Run it

```bash
cd student-angular-app
npm install
ng serve            # http://localhost:4200
ng build            # production build into dist/
ng test --watch=false
```

Try: search `pri` (only Priya Nair, count 1), search `cse`
(3 students), clear the search, and click **View details** on
different cards to watch the details panel and highlight move.

## Output

- `ng build` - initial bundle 176.63 kB, bundle generation complete.
- `ng test --watch=false` - 2 tests passed (app creation, title and
  student list rendering).
- `ng serve` - page served at http://localhost:4200 with title
  "Student Management System".

Output cards are in [screenshots/](screenshots/README.md).

## Explanation points

- A component is a class plus template plus styles; the selector is
  the custom tag other templates use, for example
  `<app-student-card>`.
- Interpolation displays component data as text; property binding
  sets a DOM property or component input from an expression; event
  binding runs code when the user does something; two-way binding
  with `[(ngModel)]` keeps an input and a field in sync both ways.
- Data flows down through inputs and events flow up through
  outputs, which keeps each component reusable and easy to test.
- Standalone components list what they use in `imports`
  (`FormsModule` for `ngModel`, child components for their tags);
  there is no NgModule to update.
