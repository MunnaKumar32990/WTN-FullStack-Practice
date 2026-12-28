import { Component, ElementRef, ViewChild, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { CommonModule } from '@angular/common';
import { Header } from './components/header/header';
import { Footer } from './components/footer/footer';
import { Panel } from './components/panel/panel';
import { StudentList } from './components/student-list/student-list';
import { StudentDetails } from './components/student-details/student-details';
import { LifecycleDemo } from './components/lifecycle-demo/lifecycle-demo';
import { STUDENTS, Student } from './models/student';

@Component({
  selector: 'app-root',
  imports: [CommonModule, FormsModule, Header, Footer, Panel, StudentList, StudentDetails, LifecycleDemo],
  templateUrl: './app.html',
  styleUrl: './app.css',
})
export class App {
  protected readonly title = signal('Student Management System');
  // The parent owns the list; children only receive it and emit events.
  protected readonly students = signal<Student[]>([...STUDENTS]);
  protected searchText = '';
  protected readonly selected = signal<Student | null>(STUDENTS[0]);
  protected readonly message = signal('');
  protected readonly today = new Date();

  // Direct reference to the search input element in the template.
  @ViewChild('searchBox') private searchBox?: ElementRef<HTMLInputElement>;

  protected filtered(): Student[] {
    const text = this.searchText.trim().toLowerCase();
    if (!text) return this.students();
    return this.students().filter(s =>
      s.name.toLowerCase().includes(text) || s.department.toLowerCase().includes(text));
  }
  protected averageMarks(): number {
    const list = this.students();
    return list.length ? list.reduce((sum, s) => sum + s.marks, 0) / list.length : 0;
  }
  protected topper(): Student | null {
    const list = this.students();
    return list.length ? list.reduce((best, s) => (s.marks > best.marks ? s : best), list[0]) : null;
  }
  // Event handlers for child outputs: siblings (list and details)
  // stay in sync because both read state held here in the parent.
  protected onView(student: Student): void {
    this.selected.set(student);
    this.message.set(`Showing details for ${student.name}.`);
  }
  protected onRemove(student: Student): void {
    this.students.update(list => list.filter(s => s.id !== student.id));
    if (this.selected()?.id === student.id) this.selected.set(this.students()[0] ?? null);
    this.message.set(`${student.name} removed from the list.`);
  }
  protected restore(): void {
    this.students.set([...STUDENTS]);
    this.selected.set(STUDENTS[0]);
    this.message.set('Student list restored.');
  }
  protected clearSearch(): void { this.searchText = ''; }
  protected focusSearch(): void { this.searchBox?.nativeElement.focus(); }
  // Lifecycle demo controls.
  protected readonly showLifecycle = signal(true);
  protected lifecycleMessage = 'Hello lifecycle';
  protected readonly lifecycleCount = signal(0);
  protected onLifecycleDestroyed(text: string): void { this.message.set(text); }
}
