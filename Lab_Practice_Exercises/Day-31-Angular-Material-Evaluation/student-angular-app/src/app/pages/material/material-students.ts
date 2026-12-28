import { AfterViewInit, Component, OnDestroy, ViewChild, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatCardModule } from '@angular/material/card';
import { MatDialog } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatPaginator, MatPaginatorModule } from '@angular/material/paginator';
import { MatSelectModule } from '@angular/material/select';
import { MatSnackBar } from '@angular/material/snack-bar';
import { MatSort, MatSortModule } from '@angular/material/sort';
import { MatTableDataSource, MatTableModule } from '@angular/material/table';
import { Subscription } from 'rxjs';
import { Student, gradeFor } from '../../models/student';
import { StudentService } from '../../services/student-service';
import { ConfirmDialog } from './confirm-dialog';

// Angular Material evaluation page: toolbar/card/table with
// sorting, filtering and pagination, form fields, a confirmation
// dialog and snack-bar feedback, over the Day 28 StudentService.
@Component({
  selector: 'app-material-students',
  imports: [FormsModule, MatButtonModule, MatCardModule, MatFormFieldModule,
    MatInputModule, MatPaginatorModule, MatSelectModule, MatSortModule, MatTableModule],
  templateUrl: './material-students.html',
})
export class MaterialStudents implements AfterViewInit, OnDestroy {
  private readonly studentService = inject(StudentService);
  private readonly dialog = inject(MatDialog);
  private readonly snackBar = inject(MatSnackBar);
  private readonly subscription: Subscription;

  protected readonly columns = ['id', 'name', 'department', 'email', 'marks', 'grade', 'actions'];
  protected readonly dataSource = new MatTableDataSource<Student>([]);
  protected readonly total = signal(0);
  protected filterText = '';
  protected department = 'ALL';

  @ViewChild(MatPaginator) private paginator?: MatPaginator;
  @ViewChild(MatSort) private sort?: MatSort;

  constructor() {
    this.dataSource.filterPredicate = (student, filter) => {
      const [text, dept] = filter.split('|');
      const matchesText = !text || student.name.toLowerCase().includes(text)
        || student.email.toLowerCase().includes(text);
      const matchesDept = dept === 'ALL' || student.department === dept;
      return matchesText && matchesDept;
    };
    this.subscription = this.studentService.students$.subscribe(list => {
      this.dataSource.data = list;
      this.total.set(list.length);
    });
  }
  ngAfterViewInit(): void {
    this.dataSource.paginator = this.paginator ?? null;
    this.dataSource.sort = this.sort ?? null;
  }
  ngOnDestroy(): void { this.subscription.unsubscribe(); }

  protected applyFilter(): void {
    this.dataSource.filter = `${this.filterText.trim().toLowerCase()}|${this.department}`;
    this.dataSource.paginator?.firstPage();
  }
  protected grade(student: Student): string { return gradeFor(student.marks); }
  protected confirmDelete(student: Student): void {
    this.dialog.open(ConfirmDialog, { data: { name: student.name } })
      .afterClosed().subscribe(confirmed => {
        if (!confirmed) return;
        this.studentService.removeStudent(student.id);
        this.snackBar.open(`${student.name} deleted`, 'Close', { duration: 3000 });
      });
  }
  protected restore(): void {
    this.studentService.restore();
    this.snackBar.open('Student list restored', 'Close', { duration: 3000 });
  }
}
