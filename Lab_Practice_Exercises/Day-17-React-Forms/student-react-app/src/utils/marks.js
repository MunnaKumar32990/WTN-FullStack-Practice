// Marks helpers shared by StudentCard and the submitted-student panel.
// Keeping the calculation in one place means the grade shown on a
// card and the grade after registration follow the same rule.

// Grade for a percentage: A from 90, B from 80, C from 70,
// D from 60, E from 50, otherwise F.
export function gradeFor(percentage) {
  if (percentage >= 90) return 'A'
  if (percentage >= 80) return 'B'
  if (percentage >= 70) return 'C'
  if (percentage >= 60) return 'D'
  if (percentage >= 50) return 'E'
  return 'F'
}

// Pass means 50 percent or more.
export function resultFor(percentage) {
  return percentage >= 50 ? 'Pass' : 'Fail'
}

// Total, percentage, grade and result for a list of subject marks.
// Empty or non-numeric entries are ignored, so a caller can
// show a live result while a field is still blank. Returns null
// when there is nothing valid to calculate yet.
export function calculateMarks(subjectMarks) {
  const valid = subjectMarks
    .filter((value) => value !== '' && value !== null && value !== undefined)
    .map((value) => Number(value))
    .filter((value) => Number.isFinite(value))

  if (valid.length === 0) {
    return null
  }

  const total = valid.reduce((sum, value) => sum + value, 0)
  const maxTotal = valid.length * 100
  const percentage = (total / maxTotal) * 100

  return {
    subjectsCounted: valid.length,
    total,
    maxTotal,
    percentage,
    grade: gradeFor(percentage),
    result: resultFor(percentage),
  }
}
