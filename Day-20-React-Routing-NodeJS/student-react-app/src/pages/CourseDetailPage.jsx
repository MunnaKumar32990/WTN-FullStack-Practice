import { Link, useParams } from 'react-router-dom'
import Breadcrumbs from '../components/Breadcrumbs.jsx'
import courses from '../data/courses.js'
import { findCourseById } from '../utils/courses.js'

// CourseDetailPage (route "/courses/:courseId"): the dynamic
// route for one course. useParams() gives the segment as a
// string; an unknown id shows a not-found message with a way
// back, the same handling as the student detail page.
function CourseDetailPage() {
  const { courseId } = useParams()
  const course = findCourseById(courses, courseId)

  if (!course) {
    return (
      <>
        <Breadcrumbs
          items={[
            { label: 'Home', to: '/' },
            { label: 'Courses', to: '/courses' },
            { label: 'Not found' },
          ]}
        />
        <section className="page-panel">
          <h2>Course not found</h2>
          <p>
            No course has id {courseId}. Check the address, or go
            back to the <Link to="/courses">course list</Link>.
          </p>
        </section>
      </>
    )
  }

  return (
    <>
      <Breadcrumbs
        items={[
          { label: 'Home', to: '/' },
          { label: 'Courses', to: '/courses' },
          { label: course.title },
        ]}
      />
      <section className="student-details-panel">
        <h2>{course.title}</h2>
        <dl className="student-details">
          <div>
            <dt>Course ID</dt>
            <dd>{course.id}</dd>
          </div>
          <div>
            <dt>Department</dt>
            <dd>{course.department}</dd>
          </div>
          <div>
            <dt>Credits</dt>
            <dd>{course.credits}</dd>
          </div>
          <div>
            <dt>Description</dt>
            <dd>{course.description}</dd>
          </div>
        </dl>
      </section>
      <p className="back-link">
        <Link to="/courses">&larr; Back to all courses</Link>
      </p>
    </>
  )
}

export default CourseDetailPage
