import { Component } from '@angular/core';
import { MatButtonModule } from '@angular/material/button';
import { MatDialogModule, MatDialogRef } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { FormsModule } from '@angular/forms';

@Component({
  selector: 'app-adjust-points-dialog',
  standalone: true,
  imports: [
    MatDialogModule,
    MatButtonModule,
    MatFormFieldModule,
    MatInputModule,
    FormsModule,
  ],
  template: `
    <h2 mat-dialog-title>Adjust Points</h2>
    <mat-dialog-content>
      <p class="hint">Enter a positive amount to grant points, or negative to deduct.</p>
      <mat-form-field appearance="outline" style="width: 100%; margin-top: 8px;">
        <mat-label>Amount</mat-label>
        <input matInput type="number" [(ngModel)]="amount" required />
      </mat-form-field>
      <mat-form-field appearance="outline" style="width: 100%;">
        <mat-label>Description</mat-label>
        <textarea matInput [(ngModel)]="description" rows="2" required></textarea>
      </mat-form-field>
    </mat-dialog-content>
    <mat-dialog-actions align="end">
      <button mat-button (click)="onCancel()">Cancel</button>
      <button mat-raised-button color="accent" (click)="onSubmit()" [disabled]="!isValid()">Submit</button>
    </mat-dialog-actions>
  `,
  styles: [`
    .hint {
      font-size: 0.85rem;
      color: #8a7060;
      margin: 0;
    }
  `],
})
export class AdjustPointsDialogComponent {
  amount: number | null = null;
  description = '';

  constructor(private dialogRef: MatDialogRef<AdjustPointsDialogComponent>) {}

  isValid(): boolean {
    return this.amount !== null && this.amount !== 0 && this.description.trim().length > 0;
  }

  onSubmit(): void {
    if (this.isValid()) {
      this.dialogRef.close({ amount: this.amount!, description: this.description.trim() });
    }
  }

  onCancel(): void {
    this.dialogRef.close(null);
  }
}
