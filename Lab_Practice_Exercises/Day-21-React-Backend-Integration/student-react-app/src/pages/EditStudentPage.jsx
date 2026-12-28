import { useEffect, useState } from 'react'
import { Link, useNavigate, useOutletContext, useParams } from 'react-router-dom'
import ApiStatus from '../components/ApiStatus.jsx'
import Breadcrumbs from '../components/Breadcrumbs.jsx'
import StudentForm from '../components/StudentForm.jsx'
import { fetchStudent } from '../api/studentsApi.js'

// EditStudentPage (route "/students/:id/edit"): loads the
// student from GET /api/students/{id}, pre-fills the shared
// form and saves with PUT /api/students/{id}. The Day 12
// backend does not have the update endpoint yet; the small
// controller method to add is in backend-cors/ in this day's
// folder, and until it is added the form reports the
// backend's response instead of pretending to save.
function EditStudentPage() {
  const { id } = useParams()
  const navigate = useNavigate()
  const { editStudent } = useOutletContext()
  const [student, setStudent] = useState(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState(null)
  const [reloadCount, setReloadCount] = useState(0)

  useEffect(() => {
    let cancelled = false
    async function load() {
      setLoading(true)
      setError(null)
      try {
        const record = await fetchStudent(id)
        if (!cancelled) {
          setStudent(record)
        }
      } catch (loadError) {
        if (!cancelled) {
          setError(loadError)
        }
      } finally {
        if (!cancelled) {
          setLoading(false)
        }
      }
    }
    load()
    return () => {
      cancelled = true
    }
  }, [id, reloadCount])

  const handleSubmit = async (details) => {
    const updated = await editStudent(student.id, details)
    navigate(`/students/${updated.id}`)
  }

  return (
    <>
      <Breadcrumbs
        items={[
          { label: 'Home', to: '/' },
          { label: 'Students', to: '/students' },
          { label: student ? student.name : 'Student', to: `/students/${id}` },
          { label: 'Edit' },
        ]}
      />
      <ApiStatus
        loading={loading}
        error={error}
        onRetry={() => setReloadCount((count) => count + 1)}
        noun="student"
      />
      {!loading && !error && student && (
        <section className="registration-panel">
          <h2>Edit Student</h2>
          <StudentForm
            initialForm={{
              name: student.name,
              department: student.department,
              email: student.email,
              marks: String(student.marks),
            }}
            submitLabel="Save changes"
            onSubmit={handleSubmit}
          />
          <p>
            <Link to={`/students/${student.id}`}>
              Cancel and back to student
            </Link>
          </p>
        </section>
      )}
    </>
  )
}

export default EditStudentPage
