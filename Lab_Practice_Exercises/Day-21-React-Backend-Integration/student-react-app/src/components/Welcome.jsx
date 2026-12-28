// Welcome component: displays the student information for the
// Student Management System home page.
function Welcome() {
  const student = {
    name: 'Munna Kumar',
    department: 'Computer Science and Engineering (Honors)',
    university: 'KL University',
    programme: 'B.Tech, graduating 2027',
    focus: 'Software development, backend engineering and AI integration',
  }

  return (
    <section className="welcome-card">
      <h2>Welcome, {student.name}</h2>
      <p className="welcome-subtitle">
        This is the React frontend for the Student Management System,
        built on the same student data used in the backend exercises.
      </p>
      <dl className="student-details">
        <div>
          <dt>Student name</dt>
          <dd>{student.name}</dd>
        </div>
        <div>
          <dt>Department</dt>
          <dd>{student.department}</dd>
        </div>
        <div>
          <dt>University</dt>
          <dd>{student.university}</dd>
        </div>
        <div>
          <dt>Programme</dt>
          <dd>{student.programme}</dd>
        </div>
        <div>
          <dt>Focus area</dt>
          <dd>{student.focus}</dd>
        </div>
      </dl>
    </section>
  )
}

export default Welcome
