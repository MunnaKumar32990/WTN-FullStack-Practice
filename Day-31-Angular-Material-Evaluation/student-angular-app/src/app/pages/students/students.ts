import { Component, OnInit, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { StudentList } from '../../components/student-list/student-list';
import { StudentDetails } from '../../components/student-details/student-details';
import { Panel } from '../../components/panel/panel';
import { Student } from '../../models/student';
import { StudentApi } from '../../services/student-api';

// Protected page: students are loaded from the REST API, with
// loading, error and empty states, search, create, edit and delete.
@Component({ selector: 'app-students', imports: [FormsModule, StudentList, StudentDetails, Panel],
  templateUrl: './students.html' })
export class Students implements OnInit {
  private readonly api = inject(StudentApi);
  protected readonly students = signal<Student[]>([]);
  protected readonly selected = signal<Student | null>(null);
  protected readonly loading = signal(true);
  protected readonly error = signal('');
  protected readonly message = signal('');
  protected searchText = '';
  // Create / edit form fields.
  protected form = { name: '', department: 'CSE', email: '', marks: 0 };
  protected editingId: number | null = null;

  ngOnInit(): void { this.load(); }
  protected load(): void {
    this.loading.set(true); this.error.set('');
    this.api.getStudents().subscribe({
      next: list => {
        this.students.set(list);
        this.selected.set(list[0] ?? null);
        this.loading.set(false);
      },
      error: () => {
        this.loading.set(false);
        this.error.set('Could not load students. Is the API gateway running at http://localhost:8080?');
      },
    });
  }
  protected filtered(): Student[] {
    const text = this.searchText.trim().toLowerCase();
    if (!text) return this.students();
    return this.students().filter(s =>
      s.name.toLowerCase().includes(text) || s.department.toLowerCase().includes(text));
  }
  protected onView(student: Student): void { this.selected.set(student); }
  protected onRemove(student: Student): void {
    this.api.deleteStudent(student.id).subscribe({
      next: () => {
        this.students.update(list => list.filter(s => s.id !== student.id));
        if (this.selected()?.id === student.id) this.selected.set(this.students()[0] ?? null);
        this.message.set(`${student.name} deleted through the API.`);
      },
      error: () => this.message.set(`Delete failed for ${student.name}.`),
    });
  }
  protected startEdit(student: Student): void {
    this.editingId = student.id;
    this.form = { name: student.name, department: student.department,
                  email: student.email, marks: student.marks };
  }
  protected submitForm(): void {
    const payload = { ...this.form, marks: Number(this.form.marks) };
    const request = this.editingId === null
      ? this.api.createStudent(payload)
      : this.api.updateStudent(this.editingId, payload);
    request.subscribe({
      next: saved => {
        this.message.set(this.editingId === null
          ? `${saved.name} created through the API with id ${saved.id}.`
          : `${saved.name} updated through the API.`);
        this.editingId = null;
        this.form = { name: '', department: 'CSE', email: '', marks: 0 };
        this.load();
      },
      error: err => this.message.set(
        err?.error?.message || 'Save failed. Check the values and that the backend is running.'),
    });
  }
}
