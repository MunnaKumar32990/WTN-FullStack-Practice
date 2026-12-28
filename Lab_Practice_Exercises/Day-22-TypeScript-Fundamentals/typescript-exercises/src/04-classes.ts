// Classes with access modifiers (public, private, protected), parameter
// properties, getters, static members, inheritance and implements.

import { Student } from "./03-interfaces";

export interface Reportable {
  report(): string;
}

export class StudentRecord implements Reportable {
  // Static member belongs to the class, not to each object.
  static readonly passMarks = 50;

  // Parameter properties: declaring the modifier in the constructor
  // creates and assigns the field in one step.
  constructor(
    public studentId: number,
    public studentName: string,
    public department: string,
    protected email: string,
    private marksValue: number,
  ) {}

  // Getter and setter control access to the private field.
  get marks(): number {
    return this.marksValue;
  }

  set marks(value: number) {
    if (value < 0 || value > 100) {
      throw new Error(`Marks must be between 0 and 100, got ${value}`);
    }
    this.marksValue = value;
  }

  get result(): string {
    return this.marksValue >= StudentRecord.passMarks ? "Pass" : "Fail";
  }

  // Protected members are visible to subclasses, private ones are not.
  protected contactLine(): string {
    return `Contact: ${this.email}`;
  }

  report(): string {
    return `#${this.studentId} ${this.studentName} (${this.department}) - ${this.marksValue} marks, ${this.result}`;
  }

  static fromStudent(student: Student): StudentRecord {
    return new StudentRecord(
      student.studentId,
      student.studentName,
      student.department,
      student.email,
      student.marks,
    );
  }
}

// Inheritance: GraduateStudent extends StudentRecord and overrides report().
export class GraduateStudent extends StudentRecord {
  constructor(
    studentId: number,
    studentName: string,
    department: string,
    email: string,
    marks: number,
    public thesisTopic: string,
  ) {
    super(studentId, studentName, department, email, marks);
  }

  override report(): string {
    return `${super.report()} | Thesis: ${this.thesisTopic} | ${this.contactLine()}`;
  }
}

// Abstract class: cannot be created directly, subclasses fill in the gaps.
export abstract class Person {
  constructor(public fullName: string) {}
  abstract role(): string;
  introduce(): string {
    return `I am ${this.fullName}, a ${this.role()}.`;
  }
}

export class Teacher extends Person {
  role(): string {
    return "teacher";
  }
}

export function runClassesDemo(): void {
  console.log("\n== 04. Classes ==");

  const munna = new StudentRecord(1, "Munna Kumar", "CSE", "munna@example.com", 92.5);
  console.log(munna.report());

  munna.marks = 94.0; // goes through the setter validation
  console.log(`After update: ${munna.report()}`);

  try {
    munna.marks = 150;
  } catch (error) {
    console.log(`Setter rejected invalid marks: ${(error as Error).message}`);
  }

  const graduate = new GraduateStudent(
    6,
    "Kavya Iyer",
    "CSE",
    "kavya@example.com",
    89.0,
    "Event-driven microservices",
  );
  console.log(graduate.report());

  const teacher = new Teacher("Dr. Sharma");
  console.log(teacher.introduce());
  console.log(`Pass marks for every student: ${StudentRecord.passMarks}`);
}
