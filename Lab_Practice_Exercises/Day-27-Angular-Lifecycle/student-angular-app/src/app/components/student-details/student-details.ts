import { Component, Input } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Student } from '../../models/student';
import { GradePipe } from '../../pipes/grade-pipe';
@Component({ selector: 'app-student-details', imports: [CommonModule, GradePipe], templateUrl: './student-details.html' })
export class StudentDetails {
  @Input() student: Student | null = null;
  result(): string { return this.student && this.student.marks >= 50 ? 'Pass' : 'Fail'; }
}
