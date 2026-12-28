export interface Student {
  id: number;
  name: string;
  department: string;
  email: string;
  marks: number;
}

export const STUDENTS: Student[] = [
  { id: 1, name: 'Munna Kumar', department: 'CSE', email: 'munna@example.com', marks: 92.5 },
  { id: 2, name: 'Ananya Sharma', department: 'ECE', email: 'ananya@example.com', marks: 88 },
  { id: 3, name: 'Priya Nair', department: 'CSE', email: 'priya@example.com', marks: 95 },
  { id: 4, name: 'Rahul Verma', department: 'MECH', email: 'rahul@example.com', marks: 76.5 },
  { id: 5, name: 'Sneha Reddy', department: 'CSE', email: 'sneha@example.com', marks: 90 },
];

export function gradeFor(marks: number): string {
  if (marks >= 90) return 'A';
  if (marks >= 80) return 'B';
  if (marks >= 70) return 'C';
  if (marks >= 60) return 'D';
  if (marks >= 50) return 'E';
  return 'F';
}
