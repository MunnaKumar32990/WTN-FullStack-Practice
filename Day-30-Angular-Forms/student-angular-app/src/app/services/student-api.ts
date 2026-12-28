import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, map } from 'rxjs';
import { environment } from '../../environments/environment';
import { Student } from '../models/student';

// Shape returned by the Spring Boot student-service.
interface StudentDto {
  studentId: number;
  studentName: string;
  department: string;
  email: string;
  marks: number;
}
export interface Course {
  id: number;
  name: string;
  credits: number;
}
interface CourseDto { courseId: number; courseName: string; credits: number; }

function toStudent(dto: StudentDto): Student {
  return {
    id: dto.studentId, name: dto.studentName, department: dto.department,
    email: dto.email, marks: dto.marks, enrolledOn: '', courseFee: 0,
  };
}
function toDto(student: Omit<Student, 'id' | 'enrolledOn' | 'courseFee'>): Omit<StudentDto, 'studentId'> {
  return { studentName: student.name, department: student.department,
           email: student.email, marks: student.marks };
}

// REST calls to the API gateway (Day 9 onwards): /api/students,
// /api/courses, /api/marks. The gateway routes each path to the
// matching microservice.
@Injectable({ providedIn: 'root' })
export class StudentApi {
  private readonly http = inject(HttpClient);
  private readonly base = environment.apiBaseUrl;

  getStudents(): Observable<Student[]> {
    return this.http.get<StudentDto[]>(`${this.base}/students`)
      .pipe(map(list => list.map(toStudent)));
  }
  getStudent(id: number): Observable<Student> {
    return this.http.get<StudentDto>(`${this.base}/students/${id}`).pipe(map(toStudent));
  }
  createStudent(student: Omit<Student, 'id' | 'enrolledOn' | 'courseFee'>): Observable<Student> {
    return this.http.post<StudentDto>(`${this.base}/students`, toDto(student)).pipe(map(toStudent));
  }
  updateStudent(id: number, student: Omit<Student, 'id' | 'enrolledOn' | 'courseFee'>): Observable<Student> {
    return this.http.put<StudentDto>(`${this.base}/students/${id}`, toDto(student)).pipe(map(toStudent));
  }
  deleteStudent(id: number): Observable<void> {
    return this.http.delete<void>(`${this.base}/students/${id}`);
  }
  getCourses(): Observable<Course[]> {
    return this.http.get<CourseDto[]>(`${this.base}/courses`)
      .pipe(map(list => list.map(c => ({ id: c.courseId, name: c.courseName, credits: c.credits }))));
  }
}
