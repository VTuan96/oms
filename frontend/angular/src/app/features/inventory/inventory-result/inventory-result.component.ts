import { Component, Input } from '@angular/core';
import { CommonModule } from '@angular/common';
import { MatCardModule } from '@angular/material/card';
import { MatTableModule } from '@angular/material/table';
import { InventoryOperationResponse } from '../inventory.model';
import { TranslatePipe } from '../../../shared/pipes/translate.pipe';

@Component({
  selector: 'app-inventory-result',
  standalone: true,
  imports: [CommonModule, MatCardModule, MatTableModule, TranslatePipe],
  templateUrl: './inventory-result.component.html',
  styleUrl: './inventory-result.component.scss',
})
export class InventoryResultComponent {
  @Input() result!: InventoryOperationResponse;
}
