import { Component, inject } from '@angular/core';
import { MatButtonModule } from '@angular/material/button';
import { MAT_DIALOG_DATA, MatDialogModule, MatDialogRef } from '@angular/material/dialog';

@Component({
  selector: 'app-confirm-dialog',
  imports: [MatButtonModule, MatDialogModule],
  template: `
    <h2 mat-dialog-title>Delete student</h2>
    <mat-dialog-content>Delete {{ data.name }} from the list?</mat-dialog-content>
    <mat-dialog-actions align="end">
      <button mat-button (click)="ref.close(false)">Cancel</button>
      <button mat-flat-button color="warn" (click)="ref.close(true)">Delete</button>
    </mat-dialog-actions>`,
})
export class ConfirmDialog {
  protected readonly ref = inject(MatDialogRef<ConfirmDialog>);
  protected readonly data = inject<{ name: string }>(MAT_DIALOG_DATA);
}
