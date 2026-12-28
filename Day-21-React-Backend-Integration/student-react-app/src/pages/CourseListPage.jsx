import { Link, useOutletContext } from 'react-router-dom'
import ApiStatus from '../components/ApiStatus.jsx'
import Breadcrumbs from '../components/Breadcrumbs.jsx'

// CourseListPage (route "/courses"): course cards loaded from
// GET /api/courses, each linking to /courses/:courseId.
function CourseListPage() {
  const { courses, loading, error, reload } = useOutletContext()

  return (
    <>
      <Breadcrumbs
        items={[{ label: 'Home', to: '/' }, { label: 'Courses' }]}
      />
      <ApiStatus
        loading={loading}
        error={error}
        onRetry={reload}
        noun="courses"
      />
      {!loading && !error && courses.length === 0 && (
        <section className="page-panel">
          <h2>No courses yet</h2>
          <p>The backend returned an empty course list.</p>
        </section>
      )}
      {!loading && !error && courses.length > 0 && (
        <section className="course-list">
          <h2>Courses ({courses.length})</h2>
          <div className="student-grid">
            {courses.map((course) => (
              <article key={course.id} className="student-card">
                <h3>{course.title}</h3>
                <dl className="student-card-details">
                  <div>
                    <dt>Course ID</dt>
                    <dd>{course.id}</dd>
                  </div>
                  <div>
                    <dt>Credits</dt>
                    <dd>{course.credits}</dd>
                  </div>
                </dl>
                <Link
                  to={`/courses/${course.id}`}
                  className="btn btn-link student-card-button"
                >
                  View course
                </Link>
              </article>
            ))}
          </div>
        </section>
      )}
    </>
  )
}

export default CourseListPage
