// Advanced types: unions, enums, tuples, literal types, type guards and
// utility types (Partial, Pick, Omit, Record, Readonly).

import { Student, students } from "./03-interfaces";

// String enum: a fixed set of named values.
export enum Department {
  CSE = "CSE",
  ECE = "ECE",
  EEE = "EEE",
  MECH = "MECH",
  CIVIL = "CIVIL",
}

// Numeric enum: values count up from 0 unless set.
export enum Grade {
  F,
  E,
  D,
  C,
  B,
  A,
}

// Union type: the value can be one of several types.
export type StudentId = number | string;

// Literal types restrict a value to exact options.
export type Result = "Pass" | "Fail";

// Tuple: fixed length array with a type per position.
export type MarksEntry = [subject: string, marks: number];

export function describeId(id: StudentId): string {
  // typeof narrows the union inside each branch.
  return typeof id === "number" ? `Numeric id ${id}` : `Text id "${id}"`;
}

// Discriminated union: a shared literal field tells the shapes apart.
export type ApiResult =
  | { status: "success"; students: Student[] }
  | { status: "error"; message: string };

export function describeResult(result: ApiResult): string {
  switch (result.status) {
    case "success":
      return `Loaded ${result.students.length} students`;
    case "error":
      return `Failed: ${result.message}`;
  }
}

// Type guard: a function whose return type tells TypeScript the real type.
export function isStudent(value: unknown): value is Student {
  return (
    typeof value === "object" &&
    value !== null &&
    "studentId" in value &&
    "studentName" in value
  );
}

// Utility types build new types from existing ones.
export type StudentUpdate = Partial<Student>; // every property optional
export type StudentSummary = Pick<Student, "studentId" | "studentName" | "marks">;
export type NewStudent = Omit<Student, "studentId">; // for create requests
export type DepartmentCounts = Record<Department, number>;

export function countByDepartment(list: Student[]): DepartmentCounts {
  const counts: DepartmentCounts = {
    [Department.CSE]: 0,
    [Department.ECE]: 0,
    [Department.EEE]: 0,
    [Department.MECH]: 0,
    [Department.CIVIL]: 0,
  };
  for (const student of list) {
    const department = student.department as Department;
    if (department in counts) {
      counts[department] += 1;
    }
  }
  return counts;
}

export function runAdvancedDemo(): void {
  console.log("\n== 06. Advanced types ==");

  console.log(`Department.CSE = ${Department.CSE}`);
  console.log(`Grade.A = ${Grade.A}, Grade[5] = ${Grade[5]}`);
  console.log(describeId(3));
  console.log(describeId("STU-003"));

  const entry: MarksEntry = ["TypeScript", 95];
  console.log(`Tuple entry: ${entry[0]} -> ${entry[1]}`);

  const result: Result = "Pass";
  console.log(`Result literal: ${result}`);

  console.log(describeResult({ status: "success", students }));
  console.log(describeResult({ status: "error", message: "Gateway unavailable" }));

  const fromApi: unknown = students[0];
  if (isStudent(fromApi)) {
    console.log(`Type guard confirmed a Student: ${fromApi.studentName}`);
  }
  console.log(`isStudent("not a student") = ${isStudent("not a student")}`);

  const update: StudentUpdate = { marks: 96.0 };
  console.log(`Partial update: ${JSON.stringify(update)}`);

  const summary: StudentSummary = {
    studentId: 3,
    studentName: "Priya Nair",
    marks: 95.0,
  };
  console.log(`Pick summary: ${JSON.stringify(summary)}`);

  const newStudent: NewStudent = {
    studentName: "Kavya Iyer",
    department: Department.CSE,
    email: "kavya@example.com",
    marks: 85.0,
    university: "KL University",
  };
  console.log(`Omit new student (no id yet): ${newStudent.studentName}`);

  const counts = countByDepartment(students);
  console.log(`Record counts: CSE=${counts.CSE}, ECE=${counts.ECE}, MECH=${counts.MECH}`);

  const frozen: Readonly<Student> = students[0]!;
  console.log(`Readonly student: ${frozen.studentName} (properties cannot be reassigned)`);
}
