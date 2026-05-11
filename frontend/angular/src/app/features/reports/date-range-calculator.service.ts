import { Injectable } from '@angular/core';

export interface DateRange {
  from: string;
  to: string;
}

/**
 * Service for calculating predefined date ranges for reports.
 * All dates are returned in ISO 8601 format (YYYY-MM-DD).
 * Week calculations follow ISO 8601 standard (Monday = first day of week).
 */
@Injectable({ providedIn: 'root' })
export class DateRangeCalculatorService {
  /**
   * Get the date range for the current week.
   * Returns from Monday 00:00 to today 23:59.
   * Uses ISO 8601 week definition (Monday = first day).
   */
  getThisWeek(): DateRange {
    const today = new Date();
    const dayOfWeek = today.getDay();
    
    // ISO 8601: Monday is 1, Sunday is 0
    // JavaScript: Sunday is 0, Monday is 1
    // Calculate days since Monday (0 = Monday, 6 = Sunday)
    const daysToMonday = dayOfWeek === 0 ? 6 : dayOfWeek - 1;
    
    const monday = new Date(today);
    monday.setDate(today.getDate() - daysToMonday);
    
    return {
      from: this.formatDate(monday),
      to: this.formatDate(today)
    };
  }

  /**
   * Get the date range for the current month.
   * Returns from 1st 00:00 to today 23:59.
   */
  getThisMonth(): DateRange {
    const today = new Date();
    const firstDay = new Date(today.getFullYear(), today.getMonth(), 1);
    
    return {
      from: this.formatDate(firstDay),
      to: this.formatDate(today)
    };
  }

  /**
   * Get the date range for the previous month.
   * Returns from 1st 00:00 to last day 23:59 of the previous month.
   */
  getLastMonth(): DateRange {
    const today = new Date();
    const firstDayOfCurrentMonth = new Date(today.getFullYear(), today.getMonth(), 1);
    
    // Last day of previous month is one day before first day of current month
    const lastDayOfLastMonth = new Date(firstDayOfCurrentMonth);
    lastDayOfLastMonth.setDate(lastDayOfLastMonth.getDate() - 1);
    
    // First day of previous month
    const firstDayOfLastMonth = new Date(lastDayOfLastMonth.getFullYear(), lastDayOfLastMonth.getMonth(), 1);
    
    return {
      from: this.formatDate(firstDayOfLastMonth),
      to: this.formatDate(lastDayOfLastMonth)
    };
  }

  /**
   * Get the date range for the last 3 months.
   * Returns from 1st 00:00 of 3 months ago to last day 23:59 of previous month.
   * Example: If today is April 8, returns Jan 1 to Mar 31.
   */
  getLast3Months(): DateRange {
    const today = new Date();
    
    // Get first day of current month
    const firstDayOfCurrentMonth = new Date(today.getFullYear(), today.getMonth(), 1);
    
    // Last day of previous month is one day before first day of current month
    const lastDayOfPreviousMonth = new Date(firstDayOfCurrentMonth);
    lastDayOfPreviousMonth.setDate(lastDayOfPreviousMonth.getDate() - 1);
    
    // Get first day of 3 months ago
    const threeMonthsAgo = new Date(today.getFullYear(), today.getMonth() - 3, 1);
    
    return {
      from: this.formatDate(threeMonthsAgo),
      to: this.formatDate(lastDayOfPreviousMonth)
    };
  }

  /**
   * Get the date range for the current year.
   * Returns from Jan 1 00:00 to today 23:59.
   */
  getThisYear(): DateRange {
    const today = new Date();
    const firstDayOfYear = new Date(today.getFullYear(), 0, 1);

    return {
      from: this.formatDate(firstDayOfYear),
      to: this.formatDate(today)
    };
  }

  /**
   * Get the date range for the previous year.
   * Returns from Jan 1 00:00 to Dec 31 23:59 of the previous year.
   */
  getLastYear(): DateRange {
    const today = new Date();
    const previousYear = today.getFullYear() - 1;
    const firstDayOfLastYear = new Date(previousYear, 0, 1);
    const lastDayOfLastYear = new Date(previousYear, 11, 31);

    return {
      from: this.formatDate(firstDayOfLastYear),
      to: this.formatDate(lastDayOfLastYear)
    };
  }

  /**
   * Get the date range for a custom year.
   * Returns from Jan 1 00:00 to Dec 31 23:59 of the specified year.
   */
  getCustomYear(year: number): DateRange {
    const firstDayOfYear = new Date(year, 0, 1);
    const lastDayOfYear = new Date(year, 11, 31);

    return {
      from: this.formatDate(firstDayOfYear),
      to: this.formatDate(lastDayOfYear)
    };
  }

  /**
   * Format a Date object to ISO 8601 format (YYYY-MM-DD).
   */
  private formatDate(date: Date): string {
    const year = date.getFullYear();
    const month = String(date.getMonth() + 1).padStart(2, '0');
    const day = String(date.getDate()).padStart(2, '0');
    return `${year}-${month}-${day}`;
  }
}
