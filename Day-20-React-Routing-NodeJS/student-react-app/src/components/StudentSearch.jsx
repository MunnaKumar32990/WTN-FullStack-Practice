// StudentSearch component: the search box. The text itself is
// state owned by App (lifted state), because App also needs it
// to filter the list. This component receives the current value
// and the change handler as props and stays controlled by them.
// The input element itself is reached through a ref passed from
// App, so the Focus button can move the cursor into the box
// without any state change.
function StudentSearch({
  searchText,
  onSearchChange,
  resultCount,
  inputRef,
  previousSearchText,
}) {
  return (
    <div className="student-search">
      <label className="student-search-label">
        Search students
        <input
          ref={inputRef}
          type="search"
          value={searchText}
          onChange={(event) => onSearchChange(event.target.value)}
          placeholder="Search by name or department"
        />
      </label>
      <div className="student-search-row">
        <p className="student-search-count">
          {resultCount} {resultCount === 1 ? 'student' : 'students'} found
        </p>
        <button
          type="button"
          className="btn"
          onClick={() => inputRef.current?.focus()}
        >
          Focus search box
        </button>
      </div>
      <p className="student-search-previous">
        Previous search: {previousSearchText === '' ? '(none)' : previousSearchText}
      </p>
    </div>
  )
}

export default StudentSearch
