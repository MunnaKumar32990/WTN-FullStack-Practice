// Interfaces describe the shape of an object. They exist only at compile
// time and are removed from the JavaScript output.

export interface Student {
  studentId: number;
  studentName: string;
  department: string;
  email: string;
  marks: number;
  // Optional property: may be present or absent.
  phone?: string;
  // Readonly property: can be set when the object is created, not after.
  readonly university: string;
}

export interface Course {
  courseId: number;
  courseName: string;
  credits: number;
  instructor?: string;
}

// Interfaces can extend other interfaces.
export interface EnrolledStudent extends Student {
  courseIds: number[];
}

// An interface can also describe a function signature.
export interface StudentPrinter {
  (student: Student): string;
}

export const printStudent: StudentPrinter = (student) =>
  `#${student.studentId} ${student.studentName} - ${student.department}, ${student.marks} marks`;

export const students: Student[] = [
  { studentId: 1, studentName: "Munna Kumar", department: "CSE", email: "munna@example.com", marks: 92.5, university: "KL University" },
  { studentId: 2, studentName: "Ananya Sharma", department: "ECE", email: "ananya@example.com", marks: 88.0, phone: "9000000002", university: "KL University" },
  { studentId: 3, studentName: "Priya Nair", department: "CSE", email: "priya@example.com", marks: 95.0, university: "KL University" },
  { studentId: 4, studentName: "Rahul Verma", department: "MECH", email: "rahul@example.com", marks: 76.5, university: "KL University" },
  { studentId: 5, studentName: "Sneha Reddy", department: "CSE", email: "sneha@example.com", marks: 90.0, university: "KL University" },
];

export const courses: Course[] = [
  { courseId: 1, courseName: "Java Programming", credits: 4, instructor: "Dr. Sharma" },
  { courseId: 2, courseName: "Spring Boot", credits: 4 },
  { courseId: 3, courseName: "React", credits: 3 },
  { courseId: 4, courseName: "TypeScript", credits: 3 },
];

export function topperOf(list: Student[]): Student | undefined {
  return [...list].sort((a, b) => b.marks - a.marks)[0];
}

export function runInterfacesDemo(): void {
  console.log("\n== 03. Interfaces ==");
  for (const student of students) {
    console.log(printStudent(student));
  }

  const enrolled: EnrolledStudent = { ...students[0]!, courseIds: [1, 2, 4] };
  console.log(`${enrolled.studentName} is enrolled in courses ${enrolled.courseIds.join(", ")}`);

  for (const course of courses) {
    const instructor = course.instructor ?? "To be announced";
    console.log(`Course ${course.courseId}: ${course.courseName} (${course.credits} credits, ${instructor})`);
  }

  const topper = topperOf(students);
  if (topper) {
    console.log(`Topper: ${topper.studentName} with ${topper.marks} marks`);
  }
}
