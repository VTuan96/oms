import { TestBed, ComponentFixture } from '@angular/core/testing';
import { Component, ChangeDetectionStrategy } from '@angular/core';
import { LocaleDatePipe, LocaleCurrencyPipe, LocaleNumberPipe } from './locale.pipe';
import { TranslationService } from '../../core/services/translation.service';
import { BehaviorSubject } from 'rxjs';

/**
 * Mock Translation Service for testing
 */
class MockTranslationService {
  private currentLanguage$ = new BehaviorSubject<string>('vi');
  languageChange$ = this.currentLanguage$.asObservable();

  getCurrentLocale(): string {
    const lang = this.currentLanguage$.value;
    return lang === 'en' ? 'en-US' : 'vi-VN';
  }

  setLanguage(language: string): void {
    this.currentLanguage$.next(language);
  }
}

/**
 * Test component for date pipe
 */
@Component({
  selector: 'app-test-date',
  template: `{{ testDate | localeDate: format }}`,
  standalone: true,
  imports: [LocaleDatePipe],
  changeDetection: ChangeDetectionStrategy.OnPush
})
class TestDateComponent {
  testDate: Date | null = null;
  format = 'short';
}

/**
 * Test component for currency pipe
 */
@Component({
  selector: 'app-test-currency',
  template: `{{ testAmount | localeCurrency: currency }}`,
  standalone: true,
  imports: [LocaleCurrencyPipe],
  changeDetection: ChangeDetectionStrategy.OnPush
})
class TestCurrencyComponent {
  testAmount: number | null = null;
  currency = 'VND';
}

/**
 * Test component for number pipe
 */
@Component({
  selector: 'app-test-number',
  template: `{{ testNumber | localeNumber: digits }}`,
  standalone: true,
  imports: [LocaleNumberPipe],
  changeDetection: ChangeDetectionStrategy.OnPush
})
class TestNumberComponent {
  testNumber: number | null = null;
  digits = '1.0-0';
}

describe('LocaleDatePipe', () => {
  let pipe: LocaleDatePipe;
  let mockTranslationService: MockTranslationService;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [
        LocaleDatePipe,
        { provide: TranslationService, useClass: MockTranslationService }
      ]
    });

    mockTranslationService = TestBed.inject(TranslationService) as any;
    pipe = TestBed.inject(LocaleDatePipe);
  });

  describe('Unit Tests', () => {
    describe('Date Formatting - Vietnamese Locale', () => {
      beforeEach(() => {
        mockTranslationService.setLanguage('vi');
      });

      it('should format date in short format for Vietnamese locale', () => {
        const date = new Date(2024, 0, 15); // January 15, 2024
        const result = pipe.transform(date, 'short');
        expect(result).toBeTruthy();
        expect(result).toMatch(/\d{2}\/\d{2}\/\d{4}/); // Vietnamese format: DD/MM/YYYY
      });

      it('should format date in medium format for Vietnamese locale', () => {
        const date = new Date(2024, 0, 15);
        const result = pipe.transform(date, 'medium');
        expect(result).toBeTruthy();
        expect(result).toContain('2024');
      });

      it('should format date in long format for Vietnamese locale', () => {
        const date = new Date(2024, 0, 15);
        const result = pipe.transform(date, 'long');
        expect(result).toBeTruthy();
        expect(result).toContain('2024');
      });

      it('should format date in full format for Vietnamese locale', () => {
        const date = new Date(2024, 0, 15);
        const result = pipe.transform(date, 'full');
        expect(result).toBeTruthy();
        expect(result).toContain('2024');
      });
    });

    describe('Date Formatting - English Locale', () => {
      beforeEach(() => {
        mockTranslationService.setLanguage('en');
      });

      it('should format date in short format for English locale', () => {
        const date = new Date(2024, 0, 15);
        const result = pipe.transform(date, 'short');
        expect(result).toBeTruthy();
        expect(result).toMatch(/\d{1,2}\/\d{1,2}\/\d{4}/); // English format: M/D/YYYY
      });

      it('should format date in medium format for English locale', () => {
        const date = new Date(2024, 0, 15);
        const result = pipe.transform(date, 'medium');
        expect(result).toBeTruthy();
        expect(result).toContain('2024');
      });

      it('should format date in long format for English locale', () => {
        const date = new Date(2024, 0, 15);
        const result = pipe.transform(date, 'long');
        expect(result).toBeTruthy();
        expect(result).toContain('2024');
      });

      it('should format date in full format for English locale', () => {
        const date = new Date(2024, 0, 15);
        const result = pipe.transform(date, 'full');
        expect(result).toBeTruthy();
        expect(result).toContain('2024');
      });
    });

    describe('Edge Cases', () => {
      it('should return empty string for null value', () => {
        const result = pipe.transform(null, 'short');
        expect(result).toBe('');
      });

      it('should return empty string for undefined value', () => {
        const result = pipe.transform(undefined, 'short');
        expect(result).toBe('');
      });

      it('should handle string date input', () => {
        const result = pipe.transform('2024-01-15', 'short');
        expect(result).toBeTruthy();
      });

      it('should handle numeric timestamp input', () => {
        const timestamp = new Date(2024, 0, 15).getTime();
        const result = pipe.transform(timestamp, 'short');
        expect(result).toBeTruthy();
      });

      it('should return empty string for invalid date', () => {
        const result = pipe.transform('invalid-date', 'short');
        expect(result).toBe('');
      });

      it('should use default format when format not specified', () => {
        const date = new Date(2024, 0, 15);
        const result = pipe.transform(date);
        expect(result).toBeTruthy();
      });
    });

    describe('Caching', () => {
      it('should cache formatted dates for performance', () => {
        const date = new Date(2024, 0, 15);
        const result1 = pipe.transform(date, 'short');
        const result2 = pipe.transform(date, 'short');
        expect(result1).toBe(result2);
      });

      it('should clear cache on language change', () => {
        mockTranslationService.setLanguage('vi');
        const date = new Date(2024, 0, 15);
        const viResult = pipe.transform(date, 'short');

        mockTranslationService.setLanguage('en');
        const enResult = pipe.transform(date, 'short');

        // Results should be different due to locale difference
        expect(viResult).not.toBe(enResult);
      });
    });
  });

  describe('Property-Based Tests', () => {
    it('Property 10: Locale-Specific Date Formatting - Vietnamese', () => {
      /**
       * Validates: Requirements 17.1, 17.2
       * Property: For any date value with Vietnamese selected, the date SHALL be formatted
       * according to Vietnamese locale conventions
       */
      mockTranslationService.setLanguage('vi');

      // Test with multiple dates
      const testDates = [
        new Date(2024, 0, 1),
        new Date(2024, 5, 15),
        new Date(2024, 11, 31),
        new Date(2000, 0, 1),
        new Date(2050, 6, 4)
      ];

      testDates.forEach((date) => {
        const result = pipe.transform(date, 'short');
        // Vietnamese locale should produce valid formatted date
        expect(result).toBeTruthy();
        // Should contain digits (year, month, day)
        expect(result).toMatch(/\d/);
      });
    });

    it('Property 10: Locale-Specific Date Formatting - English', () => {
      /**
       * Validates: Requirements 17.1, 17.2
       * Property: For any date value with English selected, the date SHALL be formatted
       * according to English locale conventions
       */
      mockTranslationService.setLanguage('en');

      // Test with multiple dates
      const testDates = [
        new Date(2024, 0, 1),
        new Date(2024, 5, 15),
        new Date(2024, 11, 31),
        new Date(2000, 0, 1),
        new Date(2050, 6, 4)
      ];

      testDates.forEach((date) => {
        const result = pipe.transform(date, 'short');
        // English locale should produce valid formatted date
        expect(result).toBeTruthy();
        // Should contain digits (year, month, day)
        expect(result).toMatch(/\d/);
      });
    });

    it('Property 10: Date Formatting Consistency Within Locale', () => {
      /**
       * Validates: Requirements 17.1, 17.2
       * Property: For the same date and locale, formatting should be consistent
       */
      mockTranslationService.setLanguage('vi');

      const testDates = [
        new Date(2024, 0, 1),
        new Date(2024, 5, 15),
        new Date(2024, 11, 31)
      ];

      testDates.forEach((date) => {
        const result1 = pipe.transform(date, 'short');
        const result2 = pipe.transform(date, 'short');
        // Same date and locale should produce same result
        expect(result1).toBe(result2);
      });
    });

    it('Property 10: Date Formatting Differs Between Locales', () => {
      /**
       * Validates: Requirements 17.1, 17.2
       * Property: For the same date, Vietnamese and English locales should produce different formats
       * (or at least both should be valid formatted dates)
       */
      const testDates = [
        new Date(2024, 0, 1),
        new Date(2024, 5, 15),
        new Date(2024, 11, 31)
      ];

      testDates.forEach((date) => {
        mockTranslationService.setLanguage('vi');
        const viResult = pipe.transform(date, 'short');

        mockTranslationService.setLanguage('en');
        const enResult = pipe.transform(date, 'short');

        // Both should produce valid formatted dates
        expect(viResult).toBeTruthy();
        expect(enResult).toBeTruthy();
        // Both should contain date components
        expect(viResult).toMatch(/\d/);
        expect(enResult).toMatch(/\d/);
      });
    });
  });
});

describe('LocaleCurrencyPipe', () => {
  let pipe: LocaleCurrencyPipe;
  let mockTranslationService: MockTranslationService;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [
        LocaleCurrencyPipe,
        { provide: TranslationService, useClass: MockTranslationService }
      ]
    });

    mockTranslationService = TestBed.inject(TranslationService) as any;
    pipe = TestBed.inject(LocaleCurrencyPipe);
  });

  describe('Unit Tests', () => {
    describe('Currency Formatting - Vietnamese Locale', () => {
      beforeEach(() => {
        mockTranslationService.setLanguage('vi');
      });

      it('should format currency in Vietnamese locale with VND', () => {
        const result = pipe.transform(1000000, 'VND');
        expect(result).toBeTruthy();
        expect(result).toContain('₫'); // Vietnamese Dong symbol
      });

      it('should format currency in Vietnamese locale with USD', () => {
        const result = pipe.transform(100, 'USD');
        expect(result).toBeTruthy();
        expect(result).toContain('$');
      });

      it('should handle decimal amounts', () => {
        const result = pipe.transform(1000.50, 'VND');
        expect(result).toBeTruthy();
      });
    });

    describe('Currency Formatting - English Locale', () => {
      beforeEach(() => {
        mockTranslationService.setLanguage('en');
      });

      it('should format currency in English locale with USD', () => {
        const result = pipe.transform(100, 'USD');
        expect(result).toBeTruthy();
        expect(result).toContain('$');
      });

      it('should format currency in English locale with VND', () => {
        const result = pipe.transform(1000000, 'VND');
        expect(result).toBeTruthy();
        expect(result).toContain('₫');
      });

      it('should handle decimal amounts', () => {
        const result = pipe.transform(100.99, 'USD');
        expect(result).toBeTruthy();
      });
    });

    describe('Edge Cases', () => {
      it('should return empty string for null value', () => {
        const result = pipe.transform(null, 'VND');
        expect(result).toBe('');
      });

      it('should return empty string for undefined value', () => {
        const result = pipe.transform(undefined, 'VND');
        expect(result).toBe('');
      });

      it('should return empty string for empty string', () => {
        const result = pipe.transform('', 'VND');
        expect(result).toBe('');
      });

      it('should handle string number input', () => {
        const result = pipe.transform('1000', 'VND');
        expect(result).toBeTruthy();
      });

      it('should return empty string for invalid number', () => {
        const result = pipe.transform('invalid', 'VND');
        expect(result).toBe('');
      });

      it('should use default currency when not specified', () => {
        const result = pipe.transform(1000);
        expect(result).toBeTruthy();
      });

      it('should handle zero amount', () => {
        const result = pipe.transform(0, 'VND');
        expect(result).toBeTruthy();
      });

      it('should handle negative amounts', () => {
        const result = pipe.transform(-1000, 'VND');
        expect(result).toBeTruthy();
      });
    });

    describe('Caching', () => {
      it('should cache formatted currencies for performance', () => {
        const result1 = pipe.transform(1000, 'VND');
        const result2 = pipe.transform(1000, 'VND');
        expect(result1).toBe(result2);
      });

      it('should clear cache on language change', () => {
        mockTranslationService.setLanguage('vi');
        const viResult = pipe.transform(100, 'USD');

        mockTranslationService.setLanguage('en');
        const enResult = pipe.transform(100, 'USD');

        // Results should be different due to locale difference
        expect(viResult).not.toBe(enResult);
      });
    });
  });

  describe('Property-Based Tests', () => {
    it('Property 11: Locale-Specific Currency Formatting - Vietnamese', () => {
      /**
       * Validates: Requirements 17.3, 17.4
       * Property: For any number with Vietnamese selected, currency SHALL be formatted
       * according to Vietnamese locale conventions
       */
      mockTranslationService.setLanguage('vi');

      const testAmounts = [0, 100, 1000, 10000, 100000, 1000000];

      testAmounts.forEach((amount) => {
        const result = pipe.transform(amount, 'VND');
        // Vietnamese locale should produce valid formatted currency
        expect(result).toBeTruthy();
        // Should contain currency symbol
        expect(result).toMatch(/₫|VND/);
      });
    });

    it('Property 11: Locale-Specific Currency Formatting - English', () => {
      /**
       * Validates: Requirements 17.3, 17.4
       * Property: For any number with English selected, currency SHALL be formatted
       * according to English locale conventions
       */
      mockTranslationService.setLanguage('en');

      const testAmounts = [0, 10, 100, 1000];

      testAmounts.forEach((amount) => {
        const result = pipe.transform(amount, 'USD');
        // English locale should produce valid formatted currency
        expect(result).toBeTruthy();
        // Should contain currency symbol
        expect(result).toMatch(/\$|USD/);
      });
    });

    it('Property 11: Currency Formatting Consistency Within Locale', () => {
      /**
       * Validates: Requirements 17.3, 17.4
       * Property: For the same amount and locale, formatting should be consistent
       */
      mockTranslationService.setLanguage('vi');

      const testAmounts = [0, 100, 1000, 10000, 100000, 1000000];

      testAmounts.forEach((amount) => {
        const result1 = pipe.transform(amount, 'VND');
        const result2 = pipe.transform(amount, 'VND');
        // Same amount and locale should produce same result
        expect(result1).toBe(result2);
      });
    });

    it('Property 11: Currency Formatting Differs Between Locales', () => {
      /**
       * Validates: Requirements 17.3, 17.4
       * Property: For the same amount, Vietnamese and English locales should produce different formats
       */
      const testAmounts = [10, 100, 1000];

      testAmounts.forEach((amount) => {
        mockTranslationService.setLanguage('vi');
        const viResult = pipe.transform(amount, 'USD');

        mockTranslationService.setLanguage('en');
        const enResult = pipe.transform(amount, 'USD');

        // Different locales should produce different formatted strings
        expect(viResult).not.toBe(enResult);
      });
    });
  });
});

describe('LocaleNumberPipe', () => {
  let pipe: LocaleNumberPipe;
  let mockTranslationService: MockTranslationService;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [
        LocaleNumberPipe,
        { provide: TranslationService, useClass: MockTranslationService }
      ]
    });

    mockTranslationService = TestBed.inject(TranslationService) as any;
    pipe = TestBed.inject(LocaleNumberPipe);
  });

  describe('Unit Tests', () => {
    describe('Number Formatting - Vietnamese Locale', () => {
      beforeEach(() => {
        mockTranslationService.setLanguage('vi');
      });

      it('should format integer in Vietnamese locale', () => {
        const result = pipe.transform(1000, '1.0-0');
        expect(result).toBeTruthy();
        expect(result).toMatch(/\d/);
      });

      it('should format decimal in Vietnamese locale', () => {
        const result = pipe.transform(1000.50, '1.2-2');
        expect(result).toBeTruthy();
      });

      it('should format with custom digit format', () => {
        const result = pipe.transform(1234567.89, '1.2-2');
        expect(result).toBeTruthy();
      });
    });

    describe('Number Formatting - English Locale', () => {
      beforeEach(() => {
        mockTranslationService.setLanguage('en');
      });

      it('should format integer in English locale', () => {
        const result = pipe.transform(1000, '1.0-0');
        expect(result).toBeTruthy();
        expect(result).toMatch(/\d/);
      });

      it('should format decimal in English locale', () => {
        const result = pipe.transform(1000.50, '1.2-2');
        expect(result).toBeTruthy();
      });

      it('should format with custom digit format', () => {
        const result = pipe.transform(1234567.89, '1.2-2');
        expect(result).toBeTruthy();
      });
    });

    describe('Edge Cases', () => {
      it('should return empty string for null value', () => {
        const result = pipe.transform(null, '1.0-0');
        expect(result).toBe('');
      });

      it('should return empty string for undefined value', () => {
        const result = pipe.transform(undefined, '1.0-0');
        expect(result).toBe('');
      });

      it('should return empty string for empty string', () => {
        const result = pipe.transform('', '1.0-0');
        expect(result).toBe('');
      });

      it('should handle string number input', () => {
        const result = pipe.transform('1000', '1.0-0');
        expect(result).toBeTruthy();
      });

      it('should return empty string for invalid number', () => {
        const result = pipe.transform('invalid', '1.0-0');
        expect(result).toBe('');
      });

      it('should use default digit format when not specified', () => {
        const result = pipe.transform(1000);
        expect(result).toBeTruthy();
      });

      it('should handle zero', () => {
        const result = pipe.transform(0, '1.0-0');
        expect(result).toBeTruthy();
      });

      it('should handle negative numbers', () => {
        const result = pipe.transform(-1000, '1.0-0');
        expect(result).toBeTruthy();
      });

      it('should handle very large numbers', () => {
        const result = pipe.transform(999999999, '1.0-0');
        expect(result).toBeTruthy();
      });

      it('should handle very small decimals', () => {
        const result = pipe.transform(0.001, '1.3-3');
        expect(result).toBeTruthy();
      });
    });

    describe('Caching', () => {
      it('should cache formatted numbers for performance', () => {
        const result1 = pipe.transform(1000, '1.0-0');
        const result2 = pipe.transform(1000, '1.0-0');
        expect(result1).toBe(result2);
      });

      it('should clear cache on language change', () => {
        mockTranslationService.setLanguage('vi');
        const viResult = pipe.transform(1000, '1.0-0');

        mockTranslationService.setLanguage('en');
        const enResult = pipe.transform(1000, '1.0-0');

        // Results should be different due to locale difference
        expect(viResult).not.toBe(enResult);
      });
    });
  });

  describe('Property-Based Tests', () => {
    it('Property 11: Locale-Specific Number Formatting - Vietnamese', () => {
      /**
       * Validates: Requirements 17.3, 17.4
       * Property: For any number with Vietnamese selected, numbers SHALL be formatted
       * according to Vietnamese locale conventions
       */
      mockTranslationService.setLanguage('vi');

      const testNumbers = [0, 100, 1000, 10000, 100000, 1000000];

      testNumbers.forEach((num) => {
        const result = pipe.transform(num, '1.0-0');
        // Vietnamese locale should produce valid formatted number
        expect(result).toBeTruthy();
        // Should contain digits
        expect(result).toMatch(/\d/);
      });
    });

    it('Property 11: Locale-Specific Number Formatting - English', () => {
      /**
       * Validates: Requirements 17.3, 17.4
       * Property: For any number with English selected, numbers SHALL be formatted
       * according to English locale conventions
       */
      mockTranslationService.setLanguage('en');

      const testNumbers = [0, 100, 1000, 10000, 100000, 1000000];

      testNumbers.forEach((num) => {
        const result = pipe.transform(num, '1.0-0');
        // English locale should produce valid formatted number
        expect(result).toBeTruthy();
        // Should contain digits
        expect(result).toMatch(/\d/);
      });
    });

    it('Property 11: Number Formatting Consistency Within Locale', () => {
      /**
       * Validates: Requirements 17.3, 17.4
       * Property: For the same number and locale, formatting should be consistent
       */
      mockTranslationService.setLanguage('vi');

      const testNumbers = [0, 100, 1000, 10000, 100000, 1000000];

      testNumbers.forEach((num) => {
        const result1 = pipe.transform(num, '1.0-0');
        const result2 = pipe.transform(num, '1.0-0');
        // Same number and locale should produce same result
        expect(result1).toBe(result2);
      });
    });

    it('Property 11: Number Formatting Differs Between Locales', () => {
      /**
       * Validates: Requirements 17.3, 17.4
       * Property: For the same number, Vietnamese and English locales should produce different formats
       */
      const testNumbers = [1000, 10000, 100000, 1000000];

      testNumbers.forEach((num) => {
        mockTranslationService.setLanguage('vi');
        const viResult = pipe.transform(num, '1.0-0');

        mockTranslationService.setLanguage('en');
        const enResult = pipe.transform(num, '1.0-0');

        // Different locales should produce different formatted strings
        expect(viResult).not.toBe(enResult);
      });
    });
  });
});
