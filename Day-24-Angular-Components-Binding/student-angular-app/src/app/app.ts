import { Component, computed, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Header } from './components/header/header';
import { Footer } from './components/footer/footer';
import { StudentList } from './components/student-list/student-list';
import { StudentDetails } from './components/student-details/student-details';
import { STUDENTS, Student } from './models/student';

@Component({
  selector: 'app-root',
  imports: [FormsModule, Header, Footer, StudentList, StudentDetails],
  templateUrl: './app.html',
  styleUrl: './app.css',
})
export class App {
  protected readonly title = signal('Student Management System');
  protected readonly students = STUDENTS;
  // Two-way bound to the search box with [(ngModel)].
  protected searchText = '';
  protected readonly selected = signal<Student | null>(STUDENTS[0]);
  protected readonly imageAlt = 'Student Management System logo placeholder';
  protected readonly logoInitials = 'SMS';

  protected filtered(): Student[] {
    const text = this.searchText.trim().toLowerCase();
    if (!text) return this.students;
    return this.students.filter(s =>
      s.name.toLowerCase().includes(text) || s.department.toLowerCase().includes(text));
  }
  protected onView(student: Student): void { this.selected.set(student); }
  protected clearSearch(): void { this.searchText = ''; }
}
