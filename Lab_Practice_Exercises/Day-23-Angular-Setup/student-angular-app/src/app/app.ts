import { Component, signal } from '@angular/core';

@Component({
  imports: [],
  selector: 'app-root',
  styleUrl: './app.css',
  templateUrl: './app.html',
})
export class App {
  protected readonly title = signal('Student Management System');

  // Student information shown on the welcome card.
  protected readonly studentName = 'Munna Kumar';
  protected readonly department = 'Computer Science and Engineering (Honors)';
  protected readonly university = 'KL University';
  protected readonly programme = 'B.Tech, graduating 2027';
  protected readonly focusArea = 'Backend engineering and AI integration';
}
