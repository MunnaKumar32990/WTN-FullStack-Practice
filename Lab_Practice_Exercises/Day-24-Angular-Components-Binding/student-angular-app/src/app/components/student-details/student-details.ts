import { Component, input } from '@angular/core';
import { Student, gradeFor } from '../../models/student';
@Component({ selector: 'app-student-details', templateUrl: './student-details.html' })
export class StudentDetails {
  student = input<Student | null>(null);
  grade(): string { const s = this.student(); return s ? gradeFor(s.marks) : ''; }
  result(): string { const s = this.student(); return s && s.marks >= 50 ? 'Pass' : 'Fail'; }
}
