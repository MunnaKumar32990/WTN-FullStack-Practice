// NodeJS basics: running JavaScript outside the browser.
// Run it with:  node hello.js
//
// There is no DOM here - no document, no window. Instead Node
// gives the script process (arguments, environment), console,
// timers, and built-in modules loaded with require().

const os = require('node:os')

const studentName = 'Munna Kumar'
const subjects = ['Java', 'Spring Boot', 'React', 'NodeJS']

function greet(name) {
  return `Hello, ${name}! Welcome to NodeJS.`
}

console.log(greet(studentName))
console.log(`Node version: ${process.version}`)
console.log(`Platform: ${os.platform()} (${os.arch()})`)
console.log(`Subjects: ${subjects.join(', ')}`)

// Arrow functions and array methods work the same as in the
// browser, because both run the same JavaScript language.
const upperSubjects = subjects.map((subject) => subject.toUpperCase())
console.log(`Subjects (upper case): ${upperSubjects.join(', ')}`)

// setTimeout is asynchronous: this line is scheduled and the
// script keeps going. The event loop runs the callback after
// the delay, which is why "Timer finished" prints last even
// though it is written before the final console.log.
setTimeout(() => {
  console.log('Timer finished after 500 ms (event loop at work).')
}, 500)

console.log('Script reached the end - the timer is still pending.')
