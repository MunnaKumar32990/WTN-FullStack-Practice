import { Component, input } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Student } from '../../models/student';
import { GradePipe } from '../../pipes/grade-pipe';
@Component({ selector: 'app-student-details', imports: [CommonModule, GradePipe], templateUrl: './student-details.html' })
export class StudentDetails {
  student = input<Student | null>(null);
  result(): string { const s = this.student(); return s && s.marks >= 50 ? 'Pass' : 'Fail'; }
}
