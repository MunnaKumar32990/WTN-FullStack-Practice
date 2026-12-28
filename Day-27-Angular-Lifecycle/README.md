# Day 27 - Angular Lifecycle Methods

Building on Day 26: a demo component that logs every lifecycle
hook on screen, so the order and timing of each hook is visible
instead of memorised.

## What I built

- `LifecycleDemo` component implementing `OnChanges`, `OnInit`,
  `DoCheck`, `AfterContentInit`, `AfterContentChecked`,
  `AfterViewInit`, `AfterViewChecked` and `OnDestroy`, with an
  on-screen hook log.
- Parent controls: a message input and a count input bound into
  the demo, plus a Show/Hide toggle that creates and destroys it.
- A one-second timer started in `ngOnInit` and cleared in
  `ngOnDestroy`; destroying the demo reports back to the parent
  through an output event.
- Projected content (`ng-content`) so the content hooks have
  something real to report on.

## Hook order and purpose

| Hook | When it runs | Typical use |
| --- | --- | --- |
| `constructor` | Component instance created, inputs not set | Inject dependencies, simple setup |
| `ngOnChanges` | Before init and whenever an input changes | React to new input values |
| `ngOnInit` | Once, after first inputs are set | Load data, start timers/subscriptions |
| `ngDoCheck` | Every change detection cycle | Custom change detection (use sparingly) |
| `ngAfterContentInit` | Projected content initialised | Work with `ng-content` children |
| `ngAfterContentChecked` | After projected content is checked | Rarely needed |
| `ngAfterViewInit` | Own view and child views ready | Access view children / DOM |
| `ngAfterViewChecked` | After own view is checked | Rarely needed |
| `ngOnDestroy` | Just before removal | Clear timers, unsubscribe, cleanup |

`ngDoCheck` and the `Checked` hooks run very frequently, so the
demo counts `ngDoCheck` calls and logs the `Checked` hooks only
once - putting heavy work or logging in them would slow the app
and flood the console. Changing a bound value inside
`ngAfterViewChecked` also causes the well-known
"ExpressionChangedAfterItHasBeenChecked" error, which is why those
hooks are kept read-only here.

## Run it

```bash
cd student-angular-app
npm install
ng serve            # http://localhost:4200
ng build
ng test --watch=false
```

Try: read the initial log top to bottom, edit the message input,
click **Increment count input** (new `ngOnChanges` entries), watch
the timer and `ngDoCheck` counter, then **Hide (destroy)** and
**Show (create)** to see cleanup and a fresh lifecycle.

## Output

- `ng build` - initial bundle 228.06 kB, bundle generation complete.
- `ng test --watch=false` - 4 tests passed, including a lifecycle
  test that starts the timer, destroys the component and checks
  the cleanup message.

Output cards are in [screenshots/](screenshots/README.md).

## Explanation points

- `ngOnInit` is the right place for initialisation that needs
  input values; the constructor should stay light and mainly
  receive injected dependencies.
- `ngOnChanges` receives a `SimpleChanges` object with previous
  and current values for each changed input.
- Anything started in `ngOnInit` (timers, subscriptions, listeners)
  must be stopped in `ngOnDestroy`, or it leaks after the
  component is removed.
- Content hooks deal with projected content, view hooks with the
  component's own template - content is ready before the view.
