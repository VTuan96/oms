/**
 * Translation Resource Interface
 * Represents a collection of translated strings for a specific language
 */
export interface TranslationResource {
  [key: string]: string | TranslationResource;
}

/**
 * Language Configuration Interface
 * Represents metadata about a supported language
 */
export interface LanguageConfig {
  code: string;
  label: string;
  locale: string;
}

/**
 * Translation Service Contract Interface
 * Defines the public API for the Translation Service
 */
export interface ITranslationService {
  /**
   * Get translated string by key
   * @param key Translation key (e.g., 'dashboard.title')
   * @param params Optional parameters for interpolation
   * @returns Translated string or key as fallback
   */
  translate(key: string, params?: Record<string, any>): string;

  /**
   * Change current language
   * @param language Language code (e.g., 'en', 'vi')
   * @returns Promise that resolves when language is switched
   */
  setLanguage(language: string): Promise<void>;

  /**
   * Get current language code
   * @returns Current language code
   */
  getCurrentLanguage(): string;

  /**
   * Get current locale
   * @returns Current locale string
   */
  getCurrentLocale(): string;

  /**
   * Observable for language changes
   * Emits new language code when language is switched
   */
  languageChange$: any; // Observable<string>

  /**
   * Initialize service on app startup
   * Loads stored language preference or default language
   * @returns Promise that resolves when initialization is complete
   */
  initialize(): Promise<void>;
}

/**
 * Supported Languages Configuration
 */
export const SUPPORTED_LANGUAGES: LanguageConfig[] = [
  {
    code: 'en',
    label: 'English',
    locale: 'en-US'
  },
  {
    code: 'vi',
    label: 'Tiếng Việt',
    locale: 'vi-VN'
  }
];

/**
 * Default Language Configuration
 */
export const DEFAULT_LANGUAGE = 'vi';

/**
 * localStorage Key for Language Preference
 */
export const LANGUAGE_STORAGE_KEY = 'app-language';
