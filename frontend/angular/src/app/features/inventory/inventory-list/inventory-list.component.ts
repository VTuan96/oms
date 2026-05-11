import { Component, OnInit, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router, RouterModule } from '@angular/router';
import { MatTableModule } from '@angular/material/table';
import { MatPaginatorModule, PageEvent } from '@angular/material/paginator';
import { MatButtonModule } from '@angular/material/button';
import { MatSelectModule } from '@angular/material/select';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { InventoryService } from '../inventory.service';
import { InventoryRecordSummary, InventoryType } from '../inventory.model';
import { TranslatePipe } from '../../../shared/pipes/translate.pipe';
import { VndCurrencyPipe } from '../../../shared/pipes/vnd-currency.pipe';

@Component({
  selector: 'app-inventory-list',
  standalone: true,
  imports: [
    CommonModule, RouterModule,
    MatTableModule, MatPaginatorModule, MatButtonModule,
    MatSelectModule, MatFormFieldModule, MatProgressSpinnerModule, TranslatePipe, VndCurrencyPipe,
  ],
  templateUrl: './inventory-list.component.html',
  styleUrl: './inventory-list.component.scss',
})
export class InventoryListComponent implements OnInit {
  records = signal<InventoryRecordSummary[]>([]);
  total = signal(0);
  isLoading = signal(false);
  currentPage = signal(0);
  pageSize = signal(20);
  typeFilter = signal<InventoryType | undefined>(undefined);

  displayedColumns = ['name', 'note', 'date', 'type', 'totalRows', 'succeededCount', 'failedCount', 'totalValue', 'actions'];

  constructor(private inventoryService: InventoryService, private router: Router) {}

  ngOnInit(): void {
    this.loadRecords();
  }

  loadRecords(): void {
    this.isLoading.set(true);
    this.inventoryService.getAll({
      type: this.typeFilter(),
      page: this.currentPage(),
      size: this.pageSize(),
    }).subscribe({
      next: (response) => {
        this.records.set(response.data);
        this.total.set(response.total);
        this.isLoading.set(false);
      },
      error: () => {
        this.isLoading.set(false);
      },
    });
  }

  onTypeFilterChange(value: string): void {
    this.typeFilter.set(value === '' ? undefined : value as InventoryType);
    this.currentPage.set(0);
    this.loadRecords();
  }

  onPageChange(event: PageEvent): void {
    this.currentPage.set(event.pageIndex);
    this.pageSize.set(event.pageSize);
    this.loadRecords();
  }

  viewDetail(id: number): void {
    this.router.navigate(['/inventory', id]);
  }
}
