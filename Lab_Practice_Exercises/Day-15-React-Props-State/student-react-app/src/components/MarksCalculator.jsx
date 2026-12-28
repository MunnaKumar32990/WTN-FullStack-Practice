import { useState } from 'react'
import { calculateMarks } from '../utils/marks.js'

const subjects = ['Java', 'Spring Boot', 'React']

// MarksCalculator component: one state value per subject input.
// Every keystroke updates state, the component re-renders, and
// the total, percentage, grade and result are calculated again
// from the current inputs, so the result updates live.
function MarksCalculator() {
  const [subjectMarks, setSubjectMarks] = useState(['', '', ''])

  function handleChange(index, value) {
    // Build a new array instead of changing the old one, so React
    // sees a new state value and re-renders.
    const updated = subjectMarks.map((mark, i) =>
      i === index ? value : mark,
    )
    setSubjectMarks(updated)
  }

  const result = calculateMarks(subjectMarks)

  return (
    <section className="marks-calculator-panel">
      <h2>Marks Calculator</h2>
      <p>Enter marks out of 100 for each subject.</p>
      <div className="marks-inputs">
        {subjects.map((subject, index) => (
          <label key={subject} className="marks-input">
            {subject}
            <input
              type="number"
              min="0"
              max="100"
              value={subjectMarks[index]}
              onChange={(event) => handleChange(index, event.target.value)}
              placeholder="0 - 100"
            />
          </label>
        ))}
      </div>
      {result ? (
        <dl className="student-details marks-result">
          <div>
            <dt>Total</dt>
            <dd>
              {result.total} / {result.maxTotal}
            </dd>
          </div>
          <div>
            <dt>Percentage</dt>
            <dd>{result.percentage.toFixed(2)}%</dd>
          </div>
          <div>
            <dt>Grade</dt>
            <dd>{result.grade}</dd>
          </div>
          <div>
            <dt>Result</dt>
            <dd>{result.result}</dd>
          </div>
        </dl>
      ) : (
        <p className="marks-empty">
          Enter at least one subject mark to see the result.
        </p>
      )}
    </section>
  )
}

export default MarksCalculator
