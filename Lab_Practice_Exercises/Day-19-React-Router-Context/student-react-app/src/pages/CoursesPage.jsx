import courses from '../data/courses.js'

// Courses page (route "/courses", public): one card per course
// from src/data/courses.js, rendered with map and a key, the
// same list pattern as the student cards.
function CoursesPage() {
  return (
    <section className="course-list">
      <h2>Courses ({courses.length})</h2>
      <div className="student-grid">
        {courses.map((course) => (
          <article key={course.id} className="student-card">
            <h3>{course.title}</h3>
            <p className="student-card-department">{course.department}</p>
            <dl className="student-card-details">
              <div>
                <dt>Credits</dt>
                <dd>{course.credits}</dd>
              </div>
            </dl>
            <p className="course-description">{course.description}</p>
          </article>
        ))}
      </div>
    </section>
  )
}

export default CoursesPage
