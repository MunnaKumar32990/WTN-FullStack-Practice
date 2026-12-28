import { useEffect, useRef, useState } from 'react'
import Header from './components/Header.jsx'
import Welcome from './components/Welcome.jsx'
import StudentSearch from './components/StudentSearch.jsx'
import StudentList from './components/StudentList.jsx'
import StudentDetails from './components/StudentDetails.jsx'
import EnquiryForm from './components/EnquiryForm.jsx'
import ClassLifecycleDemo from './components/ClassLifecycleDemo.jsx'
import Counter from './components/Counter.jsx'
import MarksCalculator from './components/MarksCalculator.jsx'
import Footer from './components/Footer.jsx'
import mockStudents from './data/students.js'
import { filterStudents, titleFor } from './utils/students.js'
import './App.css'

// Root component. Day 16 adds events, refs and effects:
// - click: View details on a card, Reload students, Focus button
// - change: the search box and the enquiry form inputs
// - submit: the enquiry form (preventDefault, no page reload)
// - useRef: focus the search input without a re-render
// - useEffect: load the mock students, keep the tab title updated
function App() {
  const [students, setStudents] = useState([])
  const [loadCount, setLoadCount] = useState(0)
  const [loadedFor, setLoadedFor] = useState(-1)
  const [searchText, setSearchText] = useState('')
  const [previousSearchText, setPreviousSearchText] = useState('')
  const [selectedId, setSelectedId] = useState(null)
  const [showLifecycle, setShowLifecycle] = useState(true)

  const searchInputRef = useRef(null)

  // Load the mock students after mount, and again whenever the
  // Reload button bumps loadCount. The timer stands in for a
  // fetch call; the cleanup cancels it if the component unmounts
  // or the effect re-runs before it fires.
  useEffect(() => {
    const timerId = setTimeout(() => {
      setStudents(mockStudents)
      setLoadedFor(loadCount)
    }, 800)
    return () => clearTimeout(timerId)
  }, [loadCount])

  // Derived, not stored: loading until this load has finished.
  const isLoading = loadedFor !== loadCount

  const filteredStudents = filterStudents(students, searchText)
  const selectedStudent =
    students.find((student) => student.id === selectedId) ?? students[0]

  // Keep the browser tab title in step with the search result.
  // Cleanup restores the plain title.
  useEffect(() => {
    document.title = titleFor(filteredStudents.length, searchText)
    return () => {
      document.title = 'Student Management System'
    }
  }, [filteredStudents.length, searchText])

  // The previous search text is shown on screen, so it is state
  // (changing it must re-render) - unlike the input ref above,
  // which only points at a DOM node and renders nothing.
  function handleSearchChange(nextSearchText) {
    setPreviousSearchText(searchText)
    setSearchText(nextSearchText)
  }

  return (
    <main className="app">
      <Header />
      <Welcome />
      <StudentSearch
        searchText={searchText}
        onSearchChange={handleSearchChange}
        resultCount={filteredStudents.length}
        inputRef={searchInputRef}
        previousSearchText={previousSearchText}
      />
      <div>
        <button
          type="button"
          className="btn"
          onClick={() => setLoadCount((count) => count + 1)}
        >
          Reload students
        </button>
      </div>
      {isLoading ? (
        <p className="loading-message">Loading students...</p>
      ) : (
        <>
          <StudentList
            students={filteredStudents}
            selectedId={selectedStudent?.id}
            onSelect={(student) => setSelectedId(student.id)}
          />
          <StudentDetails student={selectedStudent} />
        </>
      )}
      <EnquiryForm />
      <div>
        <button
          type="button"
          className="btn"
          onClick={() => setShowLifecycle((shown) => !shown)}
        >
          {showLifecycle ? 'Hide lifecycle demo' : 'Show lifecycle demo'}
        </button>
      </div>
      {showLifecycle && <ClassLifecycleDemo />}
      <Counter />
      <MarksCalculator />
      <Footer />
    </main>
  )
}

export default App
