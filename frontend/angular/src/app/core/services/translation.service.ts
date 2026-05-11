import { Injectable } from '@angular/core';
import { BehaviorSubject, Observable } from 'rxjs';
import {
  DEFAULT_LANGUAGE,
  LANGUAGE_STORAGE_KEY,
  SUPPORTED_LANGUAGES,
  ITranslationService,
  LanguageConfig
} from '../models/translation.models';

/**
 * Translation Service
 * Manages language selection, translation lookup, and language persistence
 */
@Injectable({
  providedIn: 'root'
})
export class TranslationService implements ITranslationService {
  private currentLanguage$ = new BehaviorSubject<string>(DEFAULT_LANGUAGE);
  private translations: Map<string, any> = new Map();
  private supportedLanguageCodes: string[] = SUPPORTED_LANGUAGES.map(lang => lang.code);

  /**
   * Observable for language changes
   * Emits new language code when language is switched
   */
  languageChange$: Observable<string> = this.currentLanguage$.asObservable();

  constructor() {}

  /**
   * Initialize service on app startup
   * Loads stored language preference or default language
   */
  async initialize(): Promise<void> {
    try {
      // Load stored language or use default
      const storedLanguage = this.getStoredLanguage();
      const language: string = storedLanguage && this.isValidLanguage(storedLanguage)
        ? storedLanguage
        : DEFAULT_LANGUAGE;

      // Load default language resources
      await this.loadLanguageResources(language);
      this.currentLanguage$.next(language);
    } catch (error) {
      console.error('Failed to initialize Translation Service', error);
      // Fallback to default language
      await this.loadLanguageResources(DEFAULT_LANGUAGE);
      this.currentLanguage$.next(DEFAULT_LANGUAGE);
    }
  }

  /**
   * Get translated string by key
   * @param key Translation key (e.g., 'dashboard.title')
   * @param params Optional parameters for interpolation
   * @returns Translated string or key as fallback
   */
  translate(key: string, params?: Record<string, any>): string {
    const currentLang = this.currentLanguage$.value;
    const resources = this.translations.get(currentLang) || {};

    const value = this.getNestedValue(resources, key);

    if (value === undefined) {
      console.warn(`Missing translation key: ${key}`);
      return key; // Fallback to key
    }

    return this.interpolateParams(value, params);
  }

  /**
   * Change current language
   * @param language Language code (e.g., 'en', 'vi')
   * @returns Promise that resolves when language is switched
   */
  async setLanguage(language: string): Promise<void> {
    if (!this.isValidLanguage(language)) {
      console.warn(`Invalid language: ${language}`);
      return;
    }

    // Load resources if not cached
    if (!this.translations.has(language)) {
      await this.loadLanguageResources(language);
    }

    // Update state and persist
    this.currentLanguage$.next(language);
    this.storeLanguagePreference(language);
  }

  /**
   * Get current language code
   * @returns Current language code
   */
  getCurrentLanguage(): string {
    return this.currentLanguage$.value;
  }

  /**
   * Get current locale
   * @returns Current locale string
   */
  getCurrentLocale(): string {
    const language = this.getCurrentLanguage();
    const config = SUPPORTED_LANGUAGES.find(lang => lang.code === language);
    return config?.locale || 'vi-VN';
  }

  /**
   * Get nested value from object using dot notation
   * @param obj Object to search
   * @param path Dot-separated path (e.g., 'dashboard.title')
   * @returns Value at path or undefined
   */
  private getNestedValue(obj: any, path: string): any {
    // First, try to get the value directly (for flat keys)
    if (path in obj) {
      return obj[path];
    }
    
    // If not found, try nested navigation (for nested objects)
    const keys = path.split('.');
    let current = obj;

    for (const key of keys) {
      if (current && typeof current === 'object' && key in current) {
        current = current[key];
      } else {
        return undefined;
      }
    }

    return current;
  }

  /**
   * Interpolate parameters into translated string
   * @param template Template string with {param} placeholders
   * @param params Parameters to interpolate
   * @returns Interpolated string
   */
  private interpolateParams(template: string, params?: Record<string, any>): string {
    if (!params || typeof template !== 'string') {
      return template;
    }

    let result = template;
    for (const [key, value] of Object.entries(params)) {
      const placeholder = `{${key}}`;
      result = result.replace(new RegExp(placeholder, 'g'), String(value));
    }

    return result;
  }

  /**
   * Load translation resources for a language
   * @param language Language code
   */
  private async loadLanguageResources(language: string): Promise<void> {
    if (this.translations.has(language)) {
      return; // Already cached
    }

    try {
      // Load all feature modules for the language
      const resources = await Promise.all([
        this.loadModule('common', language),
        this.loadModule('dashboard', language),
        this.loadModule('products', language),
        this.loadModule('customers', language),
        this.loadModule('orders', language),
        this.loadModule('basket', language),
        this.loadModule('reports', language),
        this.loadModule('auth', language),
        this.loadModule('inventory', language),
        this.loadModule('vouchers', language),
        this.loadModule('history', language),
      ]);

      // Merge all resources
      const merged = resources.reduce((acc, curr) => ({
        ...acc,
        ...curr
      }), {});

      this.translations.set(language, merged);
    } catch (error) {
      console.error(`Failed to load language resources for ${language}`, error);
      // Set empty object as fallback
      this.translations.set(language, {});
    }
  }

  /**
   * Flatten nested object with dot notation keys
   * @param obj Object to flatten
   * @param prefix Prefix for keys
   * @returns Flattened object
   */
  private flattenObject(obj: any, prefix: string = ''): any {
    const result: any = {};

    for (const [key, value] of Object.entries(obj)) {
      const newKey = prefix ? `${prefix}.${key}` : key;

      if (typeof value === 'object' && value !== null && !Array.isArray(value)) {
        Object.assign(result, this.flattenObject(value, newKey));
      } else {
        result[newKey] = value;
      }
    }

    return result;
  }

  /**
   * Load a single translation module
   * @param module Module name
   * @param language Language code
   * @returns Module translations
   */
  private async loadModule(module: string, language: string): Promise<any> {
    try {
      const url = `/assets/i18n/${language}/${module}.json`;
      let response = await fetch(url);
      
      // Handle 304 (Not Modified) responses by retrying with cache-busting parameter
      if (response.status === 304) {
        const cacheBustUrl = `${url}?v=${Date.now()}`;
        response = await fetch(cacheBustUrl);
      }
      
      if (!response.ok) {
        console.warn(`Failed to load ${module} translations for ${language}: HTTP ${response.status}`);
        return {};
      }
      
      const data = await response.json();
      // Flatten the data with module prefix
      return this.flattenObject(data, module);
    } catch (error) {
      console.warn(`Error loading ${module} translations for ${language}:`, error);
      return {};
    }
  }

  /**
   * Get stored language from localStorage
   * @returns Stored language code or null
   */
  private getStoredLanguage(): string | null {
    try {
      return localStorage.getItem(LANGUAGE_STORAGE_KEY);
    } catch (error) {
      console.warn('localStorage unavailable', error);
      return null;
    }
  }

  /**
   * Store language preference in localStorage
   * @param language Language code
   */
  private storeLanguagePreference(language: string): void {
    try {
      localStorage.setItem(LANGUAGE_STORAGE_KEY, language);
    } catch (error) {
      console.warn('Unable to store language preference', error);
    }
  }

  /**
   * Check if language is valid
   * @param language Language code to validate
   * @returns True if language is valid
   */
  private isValidLanguage(language: string | null): boolean {
    return language !== null && this.supportedLanguageCodes.includes(language);
  }
}
