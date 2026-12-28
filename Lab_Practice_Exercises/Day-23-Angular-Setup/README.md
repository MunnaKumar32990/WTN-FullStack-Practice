# Day 23 - Angular Overview and Angular CLI

First Angular day: install the Angular CLI, create the Student
Management application, understand the generated project structure,
run it with the development server, and change the title and welcome
page.

## What I built

- `student-angular-app/` - an Angular application generated with the
  Angular CLI (standalone components, CSS styles, no routing yet -
  routing comes in a later day).
- The root component shows the title **Student Management System**
  and a welcome card with my student information (name, department,
  university, programme, focus area).
- The browser tab title in `src/index.html` is also
  "Student Management System".

Versions used: Angular CLI 22.3.2, Angular 22.3.4, Node.js 24.22.1,
npm 10.9.4, TypeScript ~6.0.2.

## Commands used

Install the CLI globally (once):

```bash
npm install -g @angular/cli
ng version
```

Create the application:

```bash
ng new student-angular-app --standalone --routing=false --style=css --package-manager=npm
cd student-angular-app
```

Run, build and test:

```bash
ng serve            # development server at http://localhost:4200
ng build            # production build into dist/
ng test             # unit tests (Vitest)
```

The same commands are available through npm scripts: `npm start`,
`npm run build`, `npm test`.

### Useful CLI commands

| Command | What it does |
| --- | --- |
| `ng new <name>` | Create a new Angular application |
| `ng serve` | Build in memory and serve with live reload (port 4200) |
| `ng build` | Compile the app into `dist/` for deployment |
| `ng generate component <name>` | Scaffold a component (`ng g c <name>`) |
| `ng generate service <name>` | Scaffold a service (`ng g s <name>`) |
| `ng test` | Run unit tests |
| `ng version` | Show CLI, Angular, Node and package versions |
| `ng help` | List all commands and options |

## Project structure

```text
student-angular-app/
├── angular.json          # workspace and build configuration
├── package.json          # dependencies and npm scripts
├── tsconfig.json         # base TypeScript configuration
├── tsconfig.app.json     # TypeScript config for the application
├── tsconfig.spec.json    # TypeScript config for unit tests
├── public/
│   └── favicon.svg       # static files copied to the output as-is
└── src/
    ├── index.html        # host page, contains <app-root>
    ├── main.ts           # entry point, bootstraps the root component
    ├── styles.css        # global styles for the whole application
    └── app/
        ├── app.ts        # root component class (title, student info)
        ├── app.html      # root component template
        ├── app.css       # styles scoped to the root component
        ├── app.config.ts # application-wide providers
        └── app.spec.ts   # unit tests for the root component
```

File by file:

- `angular.json` tells the CLI how to build, serve and test the app
  (entry files, output path, budgets, configurations).
- `package.json` lists the Angular packages (`@angular/core`,
  `@angular/common`, `@angular/forms`, `@angular/router`, RxJS) and
  the dev tools (CLI, compiler, Vitest, TypeScript).
- `src/index.html` is the single page the browser loads. Angular
  renders the application inside the `<app-root>` element.
- `src/main.ts` is the entry point. `bootstrapApplication(App,
  appConfig)` starts the standalone root component - there is no
  `AppModule` in a standalone application.
- `src/app/app.config.ts` holds application-wide providers (things
  like the router or HTTP client are registered here later).
- `src/styles.css` is global CSS; `src/app/app.css` only applies to
  the root component template.
- `public/` holds static assets that are copied to the build output
  unchanged.

## The root component

A component is a TypeScript class with the `@Component` decorator:

```ts
@Component({
  imports: [],
  selector: 'app-root',
  styleUrl: './app.css',
  templateUrl: './app.html',
})
export class App {
  protected readonly title = signal('Student Management System');
  protected readonly studentName = 'Munna Kumar';
  // ...
}
```

- `selector: 'app-root'` is the custom HTML tag used in
  `index.html`.
- `templateUrl` points to the HTML template, `styleUrl` to the
  component's own stylesheet.
- `imports` lists other components/directives this standalone
  component uses in its template (empty for now).
- The template reads class fields with interpolation:
  `<h1>{{ title() }}</h1>` and `Welcome, {{ studentName }}`.
  `title` is a signal, so it is called like a function to read its
  current value.
- Because the component is standalone, it does not need to be
  declared in an NgModule; it is bootstrapped directly in `main.ts`.

## Angular compared with React

| Aspect | Angular | React |
| --- | --- | --- |
| Type | Full framework | UI library |
| Language | TypeScript by default | JavaScript or TypeScript |
| Template | HTML files with Angular syntax | JSX inside JavaScript |
| Built in | Router, forms, HTTP client, DI | Added through extra packages |
| Structure | Opinionated, CLI-generated | Flexible, project decides |
| State | Signals / RxJS observables | useState / useReducer hooks |

## Output

- `ng version` reports Angular CLI 22.3.2 and Angular 22.3.4.
- `ng build` compiles the application: initial bundle
  `main-GZWKSPNO.js` 98.25 kB (29.56 kB estimated transfer).
- `ng test --watch=false` runs the generated spec: 2 tests passed
  (app is created, title renders in the `h1`).
- `ng serve` serves the app at http://localhost:4200; the page title
  is "Student Management System" and the welcome card shows my name,
  department, university, programme and focus area.

Output cards are in [screenshots/](screenshots/README.md).

## Explanation points

- The Angular CLI scaffolds the project, generates code, serves it
  during development and builds it for production, so every Angular
  project has the same familiar structure.
- Angular is a component-based framework: the screen is built from
  components, each combining a class (logic and data), a template
  (HTML) and styles (CSS).
- A standalone component declares its own dependencies in `imports`
  and is bootstrapped directly, without an NgModule.
- `ng serve` rebuilds and reloads the browser automatically when a
  source file changes; `ng build` produces optimised static files
  in `dist/` that any web server can host.
- TypeScript is compiled to JavaScript during the build, so type
  errors in templates and classes are caught before the app runs.
