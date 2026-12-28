import { useCallback, useEffect, useMemo, useState } from 'react'
import {
  createStudent,
  deleteStudent,
  fetchStudents,
  updateStudent,
} from '../api/studentsApi.js'
import { filterStudents } from '../utils/students.js'

// useStudents: the student data for the Students section, now
// loaded from the Spring Boot backend through the gateway
// instead of local records.
//
// State the pages render from:
//   loading - first load (or a reload) is in flight
//   error   - the load failed; the page shows it with Retry
//   students/filtered/topper - the data and derived views
//
// Create, update and delete call the API first and only then
// change local state, using the record the backend returned,
// so the list always shows what is actually stored.
function useStudents() {
  const [students, setStudents] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState(null)
  const [search, setSearch] = useState('')

  // The first load runs in an effect; reload() below is the
  // Retry button re-running the same fetch.
  useEffect(() => {
    let cancelled = false
    async function load() {
      try {
        const records = await fetchStudents()
        if (!cancelled) {
          setStudents(records)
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
      setStudents(await fetchStudents())
    } catch (loadError) {
      setError(loadError)
    } finally {
      setLoading(false)
    }
  }, [])

  const filtered = useMemo(
    () => filterStudents(students, search),
    [students, search],
  )

  const topper = useMemo(() => {
    if (students.length === 0) return null
    return students.reduce((best, student) =>
      student.marks > best.marks ? student : best,
    )
  }, [students])

  const addStudent = async (details) => {
    const created = await createStudent(details)
    setStudents((current) => [...current, created])
    return created
  }

  const editStudent = async (id, details) => {
    const updated = await updateStudent(id, details)
    setStudents((current) =>
      current.map((student) => (student.id === id ? updated : student)),
    )
    return updated
  }

  const removeStudent = async (id) => {
    await deleteStudent(id)
    setStudents((current) =>
      current.filter((student) => student.id !== id),
    )
  }

  return {
    students,
    loading,
    error,
    reload,
    search,
    setSearch,
    filtered,
    topper,
    addStudent,
    editStudent,
    removeStudent,
  }
}

export default useStudents
