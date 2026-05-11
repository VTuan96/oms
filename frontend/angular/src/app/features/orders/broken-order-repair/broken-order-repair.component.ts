import { ChangeDetectionStrategy, Component, inject, signal } from '@angular/core';
import { CommonModule, DatePipe } from '@angular/common';
import { MatButtonModule } from '@angular/material/button';
import { MatCheckboxModule } from '@angular/material/checkbox';
import { MatTableModule } from '@angular/material/table';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { BrokenOrderResult, OrderService, RepairResult } from '../order.service';
import { TranslatePipe } from '../../../shared/pipes/translate.pipe';

@Component({
  selector: 'app-broken-order-repair',
  standalone: true,
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [
    CommonModule,
    DatePipe,
    MatButtonModule,
    MatCheckboxModule,
    MatTableModule,
    MatProgressSpinnerModule,
    TranslatePipe,
  ],
  templateUrl: './broken-order-repair.component.html',
  styleUrl: './broken-order-repair.component.scss',
})
export class BrokenOrderRepairComponent {
  private readonly orderService = inject(OrderService);

  brokenOrders = signal<BrokenOrderResult[]>([]);
  isScanning = signal(false);
  isRepairing = signal(false);
  selectedOrderIds = signal<Set<string>>(new Set());
  hasScanned = signal(false);
  repairMessage = signal<{ repaired: number; skipped: number } | null>(null);
  repairError = signal<string | null>(null);
  scanError = signal<string | null>(null);

  displayedColumns = ['select', 'orderId', 'customer', 'date', 'brokenItems'];

  scan(): void {
    this.isScanning.set(true);
    this.repairMessage.set(null);
    this.repairError.set(null);
    this.scanError.set(null);
    this.orderService.scanBrokenOrders().subscribe({
      next: (response) => {
        this.brokenOrders.set(response.data);
        this.selectedOrderIds.set(new Set());
        this.hasScanned.set(true);
        this.isScanning.set(false);
      },
      error: () => {
        this.scanError.set('scan_error');
        this.isScanning.set(false);
      },
    });
  }

  toggleSelection(orderId: string): void {
    const current = new Set(this.selectedOrderIds());
    if (current.has(orderId)) {
      current.delete(orderId);
    } else {
      current.add(orderId);
    }
    this.selectedOrderIds.set(current);
  }

  isSelected(orderId: string): boolean {
    return this.selectedOrderIds().has(orderId);
  }

  selectAll(): void {
    this.selectedOrderIds.set(new Set(this.brokenOrders().map(o => o.orderId)));
  }

  deselectAll(): void {
    this.selectedOrderIds.set(new Set());
  }

  get selectedCount(): number {
    return this.selectedOrderIds().size;
  }

  repair(): void {
    const ids = [...this.selectedOrderIds()];
    if (ids.length === 0) return;
    this.isRepairing.set(true);
    this.repairMessage.set(null);
    this.repairError.set(null);
    this.scanError.set(null);
    this.orderService.repairOrders(ids).subscribe({
      next: (response) => {
        const result: RepairResult = response.data;
        this.repairMessage.set({ repaired: result.repairedCount, skipped: result.skippedCount });
        this.isRepairing.set(false);
        this.scan(); // refresh the list
      },
      error: () => {
        this.repairError.set('repair_error');
        this.isRepairing.set(false);
      },
    });
  }

  getBrokenItemsSummary(order: BrokenOrderResult): string {
    const names = order.brokenItems.map(i => i.productName).join(', ');
    return `${order.brokenItems.length} item(s): ${names}`;
  }
}
