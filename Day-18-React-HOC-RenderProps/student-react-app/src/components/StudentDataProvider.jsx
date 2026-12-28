import useStudents from '../hooks/useStudents.js'

// StudentDataProvider is a render props component: instead of
// rendering fixed markup, it calls its children as a function
// and hands the caller the student data and state. The caller
// decides what to render with it, so the same provider can feed
// a card list, a count, a topper summary, or anything else.
//
// Usage:
//   <StudentDataProvider>
//     {({ filtered, loading }) => <StudentList students={filtered} />}
//   </StudentDataProvider>
function StudentDataProvider({ children }) {
  const studentData = useStudents()

  if (typeof children !== 'function') {
    throw new Error(
      'StudentDataProvider expects children as a function: ' +
        '<StudentDataProvider>{({ filtered }) => ...}</StudentDataProvider>',
    )
  }

  return children(studentData)
}

export default StudentDataProvider
