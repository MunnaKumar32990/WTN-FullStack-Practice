import { Route, Routes } from 'react-router-dom'
import Layout from './components/Layout.jsx'
import ProtectedRoute from './components/ProtectedRoute.jsx'
import HomePage from './pages/HomePage.jsx'
import StudentsLayout from './pages/StudentsLayout.jsx'
import StudentListPage from './pages/StudentListPage.jsx'
import StudentDetailPage from './pages/StudentDetailPage.jsx'
import NewStudentPage from './pages/NewStudentPage.jsx'
import EditStudentPage from './pages/EditStudentPage.jsx'
import CoursesLayout from './pages/CoursesLayout.jsx'
import CourseListPage from './pages/CourseListPage.jsx'
import CourseDetailPage from './pages/CourseDetailPage.jsx'
import AboutPage from './pages/AboutPage.jsx'
import LoginPage from './pages/LoginPage.jsx'
import NotFoundPage from './pages/NotFoundPage.jsx'
import './App.css'

// Root component: the route table for the whole app.
//
// The Students and Courses sections are nested routes with
// dynamic detail pages ("/students/:id", "/courses/:courseId")
// and an edit page ("/students/:id/edit"). The pages load
// their data from the backend APIs; the layouts own the list
// state and share it through the Outlet context. The whole
// Students branch stays behind ProtectedRoute.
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
          <Route path=":id/edit" element={<EditStudentPage />} />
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
