import { useEffect, useRef, useState } from 'react'
import { useOutletContext } from 'react-router-dom'
import ApiStatus from '../components/ApiStatus.jsx'
import Breadcrumbs from '../components/Breadcrumbs.jsx'
import StudentSearch from '../components/StudentSearch.jsx'
import StudentList from '../components/StudentList.jsx'
import { titleFor } from '../utils/students.js'

// StudentListPage (route "/students"): the records now come
// from GET /api/students through the gateway. Search still
// filters on the client, over the loaded records. The page
// has four states: loading, error (with Retry), empty - the
// backend returned no students - and the card grid.
function StudentListPage() {
  const {
    students,
    loading,
    error,
    reload,
    search,
    setSearch,
    filtered,
    topper,
  } = useOutletContext()
  const [previousSearchText, setPreviousSearchText] = useState('')
  const searchInputRef = useRef(null)

  useEffect(() => {
    document.title = titleFor(filtered.length, search)
    return () => {
      document.title = 'Student Management System'
    }
  }, [filtered.length, search])

  return (
    <>
      <Breadcrumbs
        items={[{ label: 'Home', to: '/' }, { label: 'Students' }]}
      />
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
      <ApiStatus
        loading={loading}
        error={error}
        onRetry={reload}
        noun="students"
      />
      {!loading && !error && students.length === 0 && (
        <section className="page-panel">
          <h2>No students yet</h2>
          <p>
            The backend returned an empty list. Register the first
            student from the Register student page.
          </p>
        </section>
      )}
      {!loading && !error && students.length > 0 && (
        <>
          <StudentList students={filtered} />
          {topper && (
            <section className="topper-panel">
              <h2>Topper</h2>
              <p>
                {topper.name} ({topper.department}) leads the class
                with {topper.marks} marks.
              </p>
            </section>
          )}
        </>
      )}
    </>
  )
}

export default StudentListPage
