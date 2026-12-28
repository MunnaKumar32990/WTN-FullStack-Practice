# Day 26 - Nested Components and Component Communication

Building on Day 25: how nested components talk to each other -
data down with `@Input`, events up with `@Output`, siblings
through their parent, content projection with `ng-content`, and
`@ViewChild` for reaching a template element.

## What I built

- `StudentCard` receives `@Input() student` and
  `@Input() selected`, and emits `@Output() view` and
  `@Output() remove` events from its buttons.
- `StudentList` is a middle layer: inputs in, card events
  forwarded up unchanged.
- `App` (the parent) owns the student list and the selected
  student as signals. Its `onView` and `onRemove` handlers update
  that state, so the list, the details panel and the class summary
  all stay in sync. Deleting the selected student moves the
  details to the next student; **Restore list** brings all five
  back.
- `Panel` is a reusable shell component. The parent projects its
  own markup inside it with `<ng-content />` - used for the class
  summary and the selected-student sections.
- `@ViewChild('searchBox')` gives `App` a reference to the search
  input so the **Focus search** button can focus it directly.

## Communication patterns

| Pattern | Direction | Example here |
| --- | --- | --- |
| `@Input` | Parent to child | `[student]="student"` into each card |
| `@Output` + `EventEmitter` | Child to parent | `(view)="onView($event)"`, `(remove)` |
| Shared parent state | Sibling to sibling | Card selection updates the details panel |
| `ng-content` | Parent markup into child shell | `app-panel` sections |
| `@ViewChild` | Parent to template element | Focusing the search input |

Modern Angular also offers signal inputs and outputs
(`input()`, `output()`, used on Days 24-25); the decorator forms
here are the classic syntax and behave the same way.

## Run it

```bash
cd student-angular-app
npm install
ng serve            # http://localhost:4200
ng build
ng test --watch=false
```

Try: click **View details** on Priya Nair (details and message
update), **Delete** her card (list, average and topper update),
**Restore list**, then **Focus search** from elsewhere on the page.

## Output

- `ng build` - initial bundle 224.69 kB, bundle generation complete.
- `ng test --watch=false` - 3 tests passed.

Output cards are in [screenshots/](screenshots/README.md).

## Explanation points

- Inputs are read-only for the child: it displays what the parent
  passes and asks for changes by emitting events, instead of
  mutating the parent's data.
- Siblings do not talk directly; the parent holds the shared
  state and passes it down, which is the single source of truth.
- Content projection lets a shell component own the frame (title,
  card styling) while callers own the content.
- `ViewChild` is for the few cases that need the actual DOM
  element, like focusing an input; normal data flow should stay
  with inputs and outputs.
