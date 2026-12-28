# Day 28 - Angular Services and Dependency Injection

Building on Day 27: move the student data out of the component
into a service, and let Angular's dependency injection supply
shared service instances to whoever needs them.

## What I built

- `StudentService` (`src/app/services/student-service.ts`) -
  `@Injectable({ providedIn: 'root' })`, owns the student list in
  a `BehaviorSubject`, exposes it as the `students$` observable,
  and provides `addStudent`, `removeStudent`, `restore` and
  `search` methods.
- `Logger` service - collects timestamped entries in a signal and
  mirrors them to the console; shown in a Logger panel on the page.
- `App` no longer holds the raw data. It injects both services,
  subscribes to `students$`, and unsubscribes in `ngOnDestroy`.
  Add/Delete/Restore buttons now call the service; the screen
  updates because the service emits a new list.
- Unit tests for the service: initial 5 students, search
  (`pri` -> Priya Nair, `cse` -> 3), add (id 6), remove, restore.

## Dependency injection

- A service is a plain class marked `@Injectable`. With
  `providedIn: 'root'` Angular creates **one shared instance**
  (singleton) for the whole application and hands it to any
  component or service that asks - `StudentService` itself
  injects `Logger` the same way.
- Two injection styles are shown: the modern `inject()` function
  (`private studentService = inject(StudentService)`) and classic
  constructor injection (`constructor(protected logger: Logger)`).
- Components never call `new StudentService()`. Because the
  dependency is supplied from outside, tests can provide a fake
  with `TestBed` providers.

## Why a BehaviorSubject

`BehaviorSubject` always holds the current list and immediately
gives it to new subscribers, then emits again on every change.
That fits "current application state" better than a plain
`Subject`, which only forwards future values. The service keeps
the subject private and exposes `students$` as an `Observable`,
so components can listen but cannot push values themselves.

## Run it

```bash
cd student-angular-app
npm install
ng serve            # http://localhost:4200
ng build
ng test --watch=false
```

Try: **Add Kavya via service** (sixth card plus a log entry),
delete a card, **Restore list**, and watch the Logger panel record
each service operation.

## Output

- `ng build` - initial bundle 230.49 kB, bundle generation complete.
- `ng test --watch=false` - 6 tests passed, including the service
  CRUD/search tests.

Output cards are in [screenshots/](screenshots/README.md).

## Explanation points

- Services hold data and business logic; components hold screen
  state and user interaction. That separation is what makes both
  sides reusable and testable.
- Dependency injection means a class declares what it needs and
  Angular provides it, instead of the class constructing its own
  collaborators.
- `providedIn: 'root'` gives a tree-shakable singleton: one
  instance, shared everywhere, removed from the bundle if unused.
- Subscriptions must be cleaned up (`ngOnDestroy`) unless the
  template uses the `async` pipe, which unsubscribes for you.
