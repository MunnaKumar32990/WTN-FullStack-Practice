import { Component, OnInit, inject, signal } from '@angular/core';
import { Course, StudentApi } from '../../services/student-api';

@Component({ selector: 'app-courses', templateUrl: './courses.html' })
export class Courses implements OnInit {
  private readonly api = inject(StudentApi);
  protected readonly courses = signal<Course[]>([]);
  protected readonly loading = signal(true);
  protected readonly error = signal('');
  ngOnInit(): void { this.load(); }
  protected load(): void {
    this.loading.set(true); this.error.set('');
    this.api.getCourses().subscribe({
      next: list => { this.courses.set(list); this.loading.set(false); },
      error: () => {
        this.loading.set(false);
        this.error.set('Could not load courses. Is the API gateway running at http://localhost:8080?');
      },
    });
  }
}
