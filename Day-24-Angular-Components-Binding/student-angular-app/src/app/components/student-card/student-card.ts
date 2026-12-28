import { Component, input, output } from '@angular/core';
import { Student, gradeFor } from '../../models/student';

@Component({ selector: 'app-student-card', templateUrl: './student-card.html', styleUrl: './student-card.css' })
export class StudentCard {
  student = input.required<Student>();
  selected = input(false);
  view = output<Student>();
  grade(): string { return gradeFor(this.student().marks); }
  gradeClass(): string { return 'grade grade-' + this.grade().toLowerCase(); }
  barWidth(): string { return this.student().marks + '%'; }
}
