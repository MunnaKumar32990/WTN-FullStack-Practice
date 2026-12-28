import { apiRequest } from './client.js'

// Student endpoints, through the gateway:
//   GET    /api/students        list
//   GET    /api/students/{id}   one student
//   POST   /api/students        register (201, 400, 409)
//   PUT    /api/students/{id}   update (see backend-cors/)
//   DELETE /api/students/{id}   delete (204)
//   POST   /api/students/{id}/enroll/{courseId}
//   GET    /api/marks/student/{studentId}
//
// The backend names its fields studentId/studentName; the
// frontend components use id/name. The conversion happens
// here, in one place, so the rest of the app never sees the
// backend field names.

export function toStudent(record) {
  return {
    id: record.studentId,
    name: record.studentName,
    department: record.department,
    email: record.email,
    marks: record.marks,
    courseId: record.courseId ?? null,
  }
}

function toStudentPayload(student) {
  return {
    studentName: student.name.trim(),
    department: student.department,
    email: student.email.trim(),
    marks: Number(student.marks),
  }
}

export async function fetchStudents() {
  const records = await apiRequest('/students')
  return records.map(toStudent)
}

export async function fetchStudent(id) {
  return toStudent(await apiRequest(`/students/${id}`))
}

export async function createStudent(student) {
  const created = await apiRequest('/students', {
    method: 'POST',
    body: JSON.stringify(toStudentPayload(student)),
  })
  return toStudent(created)
}

export async function updateStudent(id, student) {
  const updated = await apiRequest(`/students/${id}`, {
    method: 'PUT',
    body: JSON.stringify(toStudentPayload(student)),
  })
  return toStudent(updated)
}

export function deleteStudent(id) {
  return apiRequest(`/students/${id}`, { method: 'DELETE' })
}

export function enrolStudent(studentId, courseId) {
  return apiRequest(`/students/${studentId}/enroll/${courseId}`, {
    method: 'POST',
  })
}

export function fetchStudentMarks(studentId) {
  return apiRequest(`/marks/student/${studentId}`)
}
