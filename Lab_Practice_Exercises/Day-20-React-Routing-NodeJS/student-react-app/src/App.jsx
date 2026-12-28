import { Route, Routes } from 'react-router-dom'
import Layout from './components/Layout.jsx'
import ProtectedRoute from './components/ProtectedRoute.jsx'
import HomePage from './pages/HomePage.jsx'
import StudentsLayout from './pages/StudentsLayout.jsx'
import StudentListPage from './pages/StudentListPage.jsx'
import StudentDetailPage from './pages/StudentDetailPage.jsx'
import NewStudentPage from './pages/NewStudentPage.jsx'
import CoursesLayout from './pages/CoursesLayout.jsx'
import CourseListPage from './pages/CourseListPage.jsx'
import CourseDetailPage from './pages/CourseDetailPage.jsx'
import AboutPage from './pages/AboutPage.jsx'
import LoginPage from './pages/LoginPage.jsx'
import NotFoundPage from './pages/NotFoundPage.jsx'
import './App.css'

// Root component: the route table for the whole app.
//
// Day 19 had flat routes inside the Layout route. Today the
// Students and Courses sections are nested routes: each has its
// own layout component with an <Outlet />, an index route for
// the list, and a dynamic child route - ":id" for a student,
// ":courseId" for a course - that matches any value in that
// URL segment and hands it to the page through useParams().
// The "new" route is declared before ":id" so /students/new
// opens the registration form instead of a student whose id
// happens to be "new". The whole Students branch stays behind
// ProtectedRoute, so the guard covers every nested page too.
function App() {
  return (
    <Routes>
      <Route path="/" element={<Layout />}>
        <Route index element={<HomePage />} />
        <Route
          path="students"
          element={
            <ProtectedRoute>
              <StudentsLayout />
            </ProtectedRoute>
          }
        >
          <Route index element={<StudentListPage />} />
          <Route path="new" element={<NewStudentPage />} />
          <Route path=":id" element={<StudentDetailPage />} />
        </Route>
        <Route path="courses" element={<CoursesLayout />}>
          <Route index element={<CourseListPage />} />
          <Route path=":courseId" element={<CourseDetailPage />} />
        </Route>
        <Route path="about" element={<AboutPage />} />
        <Route path="login" element={<LoginPage />} />
        <Route path="*" element={<NotFoundPage />} />
      </Route>
    </Routes>
  )
}

export default App
