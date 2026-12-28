# Day 25 - Angular Directives and Pipes

Building on Day 24: control what is rendered with directives and
format values for display with pipes, including a custom pipe and a
custom directive.

## What I built

- Structural control flow in templates: `@for` with `track` and an
  `@empty` block for the card list, `@if` for the details panel,
  and `@switch` for the grade remark on each card.
- Attribute directives: `[ngClass]` for selected/topper card
  states and `[ngStyle]` for the green top border on cards with
  90+ marks.
- A custom attribute directive `appHighlight`
  (`src/app/directives/highlight.ts`) that highlights a card while
  the mouse is over it, using `@HostListener`.
- Built-in pipes: `uppercase`, `titlecase`, `lowercase`, `date`,
  `currency` (INR), `percent`, `number` and `json`.
- A custom pipe `grade` (`src/app/pipes/grade-pipe.ts`) that turns
  marks into a label such as `A (Excellent)`, with a unit test.
- The student model gained `enrolledOn` and `courseFee` so the
  date and currency pipes have real values to format, and the page
  shows the class average (88.4) and topper (Priya Nair, 95).

## Directives

| Kind | Examples here | Purpose |
| --- | --- | --- |
| Structural | `@if`, `@for`, `@switch` | Add or remove elements from the DOM |
| Attribute | `[ngClass]`, `[ngStyle]`, `appHighlight` | Change appearance or behaviour of an element |

Modern Angular uses the built-in control flow syntax (`@if`,
`@for`, `@switch`). The older structural directives `*ngIf`,
`*ngFor` and `*ngSwitch` do the same job and still appear in many
projects; `@for` requires a `track` expression so Angular can
reuse DOM nodes efficiently when the list changes.

## Pipes

A pipe transforms a value in the template without changing the
underlying data: `{{ student().enrolledOn | date: 'dd MMM yyyy' }}`.
Pipes can take arguments after colons and can be chained. A custom
pipe is a class decorated with `@Pipe({ name: 'grade' })` that
implements `transform(value)`. Pure pipes only re-run when their
input changes, which keeps rendering fast.

## Run it

```bash
cd student-angular-app
npm install
ng serve            # http://localhost:4200
ng build
ng test --watch=false
```

Try: hover a card (highlight), search `xyz` (the `@empty`
message), and select different students to see the date, currency,
percent and json pipes in the details panel.

## Output

- `ng build` - initial bundle 213.30 kB, bundle generation complete.
- `ng test --watch=false` - 3 tests passed (app rendering and the
  grade pipe mapping 95/88/76.5/40 to A/B/C/F labels).

Output cards are in [screenshots/](screenshots/README.md).

## Explanation points

- Structural directives change the DOM structure; attribute
  directives change how an existing element looks or behaves.
- `@for` with `track student.id` lets Angular identify each row,
  so filtering the list reuses cards instead of recreating them.
- Pipes are for display formatting only - the model keeps raw
  numbers and dates, the template decides how they look.
- A custom directive packages reusable DOM behaviour (here, hover
  highlighting with `@HostListener`) that any element can opt into
  with one attribute.
