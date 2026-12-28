import { AbstractControl, ValidationErrors } from '@angular/forms';

// Custom validator: marks must be a number between 0 and 100.
export function marksRange(control: AbstractControl): ValidationErrors | null {
  const value = control.value;
  if (value === null || value === '') return null; // required handles empty
  const marks = Number(value);
  if (Number.isNaN(marks)) return { marksNumber: true };
  if (marks < 0 || marks > 100) return { marksRange: { actual: marks } };
  return null;
}
export const EMAIL_PATTERN = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
