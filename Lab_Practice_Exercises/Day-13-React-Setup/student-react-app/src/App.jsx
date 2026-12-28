import Welcome from './components/Welcome.jsx'
import './App.css'

// Root component of the application. It renders the page heading and
// the Welcome component with the student information.
function App() {
  return (
    <main className="app">
      <header className="app-header">
        <h1>Student Management System</h1>
        <p>React frontend - Day 13: Introduction to React and Project Setup</p>
      </header>
      <Welcome />
      <footer className="app-footer">
        <p>Built with React and Vite. Run with npm run dev.</p>
      </footer>
    </main>
  )
}

export default App
