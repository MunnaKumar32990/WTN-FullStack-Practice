// Validation rules for the student registration form, kept as a
// pure function so the same rules can be checked outside the
// component. It takes the form values and returns an errors
// object with one message per invalid field; an empty object
// means the form is valid.

const EMAIL_PATTERN = /^[^\s@]+@[^\s@]+\.[^\s@]+$/

export function validateStudentForm(values) {
  const errors = {}

  if (values.name.trim() === '') {
    errors.name = 'Name is required.'
  }

  if (values.department.trim() === '') {
    errors.department = 'Please select a department.'
  }

  if (values.email.trim() === '') {
    errors.email = 'Email is required.'
  } else if (!EMAIL_PATTERN.test(values.email.trim())) {
    errors.email = 'Enter a valid email address.'
  }

  if (values.marks === '' || values.marks === null || values.marks === undefined) {
    errors.marks = 'Marks are required.'
  } else if (!Number.isFinite(Number(values.marks))) {
    errors.marks = 'Marks must be a number.'
  } else if (Number(values.marks) < 0 || Number(values.marks) > 100) {
    errors.marks = 'Marks must be between 0 and 100.'
  }

  return errors
}

export function isValidStudentForm(values) {
  return Object.keys(validateStudentForm(values)).length === 0
}
