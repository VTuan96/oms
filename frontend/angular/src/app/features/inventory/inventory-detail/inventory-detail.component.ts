import { Component, OnInit, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, RouterModule } from '@angular/router';
import { MatTableModule } from '@angular/material/table';
import { MatButtonModule } from '@angular/material/button';
import { MatCardModule } from '@angular/material/card';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatIconModule } from '@angular/material/icon';
import { InventoryService } from '../inventory.service';
import { InventoryOperationResponse, InventoryRecordDetail } from '../inventory.model';
import { TranslatePipe } from '../../../shared/pipes/translate.pipe';
import { VndCurrencyPipe } from '../../../shared/pipes/vnd-currency.pipe';

@Component({
  selector: 'app-inventory-detail',
  standalone: true,
  imports: [
    CommonModule, RouterModule,
    MatTableModule, MatButtonModule, MatCardModule,
    MatProgressSpinnerModule, MatIconModule, TranslatePipe, VndCurrencyPipe,
  ],
  templateUrl: './inventory-detail.component.html',
  styleUrl: './inventory-detail.component.scss',
})
export class InventoryDetailComponent implements OnInit {
  record = signal<InventoryRecordDetail | null>(null);
  isLoading = signal(false);
  error = signal<string | null>(null);

  // Re-upload state
  reuploadFile: File | null = null;
  reuploadFileError: string | null = null;
  isReuploading = signal(false);
  reuploadResult = signal<InventoryOperationResponse | null>(null);
  reuploadError: string | null = null;

  displayedColumns = ['rowNumber', 'productCode', 'power', 'quantityInFile', 'deltaApplied', 'status', 'price', 'costPrice', 'type', 'errorDetail'];

  private recordId!: string;

  constructor(private route: ActivatedRoute, private inventoryService: InventoryService) {}

  ngOnInit(): void {
    const id = this.route.snapshot.paramMap.get('id');
    if (id) {
      this.recordId = id;
      this.loadRecord();
    }
  }

  loadRecord(): void {
    this.isLoading.set(true);
    this.inventoryService.getById(this.recordId).subscribe({
      next: (response) => {
        this.record.set(response.data);
        this.isLoading.set(false);
      },
      error: () => {
        this.error.set('Failed to load inventory record.');
        this.isLoading.set(false);
      },
    });
  }

  onReuploadFileChange(event: Event): void {
    const input = event.target as HTMLInputElement;
    const file = input.files?.[0];
    this.reuploadFileError = null;
    this.reuploadFile = null;

    if (!file) return;
    if (!file.name.toLowerCase().endsWith('.xlsx')) {
      this.reuploadFileError = 'Only .xlsx files are accepted';
      return;
    }
    this.reuploadFile = file;
  }

  onReupload(): void {
    if (!this.reuploadFile) return;

    this.isReuploading.set(true);
    this.reuploadError = null;
    this.reuploadResult.set(null);

    this.inventoryService.reupload(this.recordId, this.reuploadFile).subscribe({
      next: (response) => {
        this.isReuploading.set(false);
        this.reuploadResult.set(response.data);
        // Refresh the record detail to show updated rows
        this.loadRecord();
      },
      error: (err) => {
        this.isReuploading.set(false);
        this.reuploadError = err?.error?.message ?? 'Failed to reupload. Please try again.';
      },
    });
  }

  getDeltaLabel(row: { deltaApplied: number; isNew: boolean; isDeleted: boolean }): string {
    if (row.isNew) return `+${row.deltaApplied} (new)`;
    if (row.isDeleted) return `${row.deltaApplied} (removed)`;
    const sign = row.deltaApplied >= 0 ? '+' : '';
    return `${sign}${row.deltaApplied}`;
  }
}
