import { Injectable, inject } from '@angular/core';
import { BehaviorSubject, Observable } from 'rxjs';
import { STUDENTS, Student } from '../models/student';
import { Logger } from './logger';

// Owns the student data so components stay focused on the screen.
// providedIn: 'root' makes it a single shared instance (singleton).
@Injectable({ providedIn: 'root' })
export class StudentService {
  private readonly logger = inject(Logger);
  private readonly studentsSubject = new BehaviorSubject<Student[]>([...STUDENTS]);

  // Components subscribe to this stream; it always emits the latest list.
  readonly students$: Observable<Student[]> = this.studentsSubject.asObservable();

  snapshot(): Student[] { return this.studentsSubject.value; }

  addStudent(student: Omit<Student, 'id'>): Student {
    const nextId = Math.max(0, ...this.snapshot().map(s => s.id)) + 1;
    const created = { ...student, id: nextId };
    this.studentsSubject.next([...this.snapshot(), created]);
    this.logger.log(`StudentService: added ${created.name} with id ${created.id}`);
    return created;
  }
  removeStudent(id: number): void {
    const removed = this.snapshot().find(s => s.id === id);
    this.studentsSubject.next(this.snapshot().filter(s => s.id !== id));
    if (removed) this.logger.log(`StudentService: removed ${removed.name}`);
  }
  restore(): void {
    this.studentsSubject.next([...STUDENTS]);
    this.logger.log('StudentService: list restored to the original 5 students');
  }
  search(text: string): Student[] {
    const query = text.trim().toLowerCase();
    if (!query) return this.snapshot();
    return this.snapshot().filter(s =>
      s.name.toLowerCase().includes(query) || s.department.toLowerCase().includes(query));
  }
}
