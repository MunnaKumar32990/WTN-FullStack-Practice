# Day 31 - Angular Material and Angular Evaluation

Final Angular day: add Angular Material for a polished UI and
bring the whole Angular section together in one application.

## What I built

- Installed `@angular/material`, `@angular/cdk` and
  `@angular/animations` (Material 22.3.5), applied the
  `azure-blue` prebuilt theme in `src/styles.css`, and registered
  `provideAnimationsAsync()` in `app.config.ts`.
- `MatToolbar` navigation shell and `MatCard` home page.
- A Material students page at `/material`:
  `MatTable` with `MatSort` (id, name, department, email, marks),
  `MatPaginator`, a `MatFormField`/`MatInput` text filter and a
  `MatSelect` department filter, all over the Day 28
  `StudentService` data.
- Delete asks first through a `MatDialog` confirmation and
  reports the result with `MatSnackBar`; Restore does the same.
- Everything from the earlier Angular days is still in the app:
  components and binding, directives and pipes, communication,
  lifecycle demo, services, routing with a guard, REST pages and
  both form styles.

## Angular evaluation checklist

| Topic | Day | Where to see it |
| --- | --- | --- |
| CLI, project structure, standalone components | 23 | Whole app, `main.ts`, `app.config.ts` |
| Components and data binding | 24 | Header/Footer/List/Card/Details, search |
| Directives and pipes | 25 | `@if/@for/@switch`, `appHighlight`, grade pipe |
| Component communication | 26 | `@Input/@Output`, `ng-content`, `ViewChild` |
| Lifecycle methods | 27 | Lifecycle demo hook log and timer cleanup |
| Services and dependency injection | 28 | `StudentService`, `Logger`, `inject()` |
| Routing and REST integration | 29 | Routes, auth guard, `StudentApi` HttpClient |
| Forms and validation | 30 | `/register` template-driven + reactive |
| Angular Material | 31 | `/material` table, dialog, snack-bar |

## Run it

```bash
cd student-angular-app
npm install
ng serve            # http://localhost:4200
ng build
ng test --watch=false
```

Try: open **Material**, filter by `priya`, filter department
`CSE`, sort by Marks, delete a student (dialog, then snack-bar),
and **Restore list**. The Students page still needs the backend
gateway running, as described on Day 29.

## Output

- `ng build` - initial bundle 829.09 kB. This exceeds the default
  500 kB warning budget because of Material; it is a warning only
  and the build succeeds. Lazy-loading the Material route would
  be the first optimisation in a production app.
- `ng test --watch=false` - 11 tests passed.
- `ng serve` - `/`, `/material`, `/register` and `/students` all
  serve the application shell (200).

Output cards are in [screenshots/](screenshots/README.md).

## Explanation points

- Angular Material is a component library implementing Material
  Design: toolbar, cards, tables, form fields, dialogs and
  snack-bars with consistent theming, accessibility and keyboard
  support built in.
- `MatTableDataSource` connects the table to sorting, pagination
  and filtering; a custom `filterPredicate` combines the text and
  department filters here.
- Dialogs and snack-bars are services (`MatDialog`,
  `MatSnackBar`) injected like any other service; the dialog
  returns an observable of the user's choice.
- The theme is a single CSS import, so the whole application
  changes appearance in one place.
- Across the Angular section the pattern stayed the same:
  components for the screen, services for data and logic, the
  router for navigation, and forms with validation for input -
  the same Student Management System as the backend and React
  sections, now ready to connect end to end in the capstone.
