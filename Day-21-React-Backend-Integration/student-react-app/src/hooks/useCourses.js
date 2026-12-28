import { useCallback, useEffect, useState } from 'react'
import { fetchCourses } from '../api/coursesApi.js'

// useCourses: loads the course list from the backend through
// the gateway, with the same loading/error/reload shape as
// useStudents so both sections behave the same way.
function useCourses() {
  const [courses, setCourses] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState(null)

  // The first load runs in an effect; reload() below is the
  // Retry button re-running the same fetch.
  useEffect(() => {
    let cancelled = false
    async function load() {
      try {
        const records = await fetchCourses()
        if (!cancelled) {
          setCourses(records)
          setError(null)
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
  }, [])

  const reload = useCallback(async () => {
    setLoading(true)
    setError(null)
    try {
      setCourses(await fetchCourses())
    } catch (loadError) {
      setError(loadError)
    } finally {
      setLoading(false)
    }
  }, [])

  return { courses, loading, error, reload }
}

export default useCourses
