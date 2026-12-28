# Day 19 - Context API and React Router

React frontend for the Student Management System, continued from
Day 18. Until today the app was a single page. Today's exercises
give it **multiple pages with their own URLs** using React
Router, and share the **logged-in user** with every page using
the Context API.

## Exercises

1. **Install react-router-dom** - added with
   `npm install react-router-dom` (v7). `BrowserRouter` wraps
   the app in `src/main.jsx` and connects it to the browser URL
   and history.
2. **Routes** - `src/App.jsx` declares the route table: Home
   (`/`), Students (`/students`), Courses (`/courses`), About
   (`/about`), Login (`/login`) and a `*` catch-all NotFound
   page. All pages sit inside a `Layout` parent route, so the
   header and footer render on every page and the matched page
   appears in the layout's `<Outlet />`. Routes are flat today;
   nested and dynamic routes (`/students/:id`) are the next
   exercise.
3. **Navigation links** - the header uses `NavLink` for Home,
   Students, Courses and About. `NavLink` knows whether its
   route is active, so the current page is highlighted; the
   `end` prop stops Home (`/`) matching every route.
4. **Auth context** - `src/context/AuthContext.jsx` provides
   `{ user, isLoggedIn, login, logout }` to the whole app, and
   any component reads it with the `useAuth()` hook
   (`src/context/useAuth.js`). The login form takes any name and
   email plus a role (`student` or `admin`). It is a front-end
   demo: no password is asked for or stored, and nothing is
   sent to a server. The user is saved in `localStorage` so a
   refresh keeps the session; a real app would verify
   credentials on the backend and store a token instead.
5. **Protected routes** - the Students page is wrapped in
   `ProtectedRoute` (`src/components/ProtectedRoute.jsx`).
   Guests are redirected to `/login` with the page they wanted
   kept in navigation state, and after logging in they are
   sent back to that page.

## How the pieces fit

```text
main.jsx
└── BrowserRouter
    └── AuthProvider              (Context: user, login, logout)
        └── App                   (Routes)
            └── Layout            (Header + Outlet + Footer)
                ├── /             HomePage
                ├── /students     ProtectedRoute -> StudentsPage
                ├── /courses      CoursesPage
                ├── /about        AboutPage
                ├── /login        LoginPage
                └── *             NotFoundPage
```

The Students page keeps the search, card list, details panel
and topper summary from the earlier exercises, now on its own
route. The Courses page renders six course cards from
`src/data/courses.js`. The header shows the logged-in user's
name and role with a Logout button, or a Login link for guests.

## Context instead of prop drilling

Without context, `App` would pass `user`, `login` and `logout`
down through `Layout` and `Header` to every page that needs
them, even though the components in between do not use them.
That is prop drilling. With context, `AuthProvider` holds the
value once near the root and any component below it calls
`useAuth()` to read it directly:

```jsx
const { user, isLoggedIn, logout } = useAuth()
```

Context suits data many components need at different depths -
the current user, a theme, a language. It does not replace
props for ordinary parent-to-child data, and every consumer
re-renders when the context value changes, so it is not a
general state store for fast-changing data.

## Protected route flow

1. A guest opens `/students` (or clicks Students).
2. `ProtectedRoute` sees `isLoggedIn` is false and renders
   `<Navigate to="/login" replace state={{ from: location }} />`.
3. The login form validates name, email and role
   (`src/utils/auth.js`), then calls `login(form)`, which puts
   the user into context and `localStorage`.
4. `LoginPage` navigates with `replace` to
   `location.state.from` - back to `/students` - or to
   `/students` by default.
5. `ProtectedRoute` now sees a user and renders the page.
   Logout clears the context and storage and returns Home, so
   `/students` is guarded again.

`replace` keeps the login and guarded URLs out of the history
stack, so the Back button does not bounce the user into the
guard or back to the login form.

## Link vs NavLink vs navigate

| | Use it for |
| --- | --- |
| `Link` | A plain link to another route, e.g. Login in the header |
| `NavLink` | Navigation menus - it reports `isActive` for styling the current page |
| `useNavigate` | Moving after an action, e.g. after login or logout |
| `Navigate` | Redirecting while rendering, e.g. the protected-route guard |

All four change the URL and the rendered page without a full
page reload, which is what makes this a single-page
application. The Vite dev server serves `index.html` for
every route, so refreshing on `/students` still loads the app
and React Router picks the page from the URL.

## Run it

```bash
cd student-react-app
npm install
npm run dev
```

Open http://localhost:5173 and try:

1. Click through Home, Courses and About - the URL and the
   highlighted nav link change, the page does not reload.
2. Click **Students** as a guest - you are redirected to Login.
3. Submit the login form empty, then with a bad email, to see
   the validation messages. Then log in as
   `Munna Kumar / munna@example.com / admin` - you land back on
   the Students page, and the header shows your name and role.
4. Refresh the page - you stay logged in (localStorage).
5. Search `pri` on the Students page, open a card's details.
6. Click **Logout**, then open `/students` again - the guard
   sends you back to Login.
7. Open a made-up address such as `/xyz` - the NotFound page
   shows inside the same layout.

## Explanation points

- **Single-page application:** one HTML page; React Router
  swaps components as the URL changes instead of the server
  sending a new page each time.
- **BrowserRouter** uses the real URL and the History API, so
  Back/Forward and refresh work as users expect.
- **Layout route + Outlet:** shared chrome (header, footer)
  renders once; the child route renders into the outlet.
- **Index route:** the child with `index` instead of a path
  matches the parent's path exactly - that is Home at `/`.
- **Context:** `createContext`, a `Provider` holding the value,
  and `useContext` (here wrapped as `useAuth`) to consume it.
  It solves prop drilling for app-wide data like the user.
- **Protected route:** a wrapper component that checks auth
  from context and either renders the page or redirects with
  `Navigate`, remembering the intended destination in
  navigation state.
- **Demo auth limits:** hiding a page in the frontend is not
  security. Real protection happens on the backend - the API
  must reject unauthenticated requests, as with Spring
  Security and JWT in the backend exercises.

Output cards are in [screenshots/](screenshots/README.md).
