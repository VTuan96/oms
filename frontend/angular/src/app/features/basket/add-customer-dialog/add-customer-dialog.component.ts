import { Component, inject, signal } from '@angular/core';
import { FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { HttpErrorResponse } from '@angular/common/http';
import { MAT_DIALOG_DATA, MatDialogModule, MatDialogRef } from '@angular/material/dialog';
import { MatButtonModule } from '@angular/material/button';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { CommonModule } from '@angular/common';

import { CustomerService } from '../../customers/customer.service';
import { Customer, CustomerType } from '../../customers/customer.model';
import { TranslatePipe } from '../../../shared/pipes/translate.pipe';

export interface AddCustomerDialogData {
  prefillPhone: string;
}

@Component({
  selector: 'app-add-customer-dialog',
  standalone: true,
  imports: [
    CommonModule,
    ReactiveFormsModule,
    MatDialogModule,
    MatButtonModule,
    MatFormFieldModule,
    MatInputModule,
    MatSelectModule,
    MatProgressSpinnerModule,
    TranslatePipe,
  ],
  templateUrl: './add-customer-dialog.component.html',
})
export class AddCustomerDialogComponent {
  private fb = inject(FormBuilder);
  private customerService = inject(CustomerService);
  readonly dialogRef = inject(MatDialogRef<AddCustomerDialogComponent>);
  readonly data = inject<AddCustomerDialogData>(MAT_DIALOG_DATA);

  isSubmitting = signal(false);
  errorMessage = signal<string | null>(null);

  readonly customerTypes: CustomerType[] = ['PERSON', 'COMPANY'];

  form: FormGroup = this.fb.group({
    name: ['', Validators.required],
    phone: [this.data.prefillPhone ?? '', Validators.required],
    mail: [''],
    address: [''],
    type: ["PERSON", Validators.required],
  });

  submit(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    this.isSubmitting.set(true);
    this.errorMessage.set(null);

    this.customerService.create(this.form.value).subscribe({
      next: (res) => {
        this.isSubmitting.set(false);
        this.dialogRef.close(res.data);
      },
      error: (err: HttpErrorResponse) => {
        this.isSubmitting.set(false);
        const message =
          err.error?.message ||
          (Array.isArray(err.error?.errors) && err.error.errors[0]) ||
          'An unexpected error occurred. Please try again.';
        this.errorMessage.set(message);
      },
    });
  }

  cancel(): void {
    this.dialogRef.close(undefined);
  }
}
