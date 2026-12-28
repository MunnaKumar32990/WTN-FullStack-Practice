import { useState } from 'react'
import Header from './components/Header.jsx'
import Welcome from './components/Welcome.jsx'
import StudentSearch from './components/StudentSearch.jsx'
import StudentList from './components/StudentList.jsx'
import StudentDetails from './components/StudentDetails.jsx'
import Counter from './components/Counter.jsx'
import MarksCalculator from './components/MarksCalculator.jsx'
import Footer from './components/Footer.jsx'
import students from './data/students.js'
import './App.css'

// Root component. The search text is state here in App - lifted
// state - because both the search box and the filtered list need
// it. Typing updates the state, App re-renders, and StudentList
// receives only the matching students as props.
function App() {
  const [searchText, setSearchText] = useState('')

  const query = searchText.trim().toLowerCase()
  const filteredStudents = students.filter(
    (student) =>
      student.name.toLowerCase().includes(query) ||
      student.department.toLowerCase().includes(query),
  )

  return (
    <main className="app">
      <Header />
      <Welcome />
      <StudentSearch
        searchText={searchText}
        onSearchChange={setSearchText}
        resultCount={filteredStudents.length}
      />
      <StudentList students={filteredStudents} />
      <StudentDetails student={students[0]} />
      <Counter />
      <MarksCalculator />
      <Footer />
    </main>
  )
}

export default App
