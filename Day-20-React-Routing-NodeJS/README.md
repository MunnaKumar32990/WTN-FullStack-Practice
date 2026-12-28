# Day 20 - Routing Transitions and NodeJS

React frontend for the Student Management System, continued
from Day 19, plus a first NodeJS server. Day 19 gave the app
flat routes; today the Students and Courses sections become
**nested routes** with **dynamic detail pages**, page changes
get a **transition animation**, and a small **Node HTTP
server** serves the same records as JSON.

## Exercises

1. **Nested routing** - the Students and Courses sections are
   parent routes with their own layout components
   (`StudentsLayout`, `CoursesLayout`) and child routes
   rendering into their `<Outlet />`. The index child is the
   list page, so `/students` shows the list inside the Students
   frame (heading, sub-navigation) and `/students/3` shows the
   detail page inside the same frame. `StudentsLayout` owns the
   student data through `useStudents` and shares it with the
   nested pages through the Outlet context
   (`useOutletContext()`), so every nested page works on the
   same records. The whole Students branch stays behind the
   protected route from Day 19.
2. **Dynamic routing** - `students/:id` and `courses/:courseId`
   match any value in that URL segment. The detail pages read
   it with `useParams()` (always a string) and look the record
   up with `findStudentById` / `findCourseById`. Each student
   card and course card now links to its detail URL, so details
   can be bookmarked, refreshed and shared. An unknown or
   non-numeric id (`/students/9999`, `/students/abc`) shows a
   "Student not found" page with a way back instead of a blank
   screen. `/students/new` reuses the Day 17 registration form
   on its own nested route; it is declared before `:id` so
   "new" is not mistaken for a student id, and a valid submit
   navigates straight to the new student's detail page.
   Breadcrumbs (Home / Students / Priya Nair) and back links
   show where each page sits in the hierarchy.
3. **Route transitions** - `Layout` wraps the outlet in a div
   keyed by `location.pathname`. A new key mounts a fresh
   wrapper on every navigation, which restarts the CSS
   `page-enter` animation (fade in while rising 10px, 320ms)
   in `App.css`. Only opacity and transform are animated, the
   header and footer stay still, and a
   `prefers-reduced-motion` media query disables the animation
   for users who ask their system for reduced motion.
4. **NodeJS basics** - `node-server/hello.js` runs JavaScript
   outside the browser: variables, a function, array methods,
   the built-in `node:os` module, `process.version`, and a
   `setTimeout` that prints after the script's last line -
   the event loop in action. Run it with `node hello.js`.
5. **Basic Node HTTP server** - `node-server/server.js` uses
   only the built-in `node:http` module, no Express and no
   dependencies. It listens on port 5000 and routes by
   pathname: `/` returns a plain-text route list,
   `/api/students` and `/api/courses` return JSON arrays,
   `/api/students/:id` and `/api/courses/:id` return one
   record or a 404 JSON error, unknown paths return 404 JSON,
   non-GET requests return 405, and every response carries a
   CORS header so the React app on port 5173 can call it.

## Route tree

```text
Layout (Header + page-transition Outlet + Footer)
├── /                     HomePage
├── /students             ProtectedRoute -> StudentsLayout
│   ├── (index)           StudentListPage   search + cards
│   ├── new               NewStudentPage    registration form
│   └── :id               StudentDetailPage useParams + lookup
├── /courses              CoursesLayout
│   ├── (index)           CourseListPage
│   └── :courseId         CourseDetailPage
├── /about                AboutPage
├── /login                LoginPage
└── *                     NotFoundPage
```

## Nested routes and Outlet context

A nested route mirrors the URL hierarchy in the component
hierarchy. The parent layout renders the shared frame once and
the matched child renders into its `<Outlet />`; moving from
`/students` to `/students/3` keeps `StudentsLayout` mounted
and only swaps the child. That is also why the student data
lives in the layout: the list, detail and registration pages
share one copy through the Outlet context instead of each
loading their own, so a student registered on `/students/new`
is immediately in the list and reachable at `/students/:id`.

Route ranking matters for `new` versus `:id`: React Router
ranks a static segment above a dynamic one, and the routes are
also declared in that order, so `/students/new` always opens
the form.

## Dynamic segments and useParams

```jsx
const { id } = useParams()          // "/students/3" -> "3"
const student = findStudentById(students, id)
```

Parameters are strings, so the lookup converts with `Number()`
and rejects non-integers. The detail page handles three
states: loading, found, and not found. Because the id is in
the URL, refresh and Back/Forward land on the same student -
the improvement over Day 19, where the selected student was
only local state and a refresh lost it.

## Route transitions

The transition is plain CSS, no animation library:

```jsx
const location = useLocation()
<div key={location.pathname} className="page-transition">
  <Outlet />
</div>
```

```css
.page-transition { animation: page-enter 320ms ease-out; }
@keyframes page-enter {
  from { opacity: 0; transform: translateY(10px); }
  to   { opacity: 1; transform: translateY(0); }
}
@media (prefers-reduced-motion: reduce) {
  .page-transition { animation: none; }
}
```

Changing the `key` remounts the wrapper, restarting the
animation. Animating only `opacity` and `transform` lets the
browser composite the frames without repainting layout.

## NodeJS: runtime, modules, event loop, http

- **Runtime:** Node runs JavaScript outside the browser using
  the same V8 engine as Chrome. There is no DOM; instead there
  are `process`, timers, the file system and network modules.
- **Modules:** `hello.js` and `server.js` use CommonJS -
  `require()` to load, `module.exports` to share
  (`node-server/data.js`). Built-ins are prefixed, e.g.
  `require('node:http')`. The React app uses ES modules
  (`import`/`export`) because Vite and the browser use them;
  both styles are common in Node projects.
- **Event loop:** Node is single-threaded but non-blocking.
  `setTimeout` and incoming HTTP requests are handed to the
  runtime; when they are ready, their callbacks run on the
  event loop. That is how one process serves many requests
  without a thread per request - and why `hello.js` prints
  "Script reached the end" before the timer message.
- **http module:** `http.createServer(handler)` calls the
  handler with `(request, response)` for each request. The
  handler reads `request.method` and the parsed pathname,
  then ends the response with a status, headers and body -
  `JSON.stringify` plus `Content-Type: application/json` for
  the API routes. Frameworks such as Express add routing and
  middleware on top of exactly this.

## Run it

Frontend:

```bash
cd student-react-app
npm install
npm run dev
```

Open http://localhost:5173 and try:

1. Log in (any name/email), open **Students**, and click
   **View details** on Priya Nair - the URL becomes
   `/students/3`, the page fades in, and the breadcrumbs read
   Home / Students / Priya Nair. Refresh: the same student
   loads from the URL.
2. Open `/students/9999` and `/students/abc` - both show
   "Student not found" with a back link. Try `/courses/3`
   (React) and `/courses/99` the same way.
3. **Register student** (`/students/new`): submit empty to see
   validation, then register Kavya Iyer / CSE /
   kavya@example.com / 85 - you land on `/students/6`, and the
   list now shows six students.
4. Watch the transition on each navigation; enable
   reduced-motion in your system settings and it disappears.

Node server (second terminal):

```bash
cd node-server
node hello.js
node server.js
```

Then open http://localhost:5000 or use curl:

```bash
curl http://localhost:5000/api/students
curl http://localhost:5000/api/students/3
curl http://localhost:5000/api/courses/3
curl -i http://localhost:5000/api/students/9999
```

## Explanation points

- **Nested routing:** parent layout + `<Outlet />` + index
  route; the component tree follows the URL tree, and shared
  section state can live in the layout (Outlet context).
- **Dynamic routing:** `:id` segments with `useParams()` give
  every record its own URL; handle loading and not-found
  states, and remember params are strings.
- **Static beats dynamic:** `/students/new` must not be read
  as an id - React Router ranks static segments higher.
- **Transitions:** remount-by-key plus a CSS keyframe
  animation; animate opacity/transform only, and respect
  `prefers-reduced-motion`.
- **NodeJS:** JavaScript runtime outside the browser; V8
  engine, single-threaded event loop, non-blocking I/O.
- **Modules:** CommonJS `require`/`module.exports` here, ES
  modules `import`/`export` in the React app; built-ins such
  as `node:http` and `node:os` need no installation.
- **HTTP server:** `createServer` handler, method + pathname
  routing, status codes (200/404/405), JSON responses and
  CORS headers for the frontend origin.

Output cards are in [screenshots/](screenshots/README.md).
