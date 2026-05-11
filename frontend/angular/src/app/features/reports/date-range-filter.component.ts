import { Component, EventEmitter, Input, Output, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { MatButtonModule } from '@angular/material/button';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { TranslatePipe } from '../../shared/pipes/translate.pipe';
import { DateRangeCalculatorService } from './date-range-calculator.service';

export interface DateRangeSelection {
  from: string;
  to: string;
  filterName: string;
}

export interface DateRangeChange {
  from: string;
  to: string;
}

interface FilterOption {
  name: string;
  label: string;
  translationKey: string;
}

/**
 * Component for selecting date ranges with predefined filter buttons.
 * Emits events when filters are selected or custom dates are changed.
 */
@Component({
  selector: 'app-date-range-filter',
  standalone: true,
  imports: [CommonModule, MatButtonModule, MatFormFieldModule, MatInputModule, TranslatePipe],
  templateUrl: './date-range-filter.component.html',
  styleUrls: ['./date-range-filter.component.scss']
})
export class DateRangeFilterComponent {
  private dateRangeCalculator = inject(DateRangeCalculatorService);

  @Input() activeFilter: string | null = null;
  @Input() fromDate: string = '';
  @Input() toDate: string = '';
  @Input() selectedYear: number = new Date().getFullYear();

  @Output() filterSelected = new EventEmitter<DateRangeSelection>();
  @Output() datesChanged = new EventEmitter<DateRangeChange>();
  @Output() yearSelected = new EventEmitter<number>();

  monthFilters: FilterOption[] = [
    { name: 'thisWeek', label: 'This Week', translationKey: 'reports.filters.this_week' },
    { name: 'thisMonth', label: 'This Month', translationKey: 'reports.filters.this_month' },
    { name: 'lastMonth', label: 'Last Month', translationKey: 'reports.filters.last_month' },
    { name: 'last3Months', label: 'Last 3 Months', translationKey: 'reports.filters.last_3_months' },
    { name: 'custom', label: 'Custom Date', translationKey: 'reports.filters.custom_date' }
  ];

  yearFilters: FilterOption[] = [
    { name: 'thisYear', label: 'This Year', translationKey: 'reports.filters.this_year' },
    { name: 'lastYear', label: 'Last Year', translationKey: 'reports.filters.last_year' },
    { name: 'customYear', label: 'Custom Year', translationKey: 'reports.filters.custom_year' }
  ];

  selectFilter(filterName: string): void {
    if (filterName === 'custom' || filterName === 'customYear') {
      // For custom filters, just set activeFilter without emitting
      this.activeFilter = filterName;
      return;
    }

    let dateRange;
    switch (filterName) {
      case 'thisWeek':
        dateRange = this.dateRangeCalculator.getThisWeek();
        break;
      case 'thisMonth':
        dateRange = this.dateRangeCalculator.getThisMonth();
        break;
      case 'lastMonth':
        dateRange = this.dateRangeCalculator.getLastMonth();
        break;
      case 'last3Months':
        dateRange = this.dateRangeCalculator.getLast3Months();
        break;
      case 'thisYear':
        dateRange = this.dateRangeCalculator.getThisYear();
        break;
      case 'lastYear':
        dateRange = this.dateRangeCalculator.getLastYear();
        break;
      default:
        return;
    }

    this.activeFilter = filterName;
    this.filterSelected.emit({
      from: dateRange.from,
      to: dateRange.to,
      filterName
    });
  }

  onFromDateChange(event: Event): void {
    const target = event.target as HTMLInputElement;
    this.activeFilter = null;
    this.fromDate = target.value;
    this.datesChanged.emit({ from: target.value, to: this.toDate });
  }

  onToDateChange(event: Event): void {
    const target = event.target as HTMLInputElement;
    this.activeFilter = null;
    this.toDate = target.value;
    this.datesChanged.emit({ from: this.fromDate, to: target.value });
  }

  onYearChange(event: Event): void {
    const target = event.target as HTMLInputElement;
    const year = parseInt(target.value, 10);
    if (!isNaN(year)) {
      this.selectedYear = year;
      this.activeFilter = 'customYear';
      const dateRange = this.dateRangeCalculator.getCustomYear(year);
      this.yearSelected.emit(year);
      this.filterSelected.emit({
        from: dateRange.from,
        to: dateRange.to,
        filterName: 'customYear'
      });
    }
  }
}
