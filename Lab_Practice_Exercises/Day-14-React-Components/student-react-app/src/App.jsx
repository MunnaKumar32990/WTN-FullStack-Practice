import Header from './components/Header.jsx'
import Welcome from './components/Welcome.jsx'
import StudentList from './components/StudentList.jsx'
import StudentDetails from './components/StudentDetails.jsx'
import Footer from './components/Footer.jsx'
import students from './data/students.js'
import './App.css'

// Root component. The page is built by composing smaller components:
// Header, the Welcome card from Day 13, the StudentList of reusable
// StudentCards, the StudentDetails panel, and the Footer.
function App() {
  return (
    <main className="app">
      <Header />
      <Welcome />
      <StudentList students={students} />
      <StudentDetails student={students[0]} />
      <Footer />
    </main>
  )
}

export default App
