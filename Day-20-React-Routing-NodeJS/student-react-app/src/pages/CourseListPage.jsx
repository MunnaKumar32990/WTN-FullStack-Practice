import { Link } from 'react-router-dom'
import Breadcrumbs from '../components/Breadcrumbs.jsx'
import courses from '../data/courses.js'

// CourseListPage (route "/courses", the index route of the
// Courses branch): one card per course, each linking to the
// dynamic detail route /courses/:courseId.
function CourseListPage() {
  return (
    <>
      <Breadcrumbs
        items={[{ label: 'Home', to: '/' }, { label: 'Courses' }]}
      />
      <section className="course-list">
        <h2>Courses ({courses.length})</h2>
        <div className="student-grid">
          {courses.map((course) => (
            <article key={course.id} className="student-card">
              <h3>{course.title}</h3>
              <p className="student-card-department">
                {course.department}
              </p>
              <dl className="student-card-details">
                <div>
                  <dt>Credits</dt>
                  <dd>{course.credits}</dd>
                </div>
              </dl>
              <p className="course-description">{course.description}</p>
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
    </>
  )
}

export default CourseListPage
