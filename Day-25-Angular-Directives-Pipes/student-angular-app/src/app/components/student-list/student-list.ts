import { Component, input, output } from '@angular/core';
import { Student } from '../../models/student';
import { StudentCard } from '../student-card/student-card';

@Component({ selector: 'app-student-list', imports: [StudentCard], templateUrl: './student-list.html' })
export class StudentList {
  students = input<Student[]>([]);
  selectedId = input<number | null>(null);
  view = output<Student>();
}
