# Day 13 - Introduction to React and Project Setup

First React day of the Student Management System. The backend days
(Day 01 to Day 12) built the Spring Boot microservices; from today the
same system gets a React frontend, starting with project setup and a
Welcome component displaying student information.

## Exercises covered

1. Install Node.js and npm.
2. Create a React application with Vite.
3. Understand `package.json`, `src`, `public`, `App.jsx` and `main.jsx`.
4. Create a Welcome component displaying student information.

## Setup (Exercise 1 and 2)

Check Node.js and npm are installed:

```bash
node --version
npm --version
```

Create the application. The syllabus mentions Create React App, but CRA
is deprecated for new applications, so this project uses Vite:

```bash
npm create vite@latest student-react-app -- --template react
cd student-react-app
npm install
npm run dev
```

Then open http://localhost:5173 in the browser.

## Project structure (Exercise 3)

```text
student-react-app/
|-- index.html          Page shell with <div id="root">; loads /src/main.jsx
|-- package.json        Project name, scripts and dependencies
|-- package-lock.json   Exact installed dependency versions
|-- vite.config.js      Vite configuration (React plugin)
|-- public/             Static files served as-is (favicon)
|-- src/
|   |-- main.jsx        Entry point: renders <App /> into #root
|   |-- App.jsx         Root component of the application
|   |-- App.css         Styles for App and the Welcome card
|   |-- index.css       Global styles and theme variables
|   |-- components/
|       |-- Welcome.jsx Welcome component with student information
|-- .gitignore          node_modules/ and dist/ are not committed
```

What each part does:

- `package.json` - lists the scripts (`dev`, `build`, `preview`,
  `lint`) and the dependencies: `react` and `react-dom` at runtime,
  `vite` and `@vitejs/plugin-react` for development and building.
- `src/` - all the application source code that Vite processes and
  bundles.
- `public/` - static assets copied to the output unchanged and served
  from the root path, for example `/favicon.svg`.
- `src/main.jsx` - the entry point. It imports the global CSS and the
  `App` component, and renders it into the `#root` div from
  `index.html` using `createRoot`, wrapped in `StrictMode`.
- `src/App.jsx` - the root component. Everything visible on the page
  is rendered from here, directly or through child components.

## Welcome component (Exercise 4)

`src/components/Welcome.jsx` is a function component that holds the
student details in a plain object and renders them as a card: student
name, department, university, programme and focus area. `App.jsx`
imports it and renders `<Welcome />` below the page heading, which is
the basic pattern of composing a page from components.

## Run instructions

```bash
cd student-react-app
npm install
npm run dev        # development server at http://localhost:5173
npm run build      # production build into dist/
npm run preview    # preview the production build
npm run lint       # lint the source files
```

## Expected output

The page shows the heading "Student Management System", followed by
the welcome card: "Welcome, Munna Kumar" with department (Computer
Science and Engineering (Honors)), university (KL University),
programme (B.Tech, graduating 2027) and focus area. Output evidence is
in the [screenshots](screenshots/README.md) folder.

## Explanation points

- **Single-page application:** React builds one HTML page; JavaScript
  renders and updates the UI in the browser without full page reloads.
- **Component:** a reusable function that returns JSX describing a
  piece of UI. The page is a tree of components - `App` at the root,
  `Welcome` inside it.
- **JSX:** HTML-like syntax inside JavaScript. It is compiled to
  JavaScript function calls; expressions go inside `{ }`, and `class`
  becomes `className`.
- **Entry point:** `index.html` loads `src/main.jsx`, which mounts
  `App` into `#root`. That is where the component tree starts.
- **Vite:** the development server and build tool. It serves modules
  directly during development with hot module replacement (HMR), so
  edits appear in the browser without a manual refresh, and bundles
  everything into `dist/` for production with `npm run build`.
- **npm:** installs the dependencies listed in `package.json` into
  `node_modules/` and runs the project scripts. `node_modules/` and
  `dist/` are generated folders, so they stay out of Git.
