// Generics let one piece of code work with many types while keeping full
// type safety. <T> is a placeholder filled in at each use.

import { Course, Student, courses, students } from "./03-interfaces";

// Generic function: returns the first item, typed as whatever went in.
export function first<T>(items: T[]): T | undefined {
  return items[0];
}

// Generic interface for API responses, like the Spring Boot backend returns.
export interface ApiResponse<T> {
  success: boolean;
  message: string;
  data: T;
}

export function ok<T>(data: T, message: string = "OK"): ApiResponse<T> {
  return { success: true, message, data };
}

// Generic class: a small in-memory repository, similar in spirit to the
// Spring Data JPA repositories from the backend days. The constraint
// "T extends { id: number }" guarantees every item has a numeric id.
export class Repository<T extends { id: number }> {
  private items: T[] = [];

  add(item: T): T {
    this.items.push(item);
    return item;
  }

  findById(id: number): T | undefined {
    return this.items.find((item) => item.id === id);
  }

  findAll(): T[] {
    return [...this.items];
  }

  remove(id: number): boolean {
    const before = this.items.length;
    this.items = this.items.filter((item) => item.id !== id);
    return this.items.length < before;
  }

  get size(): number {
    return this.items.length;
  }
}

// Two type parameters, with a constraint on the key using keyof.
export function pick<T, K extends keyof T>(obj: T, key: K): T[K] {
  return obj[key];
}

export function runGenericsDemo(): void {
  console.log("\n== 05. Generics ==");

  const firstStudent = first(students); // T is Student
  const firstCourse = first(courses); // T is Course
  console.log(`First student: ${firstStudent?.studentName}`);
  console.log(`First course: ${firstCourse?.courseName}`);

  const studentResponse: ApiResponse<Student[]> = ok(students, "Students fetched");
  console.log(`ApiResponse<Student[]>: success=${studentResponse.success}, count=${studentResponse.data.length}`);

  const courseResponse = ok<Course>(courses[3]!, "Course fetched");
  console.log(`ApiResponse<Course>: ${courseResponse.data.courseName}`);

  interface StudentRow {
    id: number;
    name: string;
    marks: number;
  }
  const repository = new Repository<StudentRow>();
  repository.add({ id: 1, name: "Munna Kumar", marks: 92.5 });
  repository.add({ id: 3, name: "Priya Nair", marks: 95.0 });
  console.log(`Repository size: ${repository.size}`);
  console.log(`findById(3): ${repository.findById(3)?.name}`);
  console.log(`remove(1): ${repository.remove(1)}, size now ${repository.size}`);

  const priya = students[2]!;
  console.log(`pick(priya, "email"): ${pick(priya, "email")}`);
}
