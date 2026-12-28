import { Component, input, output } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Student, gradeFor } from '../../models/student';
import { GradePipe } from '../../pipes/grade-pipe';
import { Highlight } from '../../directives/highlight';

@Component({ selector: 'app-student-card', imports: [CommonModule, GradePipe, Highlight],
  templateUrl: './student-card.html', styleUrl: './student-card.css' })
export class StudentCard {
  student = input.required<Student>();
  selected = input(false);
  view = output<Student>();
  grade(): string { return gradeFor(this.student().marks); }
}
