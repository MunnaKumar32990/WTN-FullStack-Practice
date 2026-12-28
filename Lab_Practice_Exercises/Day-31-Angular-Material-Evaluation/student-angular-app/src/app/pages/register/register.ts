import { Component, inject, signal } from '@angular/core';
import { FormBuilder, FormsModule, ReactiveFormsModule, Validators } from '@angular/forms';
import { Panel } from '../../components/panel/panel';
import { StudentService } from '../../services/student-service';
import { EMAIL_PATTERN, marksRange } from '../../validators/student-validators';
import { Student } from '../../models/student';

// The same registration form built both ways: template-driven
// (ngModel in the template) and reactive (FormGroup in the class).
@Component({ selector: 'app-register', imports: [FormsModule, ReactiveFormsModule, Panel],
  templateUrl: './register.html' })
export class Register {
  private readonly fb = inject(FormBuilder);
  private readonly studentService = inject(StudentService);
  protected readonly submitted = signal<Student | null>(null);
  protected readonly message = signal('');

  // Template-driven model.
  protected templateModel = { name: '', department: '', email: '', marks: null as number | null };

  // Reactive form: structure and validators live in the class.
  protected readonly reactiveForm = this.fb.group({
    name: ['', [Validators.required, Validators.minLength(3)]],
    department: ['', Validators.required],
    email: ['', [Validators.required, Validators.pattern(EMAIL_PATTERN)]],
    marks: [null as number | null, [Validators.required, marksRange]],
  });

  protected submitTemplate(): void {
    const created = this.studentService.addStudent({
      name: this.templateModel.name.trim(),
      department: this.templateModel.department,
      email: this.templateModel.email.trim(),
      marks: Number(this.templateModel.marks),
      enrolledOn: new Date().toISOString().slice(0, 10),
      courseFee: 45000,
    });
    this.submitted.set(created);
    this.message.set(`Registered through the template-driven form with id ${created.id}.`);
    this.templateModel = { name: '', department: '', email: '', marks: null };
  }
  protected submitReactive(): void {
    if (this.reactiveForm.invalid) {
      this.reactiveForm.markAllAsTouched();
      return;
    }
    const value = this.reactiveForm.getRawValue();
    const created = this.studentService.addStudent({
      name: value.name!.trim(), department: value.department!,
      email: value.email!.trim(), marks: Number(value.marks),
      enrolledOn: new Date().toISOString().slice(0, 10), courseFee: 45000,
    });
    this.submitted.set(created);
    this.message.set(`Registered through the reactive form with id ${created.id}.`);
    this.reactiveForm.reset({ name: '', department: '', email: '', marks: null });
  }
  protected fieldError(field: string): string {
    const control = this.reactiveForm.get(field);
    if (!control || !control.touched || control.valid) return '';
    if (control.hasError('required')) return 'This field is required.';
    if (control.hasError('minlength')) return 'Enter at least 3 characters.';
    if (control.hasError('pattern')) return 'Enter a valid email address.';
    if (control.hasError('marksNumber')) return 'Marks must be a number.';
    if (control.hasError('marksRange')) return 'Marks must be between 0 and 100.';
    return 'Invalid value.';
  }
}
