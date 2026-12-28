// Validation rules for the student registration form, kept as
// pure functions so the same checks run on every keystroke and
// can be exercised on their own.

const emailPattern = /^[^\s@]+@[^\s@]+\.[^\s@]+$/

// Returns an object with one message per invalid field; an
// empty object means the form is valid.
export function validateStudentForm(form) {
  const errors = {}

  if (!form.name || form.name.trim() === '') {
    errors.name = 'Name is required.'
  }

  if (!form.department) {
    errors.department = 'Select a department.'
  }

  if (!form.email || form.email.trim() === '') {
    errors.email = 'Email is required.'
  } else if (!emailPattern.test(form.email.trim())) {
    errors.email = 'Enter a valid email address.'
  }

  if (form.marks === '' || form.marks === null || form.marks === undefined) {
    errors.marks = 'Marks are required.'
  } else if (!Number.isFinite(Number(form.marks))) {
    errors.marks = 'Marks must be a number.'
  } else if (Number(form.marks) < 0 || Number(form.marks) > 100) {
    errors.marks = 'Marks must be between 0 and 100.'
  }

  return errors
}

export function isValidStudentForm(form) {
  return Object.keys(validateStudentForm(form)).length === 0
}
