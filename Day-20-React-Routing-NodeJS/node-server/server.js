// Basic Node HTTP server using only the built-in http module -
// no Express, no dependencies. Run it with:  node server.js
// (or npm start), then open http://localhost:5000
//
// Routes:
//   GET /                  plain-text welcome and route list
//   GET /api/students      all students as JSON
//   GET /api/students/:id  one student as JSON, 404 if unknown
//   GET /api/courses       all courses as JSON
//   GET /api/courses/:id   one course as JSON, 404 if unknown
//   anything else          404 JSON error
//
// The CORS header lets the React app on http://localhost:5173
// call this API from the browser during development.

const http = require('node:http')
const { students, courses } = require('./data.js')

const port = process.env.PORT || 5000

function sendJson(response, statusCode, payload) {
  const body = JSON.stringify(payload)
  response.writeHead(statusCode, {
    'Content-Type': 'application/json',
    'Access-Control-Allow-Origin': '*',
  })
  response.end(body)
}

function sendText(response, statusCode, text) {
  response.writeHead(statusCode, {
    'Content-Type': 'text/plain',
    'Access-Control-Allow-Origin': '*',
  })
  response.end(text)
}

// Matches "/api/students/3" style paths and returns the id
// segment, or null when the path is not of that shape.
function idFromPath(pathname, collection) {
  const prefix = `/api/${collection}/`
  if (!pathname.startsWith(prefix)) {
    return null
  }
  const segment = pathname.slice(prefix.length)
  return segment === '' || segment.includes('/') ? null : segment
}

const server = http.createServer((request, response) => {
  // request.url can carry a query string, so parse it and
  // route on the pathname only.
  const { pathname } = new URL(request.url, `http://${request.headers.host}`)

  console.log(`${request.method} ${pathname}`)

  // Browsers send an OPTIONS preflight before cross-origin
  // requests; answer it so the real request can follow.
  if (request.method === 'OPTIONS') {
    response.writeHead(204, {
      'Access-Control-Allow-Origin': '*',
      'Access-Control-Allow-Methods': 'GET, OPTIONS',
      'Access-Control-Allow-Headers': 'Content-Type',
    })
    response.end()
    return
  }

  if (request.method !== 'GET') {
    sendJson(response, 405, { error: 'Method not allowed' })
    return
  }

  if (pathname === '/') {
    sendText(
      response,
      200,
      [
        'Student Management System - NodeJS HTTP server',
        '',
        'Available routes:',
        '  GET /api/students',
        '  GET /api/students/:id',
        '  GET /api/courses',
        '  GET /api/courses/:id',
        '',
      ].join('\n'),
    )
    return
  }

  if (pathname === '/api/students') {
    sendJson(response, 200, students)
    return
  }

  if (pathname === '/api/courses') {
    sendJson(response, 200, courses)
    return
  }

  const studentId = idFromPath(pathname, 'students')
  if (studentId !== null) {
    const student = students.find((item) => item.id === Number(studentId))
    if (student) {
      sendJson(response, 200, student)
    } else {
      sendJson(response, 404, { error: `Student ${studentId} not found` })
    }
    return
  }

  const courseId = idFromPath(pathname, 'courses')
  if (courseId !== null) {
    const course = courses.find((item) => item.id === Number(courseId))
    if (course) {
      sendJson(response, 200, course)
    } else {
      sendJson(response, 404, { error: `Course ${courseId} not found` })
    }
    return
  }

  sendJson(response, 404, { error: `Route ${pathname} not found` })
})

server.listen(port, () => {
  console.log(`Server running at http://localhost:${port}/`)
  console.log('Press Ctrl+C to stop.')
})
