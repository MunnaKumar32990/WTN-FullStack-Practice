import { useEffect, useRef, useState } from 'react'
import Header from './components/Header.jsx'
import Welcome from './components/Welcome.jsx'
import StudentRegistrationForm from './components/StudentRegistrationForm.jsx'
import SubmittedStudent from './components/SubmittedStudent.jsx'
import UncontrolledForm from './components/UncontrolledForm.jsx'
import StudentSearch from './components/StudentSearch.jsx'
import StudentList from './components/StudentList.jsx'
import StudentDetails from './components/StudentDetails.jsx'
import Footer from './components/Footer.jsx'
import initialStudents from './data/students.js'
import { filterStudents, titleFor } from './utils/students.js'
import './App.css'

// Root component. Day 17 is about composable components and
// form handling: App composes the page from small components,
// owns the students list in state, and the registration form
// reports a validated student up through onRegister so the new
// record appears in the list straight away.
function App() {
  const [students, setStudents] = useState(initialStudents)
  const [searchText, setSearchText] = useState('')
  const [previousSearchText, setPreviousSearchText] = useState('')
  const [selectedId, setSelectedId] = useState(null)
  const [lastSubmitted, setLastSubmitted] = useState(null)

  const searchInputRef = useRef(null)

  const filteredStudents = filterStudents(students, searchText)
  const selectedStudent =
    students.find((student) => student.id === selectedId) ?? students[0]

  // Keep the browser tab title in step with the search result.
  useEffect(() => {
    document.title = titleFor(filteredStudents.length, searchText)
    return () => {
      document.title = 'Student Management System'
    }
  }, [filteredStudents.length, searchText])

  function handleSearchChange(nextSearchText) {
    setPreviousSearchText(searchText)
    setSearchText(nextSearchText)
  }

  // The form has already validated the values; App assigns the
  // next id, adds the student to the list, selects them and
  // keeps a copy for the "Registered Successfully" panel.
  function handleRegister(formValues) {
    const newStudent = {
      id: Math.max(...students.map((student) => student.id)) + 1,
      ...formValues,
    }
    setStudents((previous) => [...previous, newStudent])
    setSelectedId(newStudent.id)
    setLastSubmitted(newStudent)
    setSearchText('')
  }

  return (
    <main className="app">
      <Header />
      <Welcome />
      <StudentRegistrationForm onRegister={handleRegister} />
      <SubmittedStudent student={lastSubmitted} />
      <StudentSearch
        searchText={searchText}
        onSearchChange={handleSearchChange}
        resultCount={filteredStudents.length}
        inputRef={searchInputRef}
        previousSearchText={previousSearchText}
      />
      <StudentList
        students={filteredStudents}
        selectedId={selectedStudent?.id}
        onSelect={(student) => setSelectedId(student.id)}
      />
      <StudentDetails student={selectedStudent} />
      <UncontrolledForm />
      <Footer />
    </main>
  )
}

export default App
