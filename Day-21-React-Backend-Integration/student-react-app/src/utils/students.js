// Pure helpers for the student list, kept separate from the
// components so the filtering and title rules are easy to follow.

// Case-insensitive filter by name or department. An empty query
// matches every student.
export function filterStudents(students, searchText) {
  const query = searchText.trim().toLowerCase()
  return students.filter(
    (student) =>
      student.name.toLowerCase().includes(query) ||
      student.department.toLowerCase().includes(query),
  )
}

// Browser tab title for the current search result.
export function titleFor(count, searchText) {
  const noun = count === 1 ? 'student' : 'students'
  if (searchText.trim() === '') {
    return `${count} ${noun} - Student Management System`
  }
  return `${count} ${noun} for "${searchText.trim()}" - Student Management System`
}

// Finds a student by the ":id" route parameter. Route
// parameters always arrive as strings, so the value is
// converted before comparing with the numeric ids. Returns
// undefined for unknown or non-numeric values such as "abc",
// which the detail page turns into a not-found message.
export function findStudentById(students, idParam) {
  const id = Number(idParam)
  if (!Number.isInteger(id)) {
    return undefined
  }
  return students.find((student) => student.id === id)
}
