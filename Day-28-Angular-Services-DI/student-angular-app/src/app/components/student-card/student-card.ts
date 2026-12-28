import { Component, EventEmitter, Input, Output } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Student, gradeFor } from '../../models/student';
import { GradePipe } from '../../pipes/grade-pipe';
import { Highlight } from '../../directives/highlight';

@Component({ selector: 'app-student-card', imports: [CommonModule, GradePipe, Highlight],
  templateUrl: './student-card.html', styleUrl: './student-card.css' })
export class StudentCard {
  // Data comes down from the parent through inputs...
  @Input({ required: true }) student!: Student;
  @Input() selected = false;
  // ...and events go back up through outputs.
  @Output() view = new EventEmitter<Student>();
  @Output() remove = new EventEmitter<Student>();
  grade(): string { return gradeFor(this.student.marks); }
}
