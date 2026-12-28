# node-server

Basic NodeJS exercises for Day 20 - no dependencies, only
Node built-in modules.

```bash
node hello.js     # NodeJS basics: process, modules, timers
node server.js    # HTTP server on http://localhost:5000
```

Or with npm scripts: `npm run hello` and `npm start`.

Server routes:

| Route | Response |
| --- | --- |
| `GET /` | Plain-text welcome and route list |
| `GET /api/students` | All 5 students as JSON |
| `GET /api/students/:id` | One student, or 404 JSON |
| `GET /api/courses` | All 6 courses as JSON |
| `GET /api/courses/:id` | One course, or 404 JSON |
| anything else | 404 JSON error |

See the Day 20 README in the parent folder for the full
exercise notes.
