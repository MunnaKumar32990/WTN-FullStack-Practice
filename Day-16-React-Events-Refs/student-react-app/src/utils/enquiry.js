// Validation for the enquiry form. Returns an error message, or
// an empty string when the enquiry is valid.
export function validateEnquiry(name, message) {
  if (name.trim() === '') {
    return 'Please enter your name.'
  }
  if (message.trim() === '') {
    return 'Please enter a message.'
  }
  return ''
}
