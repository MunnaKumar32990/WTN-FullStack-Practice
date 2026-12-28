import { useEffect, useRef, useState } from 'react'
import StudentSearch from '../components/StudentSearch.jsx'
import StudentList from '../components/StudentList.jsx'
import StudentDetails from '../components/StudentDetails.jsx'
import useAuth from '../context/useAuth.js'
import useStudents from '../hooks/useStudents.js'
import { titleFor } from '../utils/students.js'

// Students page (route "/students", protected): the search,
// card list and details panel from the earlier exercises, now
// living on their own route. App only renders this page when
// ProtectedRoute sees a logged-in user in AuthContext.
function StudentsPage() {
  const { user } = useAuth()
  const { students, loading, search, setSearch, filtered, topper } =
    useStudents()
  const [selectedId, setSelectedId] = useState(null)
  const [previousSearchText, setPreviousSearchText] = useState('')
  const searchInputRef = useRef(null)

  // Keep the browser tab title in step with the search, and
  // restore the plain title when leaving the page.
  useEffect(() => {
    document.title = titleFor(filtered.length, search)
    return () => {
      document.title = 'Student Management System'
    }
  }, [filtered.length, search])

  const selectedStudent =
    students.find((student) => student.id === selectedId) ?? students[0]

  return (
    <>
      <section className="page-panel">
        <h2>Students</h2>
        <p>
          Logged in as {user.name} ({user.role}). This page is behind
          a protected route, so guests are sent to the login page
          instead of seeing the student records.
        </p>
      </section>
      <StudentSearch
        searchText={search}
        onSearchChange={(nextSearchText) => {
          setPreviousSearchText(search)
          setSearch(nextSearchText)
        }}
        resultCount={filtered.length}
        inputRef={searchInputRef}
        previousSearchText={previousSearchText}
      />
      {loading ? (
        <p className="loading-message">Loading students...</p>
      ) : (
        <>
          <StudentList
            students={filtered}
            selectedId={selectedStudent?.id}
            onSelect={(student) => setSelectedId(student.id)}
          />
          <StudentDetails student={selectedStudent} />
          {topper && (
            <section className="topper-panel">
              <h2>Topper</h2>
              <p>
                {topper.name} ({topper.department}) leads the class with{' '}
                {topper.marks} marks.
              </p>
            </section>
          )}
        </>
      )}
    </>
  )
}

export default StudentsPage
