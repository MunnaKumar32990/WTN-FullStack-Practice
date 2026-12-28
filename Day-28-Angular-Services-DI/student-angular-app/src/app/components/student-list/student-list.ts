import { Component, EventEmitter, Input, Output } from '@angular/core';
import { Student } from '../../models/student';
import { StudentCard } from '../student-card/student-card';

@Component({ selector: 'app-student-list', imports: [StudentCard], templateUrl: './student-list.html' })
export class StudentList {
  @Input() students: Student[] = [];
  @Input() selectedId: number | null = null;
  @Output() view = new EventEmitter<Student>();
  @Output() remove = new EventEmitter<Student>();
}
