import { Pipe, PipeTransform } from '@angular/core';
import { gradeFor } from '../models/student';

// Turns marks into a grade label, e.g. {{ 92.5 | grade }} -> "A (Excellent)".
@Pipe({ name: 'grade' })
export class GradePipe implements PipeTransform {
  transform(marks: number): string {
    const grade = gradeFor(marks);
    const remark = grade === 'A' ? 'Excellent' : grade === 'B' ? 'Very good'
      : grade === 'C' ? 'Good' : grade === 'F' ? 'Needs improvement' : 'Average';
    return `${grade} (${remark})`;
  }
}
