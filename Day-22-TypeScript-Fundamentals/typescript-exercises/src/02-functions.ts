// Typed functions: parameter and return types, optional and default
// parameters, rest parameters, arrow functions and function types.

// Every parameter and the return value are typed.
export function calculatePercentage(obtained: number, maximum: number): number {
  return (obtained / maximum) * 100;
}

// Optional parameter marked with ?. It is number | undefined inside.
export function formatStudent(name: string, department?: string): string {
  return department ? `${name} (${department})` : name;
}

// Default parameter value is used when the argument is omitted.
export function greet(name: string, greeting: string = "Welcome"): string {
  return `${greeting}, ${name}!`;
}

// Rest parameters collect any number of arguments into a typed array.
export function averageMarks(...values: number[]): number {
  if (values.length === 0) return 0;
  return values.reduce((sum, value) => sum + value, 0) / values.length;
}

// Arrow function with types, the style used a lot in Angular and React code.
export const isPass = (marks: number): boolean => marks >= 50;

// A function type describes the shape of a callback.
export type MarksFormatter = (marks: number) => string;

export const marksWithGrade: MarksFormatter = (marks) =>
  `${marks.toFixed(1)} marks`;

export function applyToMarks(values: number[], formatter: MarksFormatter): string[] {
  return values.map(formatter);
}

// Function overloads: one implementation, several call signatures.
export function findStudent(id: number): string;
export function findStudent(name: string): string;
export function findStudent(idOrName: number | string): string {
  return typeof idOrName === "number"
    ? `Looking up student by id ${idOrName}`
    : `Looking up student by name "${idOrName}"`;
}

export function runFunctionsDemo(): void {
  console.log("\n== 02. Functions ==");
  console.log(`Percentage 277/300: ${calculatePercentage(277, 300).toFixed(2)}%`);
  console.log(formatStudent("Munna Kumar", "CSE"));
  console.log(formatStudent("Ananya Sharma"));
  console.log(greet("Priya Nair"));
  console.log(greet("Rahul Verma", "Hello"));
  console.log(`Average of 90, 80, 70: ${averageMarks(90, 80, 70).toFixed(2)}`);
  console.log(`isPass(92.5) = ${isPass(92.5)}, isPass(40) = ${isPass(40)}`);
  console.log(`Formatted: ${applyToMarks([92.5, 88], marksWithGrade).join(" | ")}`);
  console.log(findStudent(3));
  console.log(findStudent("Priya Nair"));
}
