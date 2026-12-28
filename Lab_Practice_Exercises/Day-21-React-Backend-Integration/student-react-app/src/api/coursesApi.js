import { apiRequest } from './client.js'

// Course endpoints, through the gateway:
//   GET /api/courses        list
//   GET /api/courses/{id}   one course
//
// The backend fields are courseId/courseName/credits; the
// frontend uses id/title/credits, converted here.

export function toCourse(record) {
  return {
    id: record.courseId,
    title: record.courseName,
    credits: record.credits,
  }
}

export async function fetchCourses() {
  const records = await apiRequest('/courses')
  return records.map(toCourse)
}

export async function fetchCourse(id) {
  return toCourse(await apiRequest(`/courses/${id}`))
}
