import { useCallback, useEffect, useRef, useState } from 'react'
import Header from './components/Header.jsx'
import Welcome from './components/Welcome.jsx'
import StudentDataProvider from './components/StudentDataProvider.jsx'
import StudentSearch from './components/StudentSearch.jsx'
import StudentList from './components/StudentList.jsx'
import StudentDetails from './components/StudentDetails.jsx'
import LoggerPanel from './components/LoggerPanel.jsx'
import Footer from './components/Footer.jsx'
import { titleFor } from './utils/students.js'
import './App.css'

// How many withLogger entries the panel keeps. Older entries
// drop off so the list stays readable while searching.
const MAX_LOG_ENTRIES = 12

// Root component. Day 18 is about reusing logic with Higher
// Order Components and render props:
//
// - StudentDataProvider (render props) owns the student data
//   through the useStudents hook and hands it to the function
//   below as children, which decides what to render.
// - StudentList renders each card through withLogger(StudentCard),
//   so every card render logs its props to the console and to
//   the log panel, without StudentCard itself changing.
function App() {
  const [selectedId, setSelectedId] = useState(null)
  const [previousSearchText, setPreviousSearchText] = useState('')
  const [logEntries, setLogEntries] = useState([])

  const searchInputRef = useRef(null)

  // Called by the withLogger wrapper around each card. Identical
  // consecutive entries are skipped, and only the latest
  // MAX_LOG_ENTRIES entries are kept.
  const addLogEntry = useCallback((entry) => {
    setLogEntries((previous) => {
      if (previous[previous.length - 1] === entry) return previous
      return [...previous, entry].slice(-MAX_LOG_ENTRIES)
    })
  }, [])

  return (
    <main className="app">
      <Header />
      <Welcome />
      <StudentDataProvider>
        {({ students, loading, search, setSearch, filtered, topper }) => {
          const selectedStudent =
            students.find((student) => student.id === selectedId) ??
            students[0]

          return (
            <>
              <TitleSync count={filtered.length} search={search} />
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
                    onLog={addLogEntry}
                  />
                  <StudentDetails student={selectedStudent} />
                  {topper && (
                    <section className="topper-panel">
                      <h2>Topper</h2>
                      <p>
                        {topper.name} ({topper.department}) leads the class
                        with {topper.marks} marks. This summary reuses the
                        same StudentDataProvider data as the list above -
                        the render prop supplies the data, each caller
                        decides how to show it.
                      </p>
                    </section>
                  )}
                </>
              )}
            </>
          )
        }}
      </StudentDataProvider>
      <LoggerPanel entries={logEntries} onClear={() => setLogEntries([])} />
      <Footer />
    </main>
  )
}

// Small helper so the tab-title effect can live inside the
// render prop, where the filtered count and search text are.
function TitleSync({ count, search }) {
  useEffect(() => {
    document.title = titleFor(count, search)
    return () => {
      document.title = 'Student Management System'
    }
  }, [count, search])

  return null
}

export default App
