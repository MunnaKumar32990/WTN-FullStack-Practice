// Basic types: string, number, boolean, arrays, any, unknown, void, never.
// The type annotation after the variable name is checked at compile time.

export function runTypesDemo(): void {
  console.log("== 01. Basic types ==");

  const studentName: string = "Munna Kumar";
  const studentId: number = 1;
  const marks: number = 92.5;
  const isEnrolled: boolean = true;

  // Array types can be written two ways; both mean the same thing.
  const subjects: string[] = ["Java", "Spring Boot", "React"];
  const subjectMarks: Array<number> = [92, 90, 95];

  console.log(`Student #${studentId}: ${studentName}, marks ${marks}, enrolled: ${isEnrolled}`);
  console.log(`Subjects: ${subjects.join(", ")}`);
  console.log(`Subject marks: ${subjectMarks.join(", ")}`);

  // Type inference: no annotation needed, TypeScript works the type out.
  const university = "KL University"; // inferred as string
  const graduationYear = 2027; // inferred as number
  console.log(`${university}, graduating ${graduationYear}`);

  // any switches type checking off for that value - avoid it where possible.
  let legacyValue: any = "from an old JavaScript file";
  legacyValue = 42; // allowed, but nothing checks this
  console.log(`any value now holds: ${legacyValue}`);

  // unknown is the safe version of any: check the type before using it.
  const apiValue: unknown = "Priya Nair";
  if (typeof apiValue === "string") {
    console.log(`unknown narrowed to string: ${apiValue.toUpperCase()}`);
  }

  // null and undefined are their own types under strict mode.
  let mentor: string | null = null;
  mentor = "Dr. Sharma";
  console.log(`Mentor: ${mentor}`);

  console.log(`Total of subject marks: ${totalMarks(subjectMarks)}`);
  console.log(`Grade for ${marks}: ${gradeFor(marks)}`);
}

// A function that returns nothing has the void type.
function logLine(message: string): void {
  console.log(message);
}

// never means the function never returns normally (it always throws).
function fail(message: string): never {
  throw new Error(message);
}

export function totalMarks(values: number[]): number {
  return values.reduce((sum, value) => sum + value, 0);
}

export function gradeFor(marks: number): string {
  if (marks < 0 || marks > 100) {
    fail(`Marks must be between 0 and 100, got ${marks}`);
  }
  if (marks >= 90) return "A";
  if (marks >= 80) return "B";
  if (marks >= 70) return "C";
  if (marks >= 60) return "D";
  if (marks >= 50) return "E";
  return "F";
}

export { logLine };
