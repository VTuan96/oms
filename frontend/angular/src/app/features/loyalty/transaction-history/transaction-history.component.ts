import { Component, Input, OnChanges, SimpleChanges } from '@angular/core';
import { MatTableDataSource, MatTableModule } from '@angular/material/table';
import { MatPaginatorModule, PageEvent } from '@angular/material/paginator';
import { MatChipsModule } from '@angular/material/chips';
import { CommonModule, DatePipe, DecimalPipe } from '@angular/common';

import { LoyaltyService } from '../loyalty.service';
import { PointTransaction } from '../loyalty.model';
import { ToastService } from '../../../core/services/toast.service';
import { LoadingSpinnerComponent } from '../../../shared/components/loading-spinner/loading-spinner.component';

@Component({
  selector: 'app-transaction-history',
  standalone: true,
  imports: [
    CommonModule,
    MatTableModule,
    MatPaginatorModule,
    MatChipsModule,
    LoadingSpinnerComponent,
    DatePipe,
    DecimalPipe,
  ],
  template: `
    <div class="transaction-history">
      <h3>Point Transaction History</h3>

      <app-loading-spinner [isLoading]="isLoading" />

      @if (!isLoading && dataSource.data.length > 0) {
        <table mat-table [dataSource]="dataSource" class="mat-elevation-z1">
          <ng-container matColumnDef="createdAt">
            <th mat-header-cell *matHeaderCellDef>Date</th>
            <td mat-cell *matCellDef="let tx">{{ tx.createdAt | date:'medium' }}</td>
          </ng-container>

          <ng-container matColumnDef="type">
            <th mat-header-cell *matHeaderCellDef>Type</th>
            <td mat-cell *matCellDef="let tx">
              <mat-chip [ngClass]="typeClass(tx.type)" class="type-chip">
                {{ tx.type }}
              </mat-chip>
            </td>
          </ng-container>

          <ng-container matColumnDef="pointChange">
            <th mat-header-cell *matHeaderCellDef>Amount</th>
            <td mat-cell *matCellDef="let tx">
              <span [ngClass]="amountClass(tx.pointChange)">
                {{ tx.pointChange > 0 ? '+' : '' }}{{ tx.pointChange | number }}
              </span>
            </td>
          </ng-container>

          <ng-container matColumnDef="balanceAfter">
            <th mat-header-cell *matHeaderCellDef>Balance After</th>
            <td mat-cell *matCellDef="let tx">{{ tx.balanceAfter | number }}</td>
          </ng-container>

          <ng-container matColumnDef="description">
            <th mat-header-cell *matHeaderCellDef>Description</th>
            <td mat-cell *matCellDef="let tx">{{ tx.description || '-' }}</td>
          </ng-container>

          <ng-container matColumnDef="status">
            <th mat-header-cell *matHeaderCellDef>Status</th>
            <td mat-cell *matCellDef="let tx">{{ tx.status }}</td>
          </ng-container>

          <tr mat-header-row *matHeaderRowDef="displayedColumns"></tr>
          <tr mat-row *matRowDef="let row; columns: displayedColumns;"></tr>
        </table>

        <mat-paginator
          [length]="totalItems"
          [pageSize]="pageSize"
          [pageIndex]="currentPage"
          [pageSizeOptions]="[10, 20, 50]"
          (page)="onPageChange($event)">
        </mat-paginator>
      }

      @if (!isLoading && dataSource.data.length === 0) {
        <p class="empty-message">No transactions found</p>
      }
    </div>
  `,
  styles: [`
    .transaction-history {
      margin-top: 24px;
    }
    h3 {
      font-size: 1.1rem;
      font-weight: 600;
      color: #5c3e28;
      margin-bottom: 12px;
    }
    .type-chip {
      font-size: 0.75rem;
      font-weight: 600;
      padding: 2px 8px;
      border-radius: 12px;
    }
    .chip-EARN { background: #e8f5e9; color: #2e7d32; }
    .chip-DEDUCT { background: #fff3e0; color: #ef6c00; }
    .chip-ADJUST { background: #e3f2fd; color: #1565c0; }
    .chip-REVERSE { background: #fce4ec; color: #c62828; }
    .amount-positive { color: #2e7d32; font-weight: 600; }
    .amount-negative { color: #c62828; font-weight: 600; }
    .empty-message {
      text-align: center;
      color: #999;
      padding: 16px;
    }
  `],
})
export class TransactionHistoryComponent implements OnChanges {
  @Input() customerId: string | null = null;

  displayedColumns = ['createdAt', 'type', 'pointChange', 'balanceAfter', 'description', 'status'];
  dataSource = new MatTableDataSource<PointTransaction>([]);
  isLoading = false;
  totalItems = 0;
  pageSize = 20;
  currentPage = 0;

  constructor(
    private loyaltyService: LoyaltyService,
    private toastService: ToastService
  ) {}

  ngOnChanges(changes: SimpleChanges): void {
    if (changes['customerId'] && this.customerId) {
      this.loadTransactions(0, this.pageSize);
    }
  }

  loadTransactions(page: number, size: number): void {
    if (!this.customerId) return;
    this.isLoading = true;
    this.loyaltyService.getTransactionHistory(this.customerId, page, size).subscribe({
      next: (response) => {
        this.dataSource.data = response.data;
        this.totalItems = response.total;
        this.currentPage = response.page;
        this.pageSize = response.size;
        this.isLoading = false;
      },
      error: () => {
        this.toastService.showError('Failed to load transaction history');
        this.isLoading = false;
      },
    });
  }

  onPageChange(event: PageEvent): void {
    this.loadTransactions(event.pageIndex, event.pageSize);
  }

  typeClass(type: string): string {
    return 'chip-' + type;
  }

  amountClass(value: number): string {
    return value > 0 ? 'amount-positive' : 'amount-negative';
  }
}
