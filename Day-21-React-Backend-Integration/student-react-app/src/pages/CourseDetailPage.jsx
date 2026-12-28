import { useEffect, useState } from 'react'
import { Link, useParams } from 'react-router-dom'
import ApiStatus from '../components/ApiStatus.jsx'
import Breadcrumbs from '../components/Breadcrumbs.jsx'
import { fetchCourse } from '../api/coursesApi.js'

// CourseDetailPage (route "/courses/:courseId"): fetches one
// course from GET /api/courses/{id}; an unknown id returns
// 404 from the backend and shows a not-found message.
function CourseDetailPage() {
  const { courseId } = useParams()
  const [course, setCourse] = useState(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState(null)
  const [reloadCount, setReloadCount] = useState(0)

  useEffect(() => {
    let cancelled = false
    async function load() {
      setLoading(true)
      setError(null)
      try {
        const record = await fetchCourse(courseId)
        if (!cancelled) {
          setCourse(record)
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
  }, [courseId, reloadCount])

  if (loading || error) {
    return (
      <>
        <Breadcrumbs
          items={[
            { label: 'Home', to: '/' },
            { label: 'Courses', to: '/courses' },
            { label: error?.status === 404 ? 'Not found' : 'Course' },
          ]}
        />
        {error?.status === 404 ? (
          <section className="page-panel">
            <h2>Course not found</h2>
            <p>
              No course has id {courseId}. Check the address, or go
              back to the <Link to="/courses">course list</Link>.
            </p>
          </section>
        ) : (
          <ApiStatus
            loading={loading}
            error={error}
            onRetry={() => setReloadCount((count) => count + 1)}
            noun="course"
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
            <dt>Credits</dt>
            <dd>{course.credits}</dd>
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
