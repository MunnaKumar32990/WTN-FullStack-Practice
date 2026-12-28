# Day 30 - Angular Forms

Building on Day 29: the student registration form built both
ways Angular offers - template-driven and reactive - with
validation and error messages. Both forms are on the `/register`
page and add the student through `StudentService` from Day 28.

## What I built

- **Template-driven form**: `[(ngModel)]` fields inside
  `#templateForm="ngForm"`, HTML validation attributes
  (`required`, `minlength`, `pattern`, `min`/`max`), per-field
  error messages shown after the field is touched, submit
  disabled while the form is invalid, and a reset button.
- **Reactive form**: a `FormGroup` built with `FormBuilder` in
  the component class, `Validators.required`,
  `Validators.minLength(3)`, an email pattern validator, and a
  custom `marksRange` validator
  (`src/app/validators/student-validators.ts`) that rejects
  non-numeric marks and values outside 0-100. Submitting an
  invalid form marks every field touched so all errors show.
  The live form status and value are displayed under the form.
- A "Registered successfully" panel showing the submitted
  student with the id assigned by the service.
- Unit tests for the custom validator: 0, 85, 100 and blank pass;
  150, -1 and `abc` fail with the expected error objects.

## Template-driven vs reactive

| Aspect | Template-driven | Reactive |
| --- | --- | --- |
| Form model | Created by directives in the template | Created explicitly in the class |
| Binding | `[(ngModel)]` two-way | `formControlName` one-way from model |
| Validation | HTML attributes + directives | Validator functions in code |
| Testing | Needs the rendered template | Model can be tested without DOM |
| Best for | Simple forms | Complex, dynamic, validated forms |

Both use the same underlying `FormControl`/`FormGroup` machinery
and the same control states: `valid`/`invalid`, `touched`,
`dirty` and `pristine`, which is what the error messages key off.

## Run it

```bash
cd student-angular-app
npm install
ng serve            # http://localhost:4200/register
ng build
ng test --watch=false
```

Try: submit each form empty, use email `kavya.example` and marks
`150` to see the messages, then register Kavya Iyer / CSE /
kavya@example.com / 85 and check the success panel.

## Output

- `ng build` - initial bundle 384.78 kB, bundle generation complete.
- `ng test --watch=false` - 11 tests passed, including the custom
  validator tests.

Output cards are in [screenshots/](screenshots/README.md).

## Explanation points

- Template-driven forms suit simple cases; reactive forms keep
  the model in code, which scales better and is easier to unit
  test.
- A custom validator is just a function that returns `null` when
  valid or an error object like `{ marksRange: { actual: 150 } }`
  when not; templates turn those keys into messages.
- Showing errors only after `touched` (or after a submit attempt
  with `markAllAsTouched`) avoids scolding the user before they
  have typed anything.
- Client-side validation improves the experience but never
  replaces server-side validation - the backend still validates
  and returns 400/409, as the Day 29 page displays.
