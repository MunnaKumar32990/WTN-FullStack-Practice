import { Outlet } from 'react-router-dom'

// CoursesLayout (route "/courses", public): the parent route
// for the Courses section. The index child lists the courses
// and the ":courseId" child shows one course, both rendering
// into this Outlet - the same nested pattern as Students,
// without the protected-route guard.
function CoursesLayout() {
  return <Outlet />
}

export default CoursesLayout
