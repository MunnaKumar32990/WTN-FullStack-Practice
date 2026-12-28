// FormField is a composable wrapper: it renders the label and the
// error message, and whatever control the parent passes as
// children (an input, a select, a textarea) goes in between.
// The same wrapper is reused for every field in both forms, so
// the label and error styling stay consistent.
function FormField({ label, htmlFor, error, children }) {
  return (
    <div className="form-field">
      <label htmlFor={htmlFor}>{label}</label>
      {children}
      {error && (
        <p className="form-error" role="alert">
          {error}
        </p>
      )}
    </div>
  )
}

export default FormField
