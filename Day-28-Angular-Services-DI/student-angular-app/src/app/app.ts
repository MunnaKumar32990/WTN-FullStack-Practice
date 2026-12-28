import { Component, ElementRef, OnDestroy, ViewChild, inject, signal } from '@angular/core';
import { Subscription } from 'rxjs';
import { FormsModule } from '@angular/forms';
import { CommonModule } from '@angular/common';
import { Header } from './components/header/header';
import { Footer } from './components/footer/footer';
import { Panel } from './components/panel/panel';
import { StudentList } from './components/student-list/student-list';
import { StudentDetails } from './components/student-details/student-details';
import { LifecycleDemo } from './components/lifecycle-demo/lifecycle-demo';
import { Student } from './models/student';
import { StudentService } from './services/student-service';
import { Logger } from './services/logger';

@Component({
  selector: 'app-root',
  imports: [CommonModule, FormsModule, Header, Footer, Panel, StudentList, StudentDetails, LifecycleDemo],
  templateUrl: './app.html',
  styleUrl: './app.css',
})
export class App implements OnDestroy {
  protected readonly title = signal('Student Management System');
  // Services are injected, not created with new: Angular supplies
  // the shared root instances. inject() is the modern style; the
  // logger below shows constructor injection for comparison.
  private readonly studentService = inject(StudentService);
  protected readonly students = signal<Student[]>([]);
  private readonly subscription: Subscription;

  constructor(protected readonly logger: Logger) {
    this.subscription = this.studentService.students$.subscribe(list => {
      this.students.set(list);
      if (!this.selected() && list.length) this.selected.set(list[0]);
    });
    this.logger.log('App: subscribed to StudentService.students$');
  }
  ngOnDestroy(): void { this.subscription.unsubscribe(); }
  protected searchText = '';
  protected readonly selected = signal<Student | null>(null);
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
    this.studentService.removeStudent(student.id);
    if (this.selected()?.id === student.id) this.selected.set(this.students()[0] ?? null);
    this.message.set(`${student.name} removed from the list.`);
  }
  protected restore(): void {
    this.studentService.restore();
    this.selected.set(this.students()[0] ?? null);
    this.message.set('Student list restored.');
  }
  protected addSample(): void {
    const created = this.studentService.addStudent({
      name: 'Kavya Iyer', department: 'CSE', email: 'kavya@example.com',
      marks: 85, enrolledOn: '2026-07-06', courseFee: 45000,
    });
    this.selected.set(created);
    this.message.set(`${created.name} added through StudentService with id ${created.id}.`);
  }
  protected clearSearch(): void { this.searchText = ''; }
  protected focusSearch(): void { this.searchBox?.nativeElement.focus(); }
  // Lifecycle demo controls.
  protected readonly showLifecycle = signal(true);
  protected lifecycleMessage = 'Hello lifecycle';
  protected readonly lifecycleCount = signal(0);
  protected onLifecycleDestroyed(text: string): void { this.message.set(text); }
}
