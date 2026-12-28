import { useEffect, useMemo, useState } from 'react'
import initialStudents from '../data/students.js'
import { filterStudents } from '../utils/students.js'

// useStudents is a custom hook: the reusable student logic
// (load the records, hold the search text, derive the filtered
// list and the topper) packaged as a function. Day 18 shared it
// through a render prop; today the Students page calls the hook
// directly.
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

  return { students, loading, search, setSearch, filtered, topper }
}

export default useStudents
