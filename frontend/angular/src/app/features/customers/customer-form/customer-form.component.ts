import { Component, OnInit, signal, ChangeDetectionStrategy } from '@angular/core';
import { ActivatedRoute, Router, RouterModule } from '@angular/router';
import { FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { HttpErrorResponse } from '@angular/common/http';
import { MatButtonModule } from '@angular/material/button';
import { MatCardModule } from '@angular/material/card';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { CommonModule } from '@angular/common';

import { CustomerService } from '../customer.service';
import { ToastService } from '../../../core/services/toast.service';
import { TranslationService } from '../../../core/services/translation.service';
import { TranslatePipe } from '../../../shared/pipes/translate.pipe';

@Component({
  selector: 'app-customer-form',
  standalone: true,
  imports: [
    CommonModule,
    ReactiveFormsModule,
    RouterModule,
    MatButtonModule,
    MatCardModule,
    MatFormFieldModule,
    MatInputModule,
    MatSelectModule,
    TranslatePipe,
  ],
  templateUrl: './customer-form.component.html',
  styleUrl: './customer-form.component.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class CustomerFormComponent implements OnInit {
  form!: FormGroup;
  isLoading = signal(false);
  isEditMode = false;
  customerId: string | null = null;

  constructor(
    private fb: FormBuilder,
    private route: ActivatedRoute,
    private router: Router,
    private customerService: CustomerService,
    private toastService: ToastService,
    private t: TranslationService,
  ) {}

  ngOnInit(): void {
    this.form = this.fb.group({
      name: ['', Validators.required],
      mail: ['', [Validators.email]],
      phone: ['', [Validators.required]],
      address: [''],
      type: ['PERSON', Validators.required],
    });

    const id = this.route.snapshot.paramMap.get('id');
    if (id) {
      this.isEditMode = true;
      this.customerId = id;
      this.isLoading.set(true);
      this.customerService.getById(this.customerId).subscribe({
        next: (response) => {
          this.form.patchValue(response.data);
          this.isLoading.set(false);
        },
        error: () => {
          this.isLoading.set(false);
        },
      });
    }
  }

  onSubmit(): void {
    if (this.form.invalid) return;

    this.isLoading.set(true);
    const data = this.form.value;

    const request$ = this.isEditMode && this.customerId
      ? this.customerService.update(this.customerId, data)
      : this.customerService.create(data);

    request$.subscribe({
      next: () => {
        this.isLoading.set(false);
        this.toastService.showSuccess(this.t.translate('customers.toast.saved'));
        this.router.navigate(['/customers']);
      },
      error: (err: HttpErrorResponse) => {
        this.isLoading.set(false);
        if (err.status === 400 && err.error?.message?.includes('Phone already exists')) {
          this.form.get('phone')?.setErrors({ serverError: 'Phone already exists' });
        } else {
          this.toastService.showError(this.t.translate('customers.toast.error_save'));
        }
      },
    });
  }
}
