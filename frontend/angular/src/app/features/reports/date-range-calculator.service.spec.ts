import { TestBed } from '@angular/core/testing';
import { DateRangeCalculatorService } from './date-range-calculator.service';

describe('DateRangeCalculatorService', () => {
  let service: DateRangeCalculatorService;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(DateRangeCalculatorService);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });

  describe('getThisWeek', () => {
    it('should return Monday to today when called on a weekday', () => {
      // Mock: Set current date to Wednesday, January 15, 2025
      const mockDate = new Date(2025, 0, 15); // Wednesday
      jasmine.clock().install();
      jasmine.clock().mockDate(mockDate);

      const result = service.getThisWeek();

      // Monday of that week is January 13, 2025
      expect(result.from).toBe('2025-01-13');
      expect(result.to).toBe('2025-01-15');

      jasmine.clock().uninstall();
    });

    it('should return Monday to today when called on Monday', () => {
      // Mock: Set current date to Monday, January 13, 2025
      const mockDate = new Date(2025, 0, 13); // Monday
      jasmine.clock().install();
      jasmine.clock().mockDate(mockDate);

      const result = service.getThisWeek();

      expect(result.from).toBe('2025-01-13');
      expect(result.to).toBe('2025-01-13');

      jasmine.clock().uninstall();
    });

    it('should return Monday to today when called on Sunday', () => {
      // Mock: Set current date to Sunday, January 19, 2025
      const mockDate = new Date(2025, 0, 19); // Sunday
      jasmine.clock().install();
      jasmine.clock().mockDate(mockDate);

      const result = service.getThisWeek();

      // Monday of that week is January 13, 2025
      expect(result.from).toBe('2025-01-13');
      expect(result.to).toBe('2025-01-19');

      jasmine.clock().uninstall();
    });

    it('should use ISO 8601 week definition (Monday as first day)', () => {
      // Mock: Set current date to Friday, January 17, 2025
      const mockDate = new Date(2025, 0, 17); // Friday
      jasmine.clock().install();
      jasmine.clock().mockDate(mockDate);

      const result = service.getThisWeek();

      // Monday of that week is January 13, 2025
      expect(result.from).toBe('2025-01-13');
      expect(result.to).toBe('2025-01-17');

      jasmine.clock().uninstall();
    });

    it('should handle week spanning across months', () => {
      // Mock: Set current date to Monday, February 3, 2025 (first Monday of February)
      const mockDate = new Date(2025, 1, 3); // Monday
      jasmine.clock().install();
      jasmine.clock().mockDate(mockDate);

      const result = service.getThisWeek();

      expect(result.from).toBe('2025-02-03');
      expect(result.to).toBe('2025-02-03');

      jasmine.clock().uninstall();
    });
  });

  describe('getThisMonth', () => {
    it('should return 1st to today of current month', () => {
      // Mock: Set current date to January 15, 2025
      const mockDate = new Date(2025, 0, 15);
      jasmine.clock().install();
      jasmine.clock().mockDate(mockDate);

      const result = service.getThisMonth();

      expect(result.from).toBe('2025-01-01');
      expect(result.to).toBe('2025-01-15');

      jasmine.clock().uninstall();
    });

    it('should return 1st to today on first day of month', () => {
      // Mock: Set current date to February 1, 2025
      const mockDate = new Date(2025, 1, 1);
      jasmine.clock().install();
      jasmine.clock().mockDate(mockDate);

      const result = service.getThisMonth();

      expect(result.from).toBe('2025-02-01');
      expect(result.to).toBe('2025-02-01');

      jasmine.clock().uninstall();
    });

    it('should return 1st to last day on last day of month', () => {
      // Mock: Set current date to January 31, 2025
      const mockDate = new Date(2025, 0, 31);
      jasmine.clock().install();
      jasmine.clock().mockDate(mockDate);

      const result = service.getThisMonth();

      expect(result.from).toBe('2025-01-01');
      expect(result.to).toBe('2025-01-31');

      jasmine.clock().uninstall();
    });

    it('should handle February in leap year', () => {
      // Mock: Set current date to February 15, 2024 (leap year)
      const mockDate = new Date(2024, 1, 15);
      jasmine.clock().install();
      jasmine.clock().mockDate(mockDate);

      const result = service.getThisMonth();

      expect(result.from).toBe('2024-02-01');
      expect(result.to).toBe('2024-02-15');

      jasmine.clock().uninstall();
    });

    it('should handle February in non-leap year', () => {
      // Mock: Set current date to February 15, 2025 (non-leap year)
      const mockDate = new Date(2025, 1, 15);
      jasmine.clock().install();
      jasmine.clock().mockDate(mockDate);

      const result = service.getThisMonth();

      expect(result.from).toBe('2025-02-01');
      expect(result.to).toBe('2025-02-15');

      jasmine.clock().uninstall();
    });
  });

  describe('getLastMonth', () => {
    it('should return 1st to last day of previous month', () => {
      // Mock: Set current date to February 15, 2025
      const mockDate = new Date(2025, 1, 15);
      jasmine.clock().install();
      jasmine.clock().mockDate(mockDate);

      const result = service.getLastMonth();

      expect(result.from).toBe('2025-01-01');
      expect(result.to).toBe('2025-01-31');

      jasmine.clock().uninstall();
    });

    it('should return 1st to last day of December when called in January', () => {
      // Mock: Set current date to January 15, 2025
      const mockDate = new Date(2025, 0, 15);
      jasmine.clock().install();
      jasmine.clock().mockDate(mockDate);

      const result = service.getLastMonth();

      expect(result.from).toBe('2024-12-01');
      expect(result.to).toBe('2024-12-31');

      jasmine.clock().uninstall();
    });

    it('should handle February in leap year', () => {
      // Mock: Set current date to March 15, 2024 (leap year)
      const mockDate = new Date(2024, 2, 15);
      jasmine.clock().install();
      jasmine.clock().mockDate(mockDate);

      const result = service.getLastMonth();

      expect(result.from).toBe('2024-02-01');
      expect(result.to).toBe('2024-02-29');

      jasmine.clock().uninstall();
    });

    it('should handle February in non-leap year', () => {
      // Mock: Set current date to March 15, 2025 (non-leap year)
      const mockDate = new Date(2025, 2, 15);
      jasmine.clock().install();
      jasmine.clock().mockDate(mockDate);

      const result = service.getLastMonth();

      expect(result.from).toBe('2025-02-01');
      expect(result.to).toBe('2025-02-28');

      jasmine.clock().uninstall();
    });

    it('should handle month with 30 days', () => {
      // Mock: Set current date to May 15, 2025
      const mockDate = new Date(2025, 4, 15);
      jasmine.clock().install();
      jasmine.clock().mockDate(mockDate);

      const result = service.getLastMonth();

      expect(result.from).toBe('2025-04-01');
      expect(result.to).toBe('2025-04-30');

      jasmine.clock().uninstall();
    });
  });

  describe('getLast3Months', () => {
    it('should return 1st of 3 months ago to last day of previous month', () => {
      // Mock: Set current date to April 15, 2025
      // Should return Jan 1 to Mar 31
      const mockDate = new Date(2025, 3, 15);
      jasmine.clock().install();
      jasmine.clock().mockDate(mockDate);

      const result = service.getLast3Months();

      expect(result.from).toBe('2025-01-01');
      expect(result.to).toBe('2025-03-31');

      jasmine.clock().uninstall();
    });

    it('should return 1st of 3 months ago to last day of previous month on first day of month', () => {
      // Mock: Set current date to April 1, 2025
      // Should return Jan 1 to Mar 31
      const mockDate = new Date(2025, 3, 1);
      jasmine.clock().install();
      jasmine.clock().mockDate(mockDate);

      const result = service.getLast3Months();

      expect(result.from).toBe('2025-01-01');
      expect(result.to).toBe('2025-03-31');

      jasmine.clock().uninstall();
    });

    it('should span across year boundary', () => {
      // Mock: Set current date to February 15, 2025
      // Should return Nov 1 (2024) to Jan 31 (2025)
      const mockDate = new Date(2025, 1, 15);
      jasmine.clock().install();
      jasmine.clock().mockDate(mockDate);

      const result = service.getLast3Months();

      expect(result.from).toBe('2024-11-01');
      expect(result.to).toBe('2025-01-31');

      jasmine.clock().uninstall();
    });

    it('should handle January correctly', () => {
      // Mock: Set current date to January 15, 2025
      // Should return Oct 1 (2024) to Dec 31 (2024)
      const mockDate = new Date(2025, 0, 15);
      jasmine.clock().install();
      jasmine.clock().mockDate(mockDate);

      const result = service.getLast3Months();

      expect(result.from).toBe('2024-10-01');
      expect(result.to).toBe('2024-12-31');

      jasmine.clock().uninstall();
    });

    it('should handle leap year February', () => {
      // Mock: Set current date to May 15, 2024 (leap year)
      // Should return Feb 1 to Apr 30
      const mockDate = new Date(2024, 4, 15);
      jasmine.clock().install();
      jasmine.clock().mockDate(mockDate);

      const result = service.getLast3Months();

      expect(result.from).toBe('2024-02-01');
      expect(result.to).toBe('2024-04-30');

      jasmine.clock().uninstall();
    });

    it('should handle non-leap year February', () => {
      // Mock: Set current date to May 15, 2025 (non-leap year)
      // Should return Feb 1 to Apr 30
      const mockDate = new Date(2025, 4, 15);
      jasmine.clock().install();
      jasmine.clock().mockDate(mockDate);

      const result = service.getLast3Months();

      expect(result.from).toBe('2025-02-01');
      expect(result.to).toBe('2025-04-30');

      jasmine.clock().uninstall();
    });
  });

  describe('date format compliance', () => {
    it('should return dates in ISO 8601 format (YYYY-MM-DD)', () => {
      const mockDate = new Date(2025, 0, 15);
      jasmine.clock().install();
      jasmine.clock().mockDate(mockDate);

      const thisWeek = service.getThisWeek();
      const thisMonth = service.getThisMonth();
      const lastMonth = service.getLastMonth();
      const last3Months = service.getLast3Months();

      const iso8601Regex = /^\d{4}-\d{2}-\d{2}$/;

      expect(thisWeek.from).toMatch(iso8601Regex);
      expect(thisWeek.to).toMatch(iso8601Regex);
      expect(thisMonth.from).toMatch(iso8601Regex);
      expect(thisMonth.to).toMatch(iso8601Regex);
      expect(lastMonth.from).toMatch(iso8601Regex);
      expect(lastMonth.to).toMatch(iso8601Regex);
      expect(last3Months.from).toMatch(iso8601Regex);
      expect(last3Months.to).toMatch(iso8601Regex);

      jasmine.clock().uninstall();
    });

    it('should pad single-digit months and days with leading zeros', () => {
      // Mock: Set current date to January 5, 2025
      const mockDate = new Date(2025, 0, 5);
      jasmine.clock().install();
      jasmine.clock().mockDate(mockDate);

      const result = service.getThisMonth();

      expect(result.from).toBe('2025-01-01');
      expect(result.to).toBe('2025-01-05');

      jasmine.clock().uninstall();
    });
  });

  describe('getCustomYear', () => {
    it('should return Jan 1 to Dec 31 of specified year', () => {
      const result = service.getCustomYear(2023);

      expect(result.from).toBe('2023-01-01');
      expect(result.to).toBe('2023-12-31');
    });

    it('should handle leap year', () => {
      const result = service.getCustomYear(2024);

      expect(result.from).toBe('2024-01-01');
      expect(result.to).toBe('2024-12-31');
    });

    it('should handle non-leap year', () => {
      const result = service.getCustomYear(2025);

      expect(result.from).toBe('2025-01-01');
      expect(result.to).toBe('2025-12-31');
    });

    it('should handle past years', () => {
      const result = service.getCustomYear(2000);

      expect(result.from).toBe('2000-01-01');
      expect(result.to).toBe('2000-12-31');
    });

    it('should handle future years', () => {
      const result = service.getCustomYear(2050);

      expect(result.from).toBe('2050-01-01');
      expect(result.to).toBe('2050-12-31');
    });
  });

  describe('getThisYear', () => {
    it('should return Jan 1 to today of current year', () => {
      // Mock: Set current date to January 15, 2025
      const mockDate = new Date(2025, 0, 15);
      jasmine.clock().install();
      jasmine.clock().mockDate(mockDate);

      const result = service.getThisYear();

      expect(result.from).toBe('2025-01-01');
      expect(result.to).toBe('2025-01-15');

      jasmine.clock().uninstall();
    });

    it('should return Jan 1 to today on first day of year', () => {
      // Mock: Set current date to January 1, 2025
      const mockDate = new Date(2025, 0, 1);
      jasmine.clock().install();
      jasmine.clock().mockDate(mockDate);

      const result = service.getThisYear();

      expect(result.from).toBe('2025-01-01');
      expect(result.to).toBe('2025-01-01');

      jasmine.clock().uninstall();
    });

    it('should return Jan 1 to Dec 31 on last day of year', () => {
      // Mock: Set current date to December 31, 2025
      const mockDate = new Date(2025, 11, 31);
      jasmine.clock().install();
      jasmine.clock().mockDate(mockDate);

      const result = service.getThisYear();

      expect(result.from).toBe('2025-01-01');
      expect(result.to).toBe('2025-12-31');

      jasmine.clock().uninstall();
    });

    it('should handle leap year', () => {
      // Mock: Set current date to February 29, 2024 (leap year)
      const mockDate = new Date(2024, 1, 29);
      jasmine.clock().install();
      jasmine.clock().mockDate(mockDate);

      const result = service.getThisYear();

      expect(result.from).toBe('2024-01-01');
      expect(result.to).toBe('2024-02-29');

      jasmine.clock().uninstall();
    });
  });

  describe('getLastYear', () => {
    it('should return Jan 1 to Dec 31 of previous year', () => {
      // Mock: Set current date to January 15, 2025
      const mockDate = new Date(2025, 0, 15);
      jasmine.clock().install();
      jasmine.clock().mockDate(mockDate);

      const result = service.getLastYear();

      expect(result.from).toBe('2024-01-01');
      expect(result.to).toBe('2024-12-31');

      jasmine.clock().uninstall();
    });

    it('should return Jan 1 to Dec 31 of previous year on first day of year', () => {
      // Mock: Set current date to January 1, 2025
      const mockDate = new Date(2025, 0, 1);
      jasmine.clock().install();
      jasmine.clock().mockDate(mockDate);

      const result = service.getLastYear();

      expect(result.from).toBe('2024-01-01');
      expect(result.to).toBe('2024-12-31');

      jasmine.clock().uninstall();
    });

    it('should handle leap year in previous year', () => {
      // Mock: Set current date to January 15, 2025
      const mockDate = new Date(2025, 0, 15);
      jasmine.clock().install();
      jasmine.clock().mockDate(mockDate);

      const result = service.getLastYear();

      // 2024 is a leap year
      expect(result.from).toBe('2024-01-01');
      expect(result.to).toBe('2024-12-31');

      jasmine.clock().uninstall();
    });

    it('should handle non-leap year in previous year', () => {
      // Mock: Set current date to January 15, 2026
      const mockDate = new Date(2026, 0, 15);
      jasmine.clock().install();
      jasmine.clock().mockDate(mockDate);

      const result = service.getLastYear();

      // 2025 is not a leap year
      expect(result.from).toBe('2025-01-01');
      expect(result.to).toBe('2025-12-31');

      jasmine.clock().uninstall();
    });
  });

  describe('edge cases', () => {
    it('should handle year boundary correctly for getLastMonth', () => {
      // Mock: Set current date to January 1, 2025
      const mockDate = new Date(2025, 0, 1);
      jasmine.clock().install();
      jasmine.clock().mockDate(mockDate);

      const result = service.getLastMonth();

      expect(result.from).toBe('2024-12-01');
      expect(result.to).toBe('2024-12-31');

      jasmine.clock().uninstall();
    });

    it('should handle year boundary correctly for getLast3Months', () => {
      // Mock: Set current date to January 1, 2025
      // Should return Oct 1 (2024) to Dec 31 (2024)
      const mockDate = new Date(2025, 0, 1);
      jasmine.clock().install();
      jasmine.clock().mockDate(mockDate);

      const result = service.getLast3Months();

      expect(result.from).toBe('2024-10-01');
      expect(result.to).toBe('2024-12-31');

      jasmine.clock().uninstall();
    });

    it('should handle December 31st correctly', () => {
      // Mock: Set current date to December 31, 2024
      const mockDate = new Date(2024, 11, 31);
      jasmine.clock().install();
      jasmine.clock().mockDate(mockDate);

      const thisMonth = service.getThisMonth();
      const lastMonth = service.getLastMonth();

      expect(thisMonth.from).toBe('2024-12-01');
      expect(thisMonth.to).toBe('2024-12-31');
      expect(lastMonth.from).toBe('2024-11-01');
      expect(lastMonth.to).toBe('2024-11-30');

      jasmine.clock().uninstall();
    });
  });
});
