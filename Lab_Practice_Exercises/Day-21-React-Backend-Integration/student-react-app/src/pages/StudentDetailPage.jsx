import { useEffect, useState } from 'react'
import { Link, useNavigate, useOutletContext, useParams } from 'react-router-dom'
import ApiStatus from '../components/ApiStatus.jsx'
import Breadcrumbs from '../components/Breadcrumbs.jsx'
import StudentDetails from '../components/StudentDetails.jsx'
import { fetchStudent, fetchStudentMarks } from '../api/studentsApi.js'

// StudentDetailPage (route "/students/:id"): fetches the
// student from GET /api/students/{id} and their subject marks
// from GET /api/marks/student/{id}, so refreshing or opening
// the URL directly always shows current backend data.
// Edit goes to /students/:id/edit; Delete calls
// DELETE /api/students/{id} after a confirmation.
function StudentDetailPage() {
  const { id } = useParams()
  const navigate = useNavigate()
  const { removeStudent } = useOutletContext()
  const [student, setStudent] = useState(null)
  const [marks, setMarks] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState(null)
  const [actionError, setActionError] = useState(null)
  const [reloadCount, setReloadCount] = useState(0)

  useEffect(() => {
    let cancelled = false
    async function load() {
      setLoading(true)
      setError(null)
      try {
        const [studentRecord, markRecords] = await Promise.all([
          fetchStudent(id),
          fetchStudentMarks(id).catch(() => []),
        ])
        if (!cancelled) {
          setStudent(studentRecord)
          setMarks(markRecords)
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

  const handleDelete = async () => {
    if (!window.confirm(`Delete ${student.name}? This cannot be undone.`)) {
      return
    }
    setActionError(null)
    try {
      await removeStudent(student.id)
      navigate('/students')
    } catch (deleteError) {
      setActionError(deleteError)
    }
  }

  if (loading || error) {
    return (
      <>
        <Breadcrumbs
          items={[
            { label: 'Home', to: '/' },
            { label: 'Students', to: '/students' },
            { label: error?.status === 404 ? 'Not found' : 'Student' },
          ]}
        />
        {error?.status === 404 ? (
          <section className="page-panel">
            <h2>Student not found</h2>
            <p>
              No student has id {id}. Check the address, or go back
              to the <Link to="/students">student list</Link>.
            </p>
          </section>
        ) : (
          <ApiStatus
            loading={loading}
            error={error}
            onRetry={() => setReloadCount((count) => count + 1)}
            noun="student"
          />
        )}
      </>
    )
  }

  return (
    <>
      <Breadcrumbs
        items={[
          { label: 'Home', to: '/' },
          { label: 'Students', to: '/students' },
          { label: student.name },
        ]}
      />
      <StudentDetails student={student} />
      {actionError && (
        <p className="form-error" role="alert">
          {actionError.message}
        </p>
      )}
      <div className="form-buttons">
        <Link to={`/students/${student.id}/edit`} className="btn btn-link">
          Edit student
        </Link>
        <button type="button" className="btn" onClick={handleDelete}>
          Delete student
        </button>
      </div>
      <section className="page-panel">
        <h2>Subject marks</h2>
        {marks.length === 0 ? (
          <p>No subject marks recorded for this student yet.</p>
        ) : (
          <ul className="detail-links">
            {marks.map((record) => (
              <li key={record.marksId}>
                {record.subject}: {record.marksObtained} / {record.maxMarks}
              </li>
            ))}
          </ul>
        )}
      </section>
      <p className="back-link">
        <Link to="/students">&larr; Back to all students</Link>
      </p>
    </>
  )
}

export default StudentDetailPage
