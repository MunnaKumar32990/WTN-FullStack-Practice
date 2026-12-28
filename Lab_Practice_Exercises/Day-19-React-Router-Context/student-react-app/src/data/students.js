// Mock student records for the home page. App loads them inside
// useEffect with a short timer to simulate fetching data, until
// the backend integration exercise connects the real API. The
// first two records match the students seeded in the backend
// services; the rest extend the list to five records.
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

export default students
