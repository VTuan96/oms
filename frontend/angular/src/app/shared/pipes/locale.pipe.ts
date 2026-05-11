import { Pipe, PipeTransform, ChangeDetectorRef, OnDestroy, inject, Optional } from '@angular/core';
import { TranslationService } from '../../core/services/translation.service';
import { Subject } from 'rxjs';
import { takeUntil } from 'rxjs/operators';

/**
 * Locale Pipe
 * Provides locale-specific formatting for dates and numbers/currency
 *
 * Usage:
 *   {{ orderDate | localeDate: 'short' }}
 *   {{ price | localeCurrency: 'VND' }}
 *   {{ quantity | localeNumber }}
 */
@Pipe({
  name: 'localeDate',
  standalone: true,
  pure: false
})
export class LocaleDatePipe implements PipeTransform, OnDestroy {
  private translationService = inject(TranslationService);
  private changeDetectorRef = inject(ChangeDetectorRef, { optional: true });
  private destroy$ = new Subject<void>();

  // Cache for formatted values to optimize performance
  private cache = new Map<string, string>();

  constructor() {
    // Subscribe to language changes to invalidate cache and trigger updates
    this.translationService.languageChange$
      .pipe(takeUntil(this.destroy$))
      .subscribe(() => {
        this.cache.clear();
        if (this.changeDetectorRef) {
          this.changeDetectorRef.markForCheck();
        }
      });
  }

  /**
   * Transform date to locale-specific format
   * @param value Date value to format
   * @param format Format string ('short', 'medium', 'long', 'full')
   * @returns Formatted date string
   */
  transform(value: Date | string | number | null | undefined, format: string = 'short'): string {
    if (!value) {
      return '';
    }

    try {
      // Convert to Date if needed
      const date = value instanceof Date ? value : new Date(value);

      // Validate date
      if (isNaN(date.getTime())) {
        return '';
      }

      // Generate cache key
      const cacheKey = this.generateCacheKey(date, format);

      // Check if formatted value is cached
      if (this.cache.has(cacheKey)) {
        return this.cache.get(cacheKey)!;
      }

      // Get current locale
      const locale = this.translationService.getCurrentLocale();

      // Format date based on format string
      const formatted = this.formatDate(date, format, locale);

      // Cache the result
      this.cache.set(cacheKey, formatted);

      return formatted;
    } catch (error) {
      console.error('Error formatting date:', error);
      return '';
    }
  }

  /**
   * Format date according to locale and format string
   * @param date Date to format
   * @param format Format string
   * @param locale Locale string
   * @returns Formatted date string
   */
  private formatDate(date: Date, format: string, locale: string): string {
    const options: Intl.DateTimeFormatOptions = this.getDateFormatOptions(format);
    return new Intl.DateTimeFormat(locale, options).format(date);
  }

  /**
   * Get Intl.DateTimeFormat options based on format string
   * @param format Format string
   * @returns DateTimeFormatOptions
   */
  private getDateFormatOptions(format: string): Intl.DateTimeFormatOptions {
    switch (format) {
      case 'short':
        return { year: 'numeric', month: '2-digit', day: '2-digit' };
      case 'medium':
        return { year: 'numeric', month: 'short', day: 'numeric' };
      case 'long':
        return { year: 'numeric', month: 'long', day: 'numeric' };
      case 'full':
        return { weekday: 'long', year: 'numeric', month: 'long', day: 'numeric' };
      default:
        return { year: 'numeric', month: '2-digit', day: '2-digit' };
    }
  }

  /**
   * Generate cache key from date and format
   * @param date Date value
   * @param format Format string
   * @returns Cache key
   */
  private generateCacheKey(date: Date, format: string): string {
    return `${date.getTime()}:${format}`;
  }

  /**
   * Clean up subscriptions on pipe destruction
   */
  ngOnDestroy(): void {
    this.destroy$.next();
    this.destroy$.complete();
  }
}

/**
 * Locale Currency Pipe
 * Provides locale-specific currency formatting
 */
@Pipe({
  name: 'localeCurrency',
  standalone: true,
  pure: false
})
export class LocaleCurrencyPipe implements PipeTransform, OnDestroy {
  private translationService = inject(TranslationService);
  private changeDetectorRef = inject(ChangeDetectorRef, { optional: true });
  private destroy$ = new Subject<void>();

  // Cache for formatted values to optimize performance
  private cache = new Map<string, string>();

  constructor() {
    // Subscribe to language changes to invalidate cache and trigger updates
    this.translationService.languageChange$
      .pipe(takeUntil(this.destroy$))
      .subscribe(() => {
        this.cache.clear();
        if (this.changeDetectorRef) {
          this.changeDetectorRef.markForCheck();
        }
      });
  }

  /**
   * Transform number to locale-specific currency format
   * @param value Number value to format
   * @param currency Currency code (e.g., 'VND', 'USD')
   * @returns Formatted currency string
   */
  transform(value: number | string | null | undefined, currency: string = 'VND'): string {
    if (value === null || value === undefined || value === '') {
      return '';
    }

    try {
      // Convert to number if needed
      const num = typeof value === 'string' ? parseFloat(value) : value;

      // Validate number
      if (isNaN(num)) {
        return '';
      }

      // Generate cache key
      const cacheKey = this.generateCacheKey(num, currency);

      // Check if formatted value is cached
      if (this.cache.has(cacheKey)) {
        return this.cache.get(cacheKey)!;
      }

      // Get current locale
      const locale = this.translationService.getCurrentLocale();

      // Format currency
      const formatted = new Intl.NumberFormat(locale, {
        style: 'currency',
        currency: currency,
        minimumFractionDigits: 0,
        maximumFractionDigits: 2
      }).format(num);

      // Cache the result
      this.cache.set(cacheKey, formatted);

      return formatted;
    } catch (error) {
      console.error('Error formatting currency:', error);
      return '';
    }
  }

  /**
   * Generate cache key from number and currency
   * @param num Number value
   * @param currency Currency code
   * @returns Cache key
   */
  private generateCacheKey(num: number, currency: string): string {
    return `${num}:${currency}`;
  }

  /**
   * Clean up subscriptions on pipe destruction
   */
  ngOnDestroy(): void {
    this.destroy$.next();
    this.destroy$.complete();
  }
}

/**
 * Locale Number Pipe
 * Provides locale-specific number formatting
 */
@Pipe({
  name: 'localeNumber',
  standalone: true,
  pure: false
})
export class LocaleNumberPipe implements PipeTransform, OnDestroy {
  private translationService = inject(TranslationService);
  private changeDetectorRef = inject(ChangeDetectorRef, { optional: true });
  private destroy$ = new Subject<void>();

  // Cache for formatted values to optimize performance
  private cache = new Map<string, string>();

  constructor() {
    // Subscribe to language changes to invalidate cache and trigger updates
    this.translationService.languageChange$
      .pipe(takeUntil(this.destroy$))
      .subscribe(() => {
        this.cache.clear();
        if (this.changeDetectorRef) {
          this.changeDetectorRef.markForCheck();
        }
      });
  }

  /**
   * Transform number to locale-specific format
   * @param value Number value to format
   * @param digits Digits format (e.g., '1.2-2' for min 1 digit, max 2 decimal places)
   * @returns Formatted number string
   */
  transform(value: number | string | null | undefined, digits: string = '1.0-0'): string {
    if (value === null || value === undefined || value === '') {
      return '';
    }

    try {
      // Convert to number if needed
      const num = typeof value === 'string' ? parseFloat(value) : value;

      // Validate number
      if (isNaN(num)) {
        return '';
      }

      // Generate cache key
      const cacheKey = this.generateCacheKey(num, digits);

      // Check if formatted value is cached
      if (this.cache.has(cacheKey)) {
        return this.cache.get(cacheKey)!;
      }

      // Get current locale
      const locale = this.translationService.getCurrentLocale();

      // Parse digits format
      const [minIntegerDigits, fractionDigits] = this.parseDigitsFormat(digits);

      // Format number
      const formatted = new Intl.NumberFormat(locale, {
        minimumIntegerDigits: minIntegerDigits,
        minimumFractionDigits: fractionDigits.min,
        maximumFractionDigits: fractionDigits.max
      }).format(num);

      // Cache the result
      this.cache.set(cacheKey, formatted);

      return formatted;
    } catch (error) {
      console.error('Error formatting number:', error);
      return '';
    }
  }

  /**
   * Parse digits format string (e.g., '1.2-2')
   * @param digits Digits format string
   * @returns [minIntegerDigits, { min, max }]
   */
  private parseDigitsFormat(digits: string): [number, { min: number; max: number }] {
    const parts = digits.split('.');
    const minIntegerDigits = parseInt(parts[0], 10) || 1;

    if (parts.length === 1) {
      return [minIntegerDigits, { min: 0, max: 0 }];
    }

    const fractionParts = parts[1].split('-');
    const minFractionDigits = parseInt(fractionParts[0], 10) || 0;
    const maxFractionDigits = parseInt(fractionParts[1], 10) || minFractionDigits;

    return [minIntegerDigits, { min: minFractionDigits, max: maxFractionDigits }];
  }

  /**
   * Generate cache key from number and digits format
   * @param num Number value
   * @param digits Digits format
   * @returns Cache key
   */
  private generateCacheKey(num: number, digits: string): string {
    return `${num}:${digits}`;
  }

  /**
   * Clean up subscriptions on pipe destruction
   */
  ngOnDestroy(): void {
    this.destroy$.next();
    this.destroy$.complete();
  }
}
