// Sample records served by the Node HTTP server. They match
// the students and courses used in the React frontend, so the
// two halves of today's exercise show the same data. This file
// is a CommonJS module: it shares its values through
// module.exports and server.js loads them with require().

const students = [
  {
    id: 1,
    name: 'Munna Kumar',
    department: 'CSE',
    email: 'munna@example.com',
    marks: 92.5,
  },
  {
    id: 2,
    name: 'Ananya Sharma',
    department: 'ECE',
    email: 'ananya@example.com',
    marks: 88.0,
  },
  {
    id: 3,
    name: 'Priya Nair',
    department: 'CSE',
    email: 'priya@example.com',
    marks: 95.0,
  },
  {
    id: 4,
    name: 'Rahul Verma',
    department: 'MECH',
    email: 'rahul@example.com',
    marks: 76.5,
  },
  {
    id: 5,
    name: 'Sneha Reddy',
    department: 'CSE',
    email: 'sneha@example.com',
    marks: 90.0,
  },
]

const courses = [
  {
    id: 1,
    title: 'Java Programming',
    department: 'CSE',
    credits: 4,
    description: 'Core Java, collections and object-oriented design.',
  },
  {
    id: 2,
    title: 'Spring Boot',
    department: 'CSE',
    credits: 4,
    description: 'REST APIs, Spring Data JPA and microservices.',
  },
  {
    id: 3,
    title: 'React',
    department: 'CSE',
    credits: 3,
    description: 'Components, props, state, hooks, forms and routing.',
  },
  {
    id: 4,
    title: 'MySQL',
    department: 'CSE',
    credits: 3,
    description: 'Relational modelling, SQL queries and joins.',
  },
  {
    id: 5,
    title: 'Data Structures',
    department: 'CSE',
    credits: 4,
    description: 'Arrays, linked lists, trees, graphs and sorting.',
  },
  {
    id: 6,
    title: 'Digital Electronics',
    department: 'ECE',
    credits: 3,
    description: 'Logic gates, combinational and sequential circuits.',
  },
]

module.exports = { students, courses }
