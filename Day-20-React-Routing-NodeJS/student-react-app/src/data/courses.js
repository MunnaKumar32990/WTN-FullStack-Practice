// Course records for the Courses page. The first two match the
// courses seeded in the backend course-service; the rest cover
// the frontend topics from the React exercises.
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

export default courses
