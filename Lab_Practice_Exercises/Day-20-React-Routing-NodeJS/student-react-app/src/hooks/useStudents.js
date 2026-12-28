import { useEffect, useMemo, useState } from 'react'
import initialStudents from '../data/students.js'
import { filterStudents } from '../utils/students.js'

// useStudents is a custom hook: the reusable student logic
// (load the records, hold the search text, derive the filtered
// list and the topper, add a new student) packaged as a
// function. StudentsLayout calls it once and shares the result
// with the nested list, detail and registration pages through
// the Outlet context.
function useStudents() {
  const [students, setStudents] = useState([])
  const [loading, setLoading] = useState(true)
  const [search, setSearch] = useState('')

  // Simulate fetching the student records. The cleanup clears
  // the timer if the component using the hook unmounts first.
  useEffect(() => {
    const timer = setTimeout(() => {
      setStudents(initialStudents)
      setLoading(false)
    }, 800)
    return () => clearTimeout(timer)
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

  // Adds a student with the next free id and returns the
  // created record, so the registration page can navigate
  // straight to /students/:id for the new student.
  const addStudent = (details) => {
    const id =
      students.reduce((max, student) => Math.max(max, student.id), 0) + 1
    const student = { id, ...details }
    setStudents((current) => [...current, student])
    return student
  }

  return {
    students,
    loading,
    search,
    setSearch,
    filtered,
    topper,
    addStudent,
  }
}

export default useStudents
