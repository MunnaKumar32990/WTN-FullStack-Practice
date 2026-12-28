import { Link, useNavigate, useOutletContext } from 'react-router-dom'
import Breadcrumbs from '../components/Breadcrumbs.jsx'
import StudentForm from '../components/StudentForm.jsx'

const initialForm = { name: '', department: '', email: '', marks: '' }

// NewStudentPage (route "/students/new"): registers a student
// with POST /api/students. The backend validates again and
// returns 201 with the stored record (including its generated
// id), 400 for invalid data or 409 for a duplicate email;
// the form shows that message. On success the app navigates
// to the new student's detail page.
function NewStudentPage() {
  const { addStudent } = useOutletContext()
  const navigate = useNavigate()

  const handleSubmit = async (details) => {
    const student = await addStudent(details)
    navigate(`/students/${student.id}`)
  }

  return (
    <>
      <Breadcrumbs
        items={[
          { label: 'Home', to: '/' },
          { label: 'Students', to: '/students' },
          { label: 'Register student' },
        ]}
      />
      <section className="registration-panel">
        <h2>Register Student</h2>
        <p>
          The details are sent to the backend and stored in the
          student database.
        </p>
        <StudentForm
          initialForm={initialForm}
          submitLabel="Register"
          onSubmit={handleSubmit}
        />
        <p>
          <Link to="/students">Cancel and back to all students</Link>
        </p>
      </section>
    </>
  )
}

export default NewStudentPage
