import { useEffect, useRef, useState } from 'react'
import { useOutletContext } from 'react-router-dom'
import Breadcrumbs from '../components/Breadcrumbs.jsx'
import StudentSearch from '../components/StudentSearch.jsx'
import StudentList from '../components/StudentList.jsx'
import { titleFor } from '../utils/students.js'

// StudentListPage (route "/students", the index route of the
// Students branch): search and the card grid. Each card links
// to the dynamic detail route /students/:id, so selecting a
// student is now navigation instead of local state - the URL
// can be bookmarked, refreshed and shared.
function StudentListPage() {
  const { loading, search, setSearch, filtered, topper } =
    useOutletContext()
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
      {loading ? (
        <p className="loading-message">Loading students...</p>
      ) : (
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
