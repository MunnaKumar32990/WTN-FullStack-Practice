import { Outlet } from 'react-router-dom'
import useCourses from '../hooks/useCourses.js'

// CoursesLayout (route "/courses", public): loads the courses
// from GET /api/courses once and shares them, with the
// loading/error state, to the list and detail pages through
// the Outlet context.
function CoursesLayout() {
  const coursesState = useCourses()
  return <Outlet context={coursesState} />
}

export default CoursesLayout
