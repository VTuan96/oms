import { Component, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { RouterModule } from '@angular/router';
import { MatButtonModule } from '@angular/material/button';
import { MatCardModule } from '@angular/material/card';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatTableModule } from '@angular/material/table';
import { MatIconModule } from '@angular/material/icon';
import * as XLSX from 'xlsx';
import { InventoryService } from '../inventory.service';
import { ColumnMapping, InventoryOperationResponse, InventoryRequest, InventoryType } from '../inventory.model';
import { TranslatePipe } from '../../../shared/pipes/translate.pipe';

// Column definitions for the 14-column template layout
const IMPORT_HEADERS = [
  'no', 'product_code', 'product_name', 'power', 'quantity',
  'type', 'price', 'discount_amount', 'discount_rate', 'cost_price', 'value',
  'dia', 'gdia', 'gdia_type'
];

const EXPORT_HEADERS = [
  'no', 'product_code', 'product_name', 'power', 'quantity',
  'type', 'price', 'discount_amount', 'discount_rate', 'cost_price', 'value'
];

const IMPORT_SAMPLE_ROW = [
  '1', 'PROD-001', 'Sample Product', '1.5', '10',
  'CONTACT_LENS', '1.5', '0', '0', '0.5', '15',
  '14.2', '13.3', 'NON_ENLARGING'
];

const EXPORT_SAMPLE_ROW = [
  '1', 'PROD-001', 'Sample Product', '1.5', '10',
  'CONTACT_LENS', '1.5', '0', '0', '0.5', '15'
];

@Component({
  selector: 'app-inventory-form',
  standalone: true,
  imports: [
    CommonModule, ReactiveFormsModule, RouterModule,
    MatButtonModule, MatCardModule, MatFormFieldModule,
    MatInputModule, MatSelectModule, MatProgressSpinnerModule,
    MatTableModule, MatIconModule, TranslatePipe,
  ],
  templateUrl: './inventory-form.component.html',
  styleUrl: './inventory-form.component.scss',
})
export class InventoryFormComponent {
  form: FormGroup;
  isLoading = signal(false);
  selectedFile: File | null = null;
  fileError: string | null = null;
  operationResult = signal<InventoryOperationResponse | null>(null);
  submitError: string | null = null;

  constructor(private fb: FormBuilder, private inventoryService: InventoryService) {
    const today = new Date().toISOString().split('T')[0]; // yyyy-MM-dd
    this.form = this.fb.group({
      name: ['', Validators.required],
      note: [''],
      date: [today, Validators.required],
      type: ['IMPORT', Validators.required],
    });
  }

  get currentType(): InventoryType {
    return this.form.get('type')?.value as InventoryType ?? 'IMPORT';
  }

  get templateHeaders(): string[] {
    return this.currentType === 'IMPORT' ? IMPORT_HEADERS : EXPORT_HEADERS;
  }

  get templateSampleRow(): string[] {
    return this.currentType === 'IMPORT' ? IMPORT_SAMPLE_ROW : EXPORT_SAMPLE_ROW;
  }

  get templateColumnIndices(): number[] {
    return this.templateHeaders.map((_, i) => i);
  }

  get isImport(): boolean {
    return this.currentType === 'IMPORT';
  }

  get canSubmit(): boolean {
    return !this.isLoading() && this.form.valid && !!this.selectedFile;
  }

  onFileChange(event: Event): void {
    const input = event.target as HTMLInputElement;
    const file = input.files?.[0];
    this.fileError = null;
    this.selectedFile = null;

    if (!file) return;
    if (!file.name.toLowerCase().endsWith('.xlsx')) {
      this.fileError = 'Only .xlsx files are accepted';
      return;
    }
    this.selectedFile = file;
  }

  downloadTemplate(): void {
    const type = this.currentType;
    const headers = type === 'IMPORT' ? IMPORT_HEADERS : EXPORT_HEADERS;
    const sample = type === 'IMPORT' ? IMPORT_SAMPLE_ROW : EXPORT_SAMPLE_ROW;
    const filename = type === 'IMPORT' ? 'inventory-import-template.xlsx' : 'inventory-export-template.xlsx';

    const ws = XLSX.utils.aoa_to_sheet([headers, sample]);
    const wb = XLSX.utils.book_new();
    XLSX.utils.book_append_sheet(wb, ws, 'Template');
    XLSX.writeFile(wb, filename);
  }

  onSubmit(): void {
    if (!this.canSubmit || !this.selectedFile) return;

    this.isLoading.set(true);
    this.submitError = null;
    this.operationResult.set(null);

    const raw = this.form.value;

    let columnMapping: ColumnMapping;
    if (this.isImport) {
      columnMapping = {
        productCodeColumn: 2,
        productNameColumn: 3,
        powerColumn: 4,
        quantityColumn: 5,
        typeColumn: 6,
        priceColumn: 7,
        costPriceColumn: 10,
        diaColumn: 12,
        gdiaColumn: 13,
        gdiaTypeColumn: 14,
      };
    } else {
      columnMapping = {
        productCodeColumn: 2,
        productNameColumn: 3,
        powerColumn: 4,
        quantityColumn: 5,
      };
    }

    const request: InventoryRequest = {
      name: raw.name,
      note: raw.note || undefined,
      date: raw.date,
      type: raw.type,
      columnMapping,
    };

    this.inventoryService.submit(request, this.selectedFile).subscribe({
      next: (response) => {
        this.isLoading.set(false);
        this.operationResult.set(response.data);
      },
      error: (err) => {
        this.isLoading.set(false);
        this.submitError = err?.error?.message ?? 'Failed to process inventory. Please try again.';
      },
    });
  }
}
