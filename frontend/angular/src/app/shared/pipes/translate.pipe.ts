import { Pipe, PipeTransform, ChangeDetectorRef, OnDestroy, inject, Optional } from '@angular/core';
import { TranslationService } from '../../core/services/translation.service';
import { Subject } from 'rxjs';
import { takeUntil } from 'rxjs/operators';

/**
 * Translate Pipe
 * Provides template-level translation lookup with parameter interpolation and caching
 *
 * Usage:
 *   {{ 'dashboard.title' | translate }}
 *   {{ 'common.welcome_message' | translate: { name: userName } }}
 */
@Pipe({
  name: 'translate',
  standalone: true,
  pure: false
})
export class TranslatePipe implements PipeTransform, OnDestroy {
  private translationService = inject(TranslationService);
  private changeDetectorRef = inject(ChangeDetectorRef, { optional: true });
  private destroy$ = new Subject<void>();

  // Cache for translated values to optimize performance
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
   * Transform translation key to translated string
   * @param key Translation key (e.g., 'dashboard.title') or null
   * @param params Optional parameters for interpolation
   * @returns Translated string
   */
  transform(key: string | null, params?: Record<string, any>): string {
    if (!key) {
      return '';
    }

    // Generate cache key including parameters
    const cacheKey = this.generateCacheKey(key, params);

    // Check if translation is cached
    if (this.cache.has(cacheKey)) {
      return this.cache.get(cacheKey)!;
    }

    // Get translation from service
    const translated = this.translationService.translate(key, params);

    // Cache the result
    this.cache.set(cacheKey, translated);

    return translated;
  }

  /**
   * Generate cache key from translation key and parameters
   * @param key Translation key
   * @param params Optional parameters
   * @returns Cache key
   */
  private generateCacheKey(key: string, params?: Record<string, any>): string {
    if (!params || Object.keys(params).length === 0) {
      return key;
    }
    return `${key}:${JSON.stringify(params)}`;
  }

  /**
   * Clean up subscriptions on pipe destruction
   */
  ngOnDestroy(): void {
    this.destroy$.next();
    this.destroy$.complete();
  }
}
