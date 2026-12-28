// StudentSearch component: the search box. The text itself is
// state owned by App (lifted state), because App also needs it
// to filter the list. This component receives the current value
// and the change handler as props and stays controlled by them.
function StudentSearch({ searchText, onSearchChange, resultCount }) {
  return (
    <div className="student-search">
      <label className="student-search-label">
        Search students
        <input
          type="search"
          value={searchText}
          onChange={(event) => onSearchChange(event.target.value)}
          placeholder="Search by name or department"
        />
      </label>
      <p className="student-search-count">
        {resultCount} {resultCount === 1 ? 'student' : 'students'} found
      </p>
    </div>
  )
}

export default StudentSearch
