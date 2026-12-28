// Pure helpers for the course pages.

// Finds a course by the ":courseId" route parameter. Route
// parameters always arrive as strings, so the value is
// converted before comparing with the numeric ids. Returns
// undefined for unknown or non-numeric values.
export function findCourseById(courses, courseIdParam) {
  const id = Number(courseIdParam)
  if (!Number.isInteger(id)) {
    return undefined
  }
  return courses.find((course) => course.id === id)
}
