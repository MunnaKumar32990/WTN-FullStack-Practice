export interface Student {
  id: number;
  name: string;
  department: string;
  email: string;
  marks: number;
  enrolledOn: string;
  courseFee: number;
}

export const STUDENTS: Student[] = [
  { id: 1, name: 'Munna Kumar', department: 'CSE', email: 'munna@example.com', marks: 92.5, enrolledOn: '2026-07-01', courseFee: 45000 },
  { id: 2, name: 'Ananya Sharma', department: 'ECE', email: 'ananya@example.com', marks: 88, enrolledOn: '2026-07-03', courseFee: 42000 },
  { id: 3, name: 'Priya Nair', department: 'CSE', email: 'priya@example.com', marks: 95, enrolledOn: '2026-07-02', courseFee: 45000 },
  { id: 4, name: 'Rahul Verma', department: 'MECH', email: 'rahul@example.com', marks: 76.5, enrolledOn: '2026-07-05', courseFee: 38000 },
  { id: 5, name: 'Sneha Reddy', department: 'CSE', email: 'sneha@example.com', marks: 90, enrolledOn: '2026-07-04', courseFee: 45000 },
];

export function gradeFor(marks: number): string {
  if (marks >= 90) return 'A';
  if (marks >= 80) return 'B';
  if (marks >= 70) return 'C';
  if (marks >= 60) return 'D';
  if (marks >= 50) return 'E';
  return 'F';
}
