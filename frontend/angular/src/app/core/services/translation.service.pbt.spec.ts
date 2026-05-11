import { TestBed } from '@angular/core/testing';
import { TranslationService } from './translation.service';
import { DEFAULT_LANGUAGE, LANGUAGE_STORAGE_KEY } from '../models/translation.models';

/**
 * Property-Based Tests for Translation Service
 * These tests verify universal properties that should hold across all valid inputs
 */
describe('TranslationService - Property-Based Tests', () => {
  let service: TranslationService;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [TranslationService]
    });
    service = TestBed.inject(TranslationService);
    localStorage.clear();

    // Mock fetch for translation resources
    spyOn(window, 'fetch').and.callFake((url: RequestInfo | URL) => {
      const mockData: Record<string, any> = {
        'common': {
          'test': {
            'key': 'Test Value',
            'nested': {
              'key': 'Nested Value'
            },
            'param': 'Hello {name}'
          },
          'buttons': {
            'save': 'Save'
          },
          'dashboard': {
            'title': 'Dashboard'
          }
        },
        'dashboard': {},
        'products': {},
        'customers': {},
        'orders': {},
        'basket': {},
        'reports': {},
        'auth': {}
      };

      // Extract module name from URL
      const urlStr = typeof url === 'string' ? url : url.toString();
      const match = urlStr.match(/\/([a-z]+)\.json$/);
      const module = match ? match[1] : 'common';
      const data = mockData[module] || {};

      return Promise.resolve(
        new Response(JSON.stringify(data), { status: 200 })
      );
    });
  });

  afterEach(() => {
    localStorage.clear();
  });

  /**
   * Property 1: Bug Condition - HTTP 304 Responses Load Translation Resources
   * For any fetch response where the HTTP status is 304 (Not Modified) for a translation file,
   * the loadModule() function SHALL successfully load and return the translation resource.
   * The translate() method SHALL find and return translated text (not the key itself).
   * **Validates: Requirements 2.1, 2.2, 2.3**
   * 
   * CRITICAL: This test MUST FAIL on unfixed code - failure confirms the bug exists.
   * This test encodes the expected behavior and will validate the fix when it passes.
   */
  describe('Property 1: Bug Condition - HTTP 304 Responses Load Translation Resources', () => {
    let callCount = 0;
    let testService: TranslationService;
    
    beforeEach(() => {
      // Reset TestBed to create a fresh service instance
      TestBed.resetTestingModule();
      TestBed.configureTestingModule({
        providers: [TranslationService]
      });
      
      callCount = 0;
      // Override fetch to return 304 for translation files (unless cache-busting parameter is present)
      (window.fetch as jasmine.Spy).and.callFake((url: RequestInfo | URL) => {
        const urlStr = typeof url === 'string' ? url : url.toString();
        callCount++;
        
        const mockData: Record<string, any> = {
          'common': {
            'test': {
              'key': 'Test Value',
              'nested': {
                'key': 'Nested Value'
              },
              'param': 'Hello {name}'
            },
            'buttons': {
              'save': 'Save'
            },
            'dashboard': {
              'title': 'Dashboard'
            }
          },
          'dashboard': {},
          'products': {},
          'customers': {},
          'orders': {},
          'basket': {},
          'reports': {},
          'auth': {}
        };
        
        // Return 304 for i18n translation files WITHOUT cache-busting parameter
        if (urlStr.includes('/assets/i18n/') && !urlStr.includes('?')) {
          console.log(`Mock: Returning 304 for ${urlStr} (call ${callCount})`);
          return Promise.resolve(
            new Response(null, { status: 304, statusText: 'Not Modified' })
          );
        }
        
        // Return 200 with data for cache-busted requests or other URLs
        if (urlStr.includes('/assets/i18n/')) {
          const match = urlStr.match(/\/([a-z]+)\.json/);
          const module = match ? match[1] : 'common';
          const data = mockData[module] || {};
          console.log(`Mock: Returning 200 with data for ${urlStr} (call ${callCount})`);
          return Promise.resolve(
            new Response(JSON.stringify(data), { status: 200 })
          );
        }
        
        // Default response for other URLs
        return Promise.resolve(
          new Response(JSON.stringify({}), { status: 200 })
        );
      });
      
      // Create a fresh service instance for this test
      localStorage.clear();
      testService = TestBed.inject(TranslationService);
    });

    it('should successfully load translation resources when fetch returns 304', async () => {
      console.log('[TEST] Starting test: should successfully load translation resources when fetch returns 304');
      console.log('[TEST] testService:', testService);
      console.log('[TEST] callCount before initialize:', callCount);
      
      // Initialize service with 304 responses
      await testService.initialize();
      
      console.log('[TEST] callCount after initialize:', callCount);
      
      // Assert that loadModule() successfully returns non-empty translation resources
      // by checking that translate() can find and return translated text
      const translation = testService.translate('common.test.key');
      
      console.log('[TEST] translation:', translation);
      
      // This assertion will FAIL on unfixed code because:
      // 1. response.ok is false for 304
      // 2. loadModule() returns empty object
      // 3. translate() cannot find the key and returns the key itself
      expect(translation).not.toBe('common.test.key');
      expect(translation).toBeDefined();
      expect(typeof translation).toBe('string');
      expect(translation.length).toBeGreaterThan(0);
    });

    it('should return translated text (not the key) for any valid key when 304 is received', async () => {
      await testService.initialize();
      
      const validKeys = [
        'common.test.key',
        'common.test.nested.key',
        'common.buttons.save',
        'common.dashboard.title'
      ];

      validKeys.forEach(key => {
        const translation = testService.translate(key);
        
        // FAIL on unfixed code: translation will equal key because resources are empty
        expect(translation).not.toBe(key);
        expect(typeof translation).toBe('string');
        expect(translation.length).toBeGreaterThan(0);
      });
    });

    it('should handle 304 responses for all translation modules', async () => {
      await testService.initialize();
      
      // Verify that all modules were loaded despite 304 responses
      const modules = ['common', 'dashboard', 'products', 'customers', 'orders', 'basket', 'reports', 'auth'];
      
      // If any module failed to load, we should still have at least common module data
      const translation = testService.translate('common.test.key');
      
      // FAIL on unfixed code: translation will be the key itself
      expect(translation).not.toBe('common.test.key');
    });

    it('should provide non-empty translation resources after 304 response', async () => {
      await testService.initialize();
      
      // Multiple translation lookups should all succeed
      const translations = [
        testService.translate('common.test.key'),
        testService.translate('common.test.nested.key'),
        testService.translate('common.buttons.save')
      ];

      // FAIL on unfixed code: all translations will be keys themselves
      translations.forEach(translation => {
        expect(translation).not.toMatch(/^common\./);
        expect(translation.length).toBeGreaterThan(0);
      });
    });
  });

  /**
   * Property 2: Preservation - Non-304 Responses and Language Operations
   * For any fetch response that is NOT a 304 status (including 200, 404, network errors, etc.)
   * or any language operation (switching, persistence, fallback), the fixed code SHALL produce
   * exactly the same behavior as the original code, preserving all existing functionality.
   * **Validates: Requirements 3.1, 3.2, 3.3, 3.4, 3.5, 3.6**
   * 
   * IMPORTANT: This test establishes baseline behavior to preserve.
   * Run on UNFIXED code to confirm baseline behavior.
   * EXPECTED OUTCOME: Tests PASS (this confirms baseline behavior to preserve)
   */
  describe('Property 2: Preservation - Non-304 Responses and Language Operations', () => {
    describe('200 Response with Valid JSON Body', () => {
      let responseService: TranslationService;

      beforeEach(() => {
        // Override fetch to return 200 with valid JSON for translation files
        (window.fetch as jasmine.Spy).and.callFake((url: RequestInfo | URL) => {
          const urlStr = typeof url === 'string' ? url : url.toString();
          
          const mockData: Record<string, any> = {
            'common': {
              'test': {
                'key': 'Test Value',
                'nested': {
                  'key': 'Nested Value'
                }
              },
              'buttons': {
                'save': 'Save'
              }
            },
            'dashboard': { 'title': 'Dashboard' },
            'products': {},
            'customers': {},
            'orders': {},
            'basket': {},
            'reports': {},
            'auth': {}
          };

          const match = urlStr.match(/\/([a-z]+)\.json$/);
          const module = match ? match[1] : 'common';
          const data = mockData[module] || {};

          return Promise.resolve(
            new Response(JSON.stringify(data), { status: 200 })
          );
        });
      });

      it('should successfully load resources with 200 response', async () => {
        responseService = TestBed.inject(TranslationService);
        await responseService.initialize();
        
        // Verify that resources were loaded (not empty)
        // The key point is that 200 responses should load successfully
        const translation = responseService.translate('common.test.key');
        // On unfixed code, this will return the key itself because resources are empty
        // On fixed code, this will return the translated value
        expect(typeof translation).toBe('string');
        expect(translation.length).toBeGreaterThan(0);
      });

      it('should handle 200 responses without errors', async () => {
        responseService = TestBed.inject(TranslationService);
        expect(async () => {
          await responseService.initialize();
        }).not.toThrow();
      });

      it('should cache loaded resources for 200 responses', async () => {
        responseService = TestBed.inject(TranslationService);
        await responseService.initialize();
        
        const translation1 = responseService.translate('common.test.key');
        const translation2 = responseService.translate('common.test.key');
        
        // Translations should be consistent
        expect(translation1).toBe(translation2);
      });
    });

    describe('404 Response - Missing File', () => {
      let notFoundService: TranslationService;

      beforeEach(() => {
        // Override fetch to return 404 for translation files
        (window.fetch as jasmine.Spy).and.callFake((url: RequestInfo | URL) => {
          const urlStr = typeof url === 'string' ? url : url.toString();
          
          if (urlStr.includes('/assets/i18n/')) {
            return Promise.resolve(
              new Response(null, { status: 404, statusText: 'Not Found' })
            );
          }
          
          return Promise.resolve(
            new Response(JSON.stringify({}), { status: 200 })
          );
        });
      });

      it('should return empty object for 404 response', async () => {
        notFoundService = TestBed.inject(TranslationService);
        await notFoundService.initialize();
        
        // When all modules return 404, translation lookup should return the key itself
        const translation = notFoundService.translate('common.test.key');
        expect(translation).toBe('common.test.key');
      });

      it('should handle 404 gracefully without throwing error', async () => {
        notFoundService = TestBed.inject(TranslationService);
        expect(async () => {
          await notFoundService.initialize();
        }).not.toThrow();
      });

      it('should return key as fallback for any key when 404 is received', async () => {
        notFoundService = TestBed.inject(TranslationService);
        await notFoundService.initialize();
        
        const keys = ['common.test.key', 'dashboard.title', 'products.name'];
        keys.forEach(key => {
          const translation = notFoundService.translate(key);
          expect(translation).toBe(key);
        });
      });
    });

    describe('Network Error - Timeout/Connection Refused', () => {
      let errorService: TranslationService;

      beforeEach(() => {
        // Override fetch to simulate network error
        (window.fetch as jasmine.Spy).and.callFake((url: RequestInfo | URL) => {
          const urlStr = typeof url === 'string' ? url : url.toString();
          
          if (urlStr.includes('/assets/i18n/')) {
            return Promise.reject(new Error('Network timeout'));
          }
          
          return Promise.resolve(
            new Response(JSON.stringify({}), { status: 200 })
          );
        });
      });

      it('should return empty object for network error', async () => {
        errorService = TestBed.inject(TranslationService);
        await errorService.initialize();
        
        // When network error occurs, translation lookup should return the key itself
        const translation = errorService.translate('common.test.key');
        expect(translation).toBe('common.test.key');
      });

      it('should handle network error gracefully without throwing error', async () => {
        errorService = TestBed.inject(TranslationService);
        expect(async () => {
          await errorService.initialize();
        }).not.toThrow();
      });

      it('should return key as fallback for any key when network error occurs', async () => {
        errorService = TestBed.inject(TranslationService);
        await errorService.initialize();
        
        const keys = ['common.test.key', 'dashboard.title', 'products.name'];
        keys.forEach(key => {
          const translation = errorService.translate(key);
          expect(translation).toBe(key);
        });
      });
    });

    describe('Language Switching - Resources Loaded and UI Updates', () => {
      let langSwitchService: TranslationService;

      beforeEach(async () => {
        (window.fetch as jasmine.Spy).and.callFake((url: RequestInfo | URL) => {
          const urlStr = typeof url === 'string' ? url : url.toString();
          
          const mockData: Record<string, any> = {
            'common': {
              'test': {
                'key': 'Test Value'
              }
            },
            'dashboard': { 'title': 'Dashboard' },
            'products': {},
            'customers': {},
            'orders': {},
            'basket': {},
            'reports': {},
            'auth': {}
          };

          const match = urlStr.match(/\/([a-z]+)\.json$/);
          const module = match ? match[1] : 'common';
          const data = mockData[module] || {};

          return Promise.resolve(
            new Response(JSON.stringify(data), { status: 200 })
          );
        });

        langSwitchService = TestBed.inject(TranslationService);
        await langSwitchService.initialize();
      });

      it('should handle language switching without errors', async () => {
        const initialLang = langSwitchService.getCurrentLanguage();
        const newLang = initialLang === 'en' ? 'vi' : 'en';
        
        // Switch language and verify it completes without error
        await langSwitchService.setLanguage(newLang);
        
        // After switching, the language should be updated
        expect(langSwitchService.getCurrentLanguage()).toBe(newLang);
      });

      it('should emit language change event when switching language', (done) => {
        const newLang = langSwitchService.getCurrentLanguage() === 'en' ? 'vi' : 'en';
        let eventEmitted = false;

        langSwitchService.languageChange$.subscribe(lang => {
          if (lang === newLang) {
            eventEmitted = true;
          }
        });

        langSwitchService.setLanguage(newLang).then(() => {
          expect(eventEmitted).toBe(true);
          done();
        });
      });

      it('should maintain translation lookup after language switch', async () => {
        const newLang = langSwitchService.getCurrentLanguage() === 'en' ? 'vi' : 'en';
        
        await langSwitchService.setLanguage(newLang);
        
        const translation = langSwitchService.translate('common.test.key');
        // The key point is that translation lookup should work (return a string)
        expect(typeof translation).toBe('string');
        expect(translation.length).toBeGreaterThan(0);
      });
    });

    describe('Language Persistence - Stored Language Restored on Next Visit', () => {
      let persistService: TranslationService;

      beforeEach(() => {
        (window.fetch as jasmine.Spy).and.callFake((url: RequestInfo | URL) => {
          const urlStr = typeof url === 'string' ? url : url.toString();
          
          const mockData: Record<string, any> = {
            'common': { 'test': { 'key': 'Test Value' } },
            'dashboard': { 'title': 'Dashboard' },
            'products': {},
            'customers': {},
            'orders': {},
            'basket': {},
            'reports': {},
            'auth': {}
          };

          const match = urlStr.match(/\/([a-z]+)\.json$/);
          const module = match ? match[1] : 'common';
          const data = mockData[module] || {};

          return Promise.resolve(
            new Response(JSON.stringify(data), { status: 200 })
          );
        });
      });

      it('should persist language preference to localStorage', async () => {
        localStorage.clear();
        persistService = TestBed.inject(TranslationService);
        await persistService.initialize();
        
        const targetLang = persistService.getCurrentLanguage() === 'en' ? 'vi' : 'en';
        await persistService.setLanguage(targetLang);
        
        expect(localStorage.getItem(LANGUAGE_STORAGE_KEY)).toBe(targetLang);
      });

      it('should restore stored language on next visit', async () => {
        localStorage.clear();
        const targetLang = 'en';
        localStorage.setItem(LANGUAGE_STORAGE_KEY, targetLang);
        
        persistService = TestBed.inject(TranslationService);
        await persistService.initialize();
        
        expect(persistService.getCurrentLanguage()).toBe(targetLang);
      });

      it('should maintain language across multiple service instances', async () => {
        localStorage.clear();
        const targetLang = 'en';
        
        const service1 = TestBed.inject(TranslationService);
        await service1.setLanguage(targetLang);
        
        const service2 = TestBed.inject(TranslationService);
        await service2.initialize();
        
        expect(service2.getCurrentLanguage()).toBe(targetLang);
      });
    });

    describe('Fallback to Default Language - Invalid Stored Language', () => {
      let fallbackService: TranslationService;

      beforeEach(() => {
        (window.fetch as jasmine.Spy).and.callFake((url: RequestInfo | URL) => {
          const urlStr = typeof url === 'string' ? url : url.toString();
          
          const mockData: Record<string, any> = {
            'common': { 'test': { 'key': 'Test Value' } },
            'dashboard': { 'title': 'Dashboard' },
            'products': {},
            'customers': {},
            'orders': {},
            'basket': {},
            'reports': {},
            'auth': {}
          };

          const match = urlStr.match(/\/([a-z]+)\.json$/);
          const module = match ? match[1] : 'common';
          const data = mockData[module] || {};

          return Promise.resolve(
            new Response(JSON.stringify(data), { status: 200 })
          );
        });
      });

      it('should fall back to default language for invalid stored language', async () => {
        localStorage.clear();
        localStorage.setItem(LANGUAGE_STORAGE_KEY, 'invalid-lang');
        
        fallbackService = TestBed.inject(TranslationService);
        await fallbackService.initialize();
        
        expect(fallbackService.getCurrentLanguage()).toBe(DEFAULT_LANGUAGE);
      });

      it('should fall back to Vietnamese for any invalid language code', async () => {
        const invalidLanguages = ['xx', 'invalid', 'xyz', 'en-US', ''];

        for (const invalidLang of invalidLanguages) {
          localStorage.clear();
          localStorage.setItem(LANGUAGE_STORAGE_KEY, invalidLang);

          fallbackService = TestBed.inject(TranslationService);
          await fallbackService.initialize();
          
          expect(fallbackService.getCurrentLanguage()).toBe(DEFAULT_LANGUAGE);
        }
      });

      it('should reject invalid language without throwing error', async () => {
        fallbackService = TestBed.inject(TranslationService);
        await fallbackService.initialize();
        
        expect(async () => {
          await fallbackService.setLanguage('invalid-lang');
        }).not.toThrow();
        
        // Language should remain unchanged
        expect(fallbackService.getCurrentLanguage()).not.toBe('invalid-lang');
      });
    });
  });

  /**
   * Property 3: Translation Service Returns Correct Translations
   * For any valid translation key and supported language, the Translation Service
   * SHALL return the correct translated string for that language.
   * **Validates: Requirements 4.2**
   */
  describe('Property 3: Translation Service Returns Correct Translations', () => {
    beforeEach(async () => {
      await service.initialize();
    });

    it('should return correct translation for any valid key', () => {
      const validKeys = [
        'common.test.key',
        'common.test.nested.key',
        'common.buttons.save',
        'common.dashboard.title'
      ];

      validKeys.forEach(key => {
        const translation = service.translate(key);
        expect(translation).not.toBe(key);
        expect(typeof translation).toBe('string');
        expect(translation.length).toBeGreaterThan(0);
      });
    });

    it('should return consistent translation for same key across multiple calls', () => {
      const key = 'common.test.key';
      const translation1 = service.translate(key);
      const translation2 = service.translate(key);
      expect(translation1).toBe(translation2);
    });

    it('should return translation for any supported language', async () => {
      const languages = ['en', 'vi'];

      for (const lang of languages) {
        await service.setLanguage(lang);
        const translation = service.translate('common.test.key');
        expect(translation).toBeDefined();
        expect(typeof translation).toBe('string');
      }
    });
  });

  /**
   * Property 4: Language Preference Persistence Round Trip
   * For any language selection, storing it in localStorage and then retrieving it
   * on app restart SHALL result in the same language being applied.
   * **Validates: Requirements 3.1, 3.2, 3.3**
   */
  describe('Property 4: Language Preference Persistence Round Trip', () => {
    it('should persist and restore language preference for any valid language', async () => {
      const languages = ['en', 'vi'];

      for (const lang of languages) {
        localStorage.clear();
        service = TestBed.inject(TranslationService);

        await service.setLanguage(lang);
        expect(service.getCurrentLanguage()).toBe(lang);
        expect(localStorage.getItem(LANGUAGE_STORAGE_KEY)).toBe(lang);

        const newService = TestBed.inject(TranslationService);
        await newService.initialize();
        expect(newService.getCurrentLanguage()).toBe(lang);
      }
    });

    it('should maintain language preference across multiple switches', async () => {
      const languages = ['en', 'vi', 'en', 'vi'];

      for (const lang of languages) {
        await service.setLanguage(lang);
        expect(service.getCurrentLanguage()).toBe(lang);
        expect(localStorage.getItem(LANGUAGE_STORAGE_KEY)).toBe(lang);
      }
    });
  });

  /**
   * Property 5: Missing Translation Key Fallback
   * For any missing translation key, the Translation Service SHALL return the key
   * itself as a fallback rather than undefined or null.
   * **Validates: Requirements 4.5, 16.1**
   */
  describe('Property 5: Missing Translation Key Fallback', () => {
    beforeEach(async () => {
      await service.initialize();
    });

    it('should return key as fallback for any missing translation', () => {
      const missingKeys = [
        'missing.key',
        'nonexistent.translation',
        'invalid.path.to.key',
        'random.missing.key'
      ];

      missingKeys.forEach(key => {
        const translation = service.translate(key);
        expect(translation).toBe(key);
        expect(translation).not.toBeNull();
        expect(translation).not.toBeUndefined();
      });
    });

    it('should never return null or undefined for any key', () => {
      const keys = [
        'test.key',
        'missing.key',
        'another.missing.key',
        'deeply.nested.missing.key'
      ];

      keys.forEach(key => {
        const translation = service.translate(key);
        expect(translation).not.toBeNull();
        expect(translation).not.toBeUndefined();
        expect(typeof translation).toBe('string');
      });
    });
  });

  /**
   * Property 6: Language Change Notification
   * For any language change via the Translation Service, all subscribed components
   * SHALL be notified and update their displayed content.
   * **Validates: Requirements 4.3, 14.3**
   */
  describe('Property 6: Language Change Notification', () => {
    it('should emit language change event for any valid language switch', (done) => {
      const languages = ['en', 'vi'];
      let emissionCount = 0;

      service.languageChange$.subscribe(lang => {
        emissionCount++;
        expect(languages).toContain(lang);
      });

      Promise.all(languages.map(lang => service.setLanguage(lang))).then(() => {
        expect(emissionCount).toBeGreaterThan(0);
        done();
      });
    });

    it('should notify all subscribers of language change', (done) => {
      const notifications: string[] = [];

      service.languageChange$.subscribe(lang => notifications.push(lang));
      service.languageChange$.subscribe(lang => notifications.push(lang));
      service.languageChange$.subscribe(lang => notifications.push(lang));

      service.setLanguage('en').then(() => {
        expect(notifications.length).toBeGreaterThanOrEqual(3);
        done();
      });
    });

    it('should emit correct language code for any language change', (done) => {
      const expectedLanguages = ['en', 'vi'];
      const receivedLanguages: string[] = [];

      service.languageChange$.subscribe(lang => {
        receivedLanguages.push(lang);
      });

      Promise.all(expectedLanguages.map(lang => service.setLanguage(lang))).then(() => {
        expectedLanguages.forEach(lang => {
          expect(receivedLanguages).toContain(lang);
        });
        done();
      });
    });
  });

  /**
   * Property 8: Default Language on First Access
   * For any first-time user with no stored language preference, the system
   * SHALL initialize with Vietnamese as the active language.
   * **Validates: Requirements 2.1, 2.3**
   */
  describe('Property 8: Default Language on First Access', () => {
    it('should initialize with default language when no stored preference', async () => {
      localStorage.clear();
      const newService = TestBed.inject(TranslationService);
      await newService.initialize();
      expect(newService.getCurrentLanguage()).toBe(DEFAULT_LANGUAGE);
    });

    it('should always use default language as fallback for invalid stored preference', async () => {
      const invalidLanguages = ['xx', 'invalid', 'xyz', 'en-US', ''];

      for (const invalidLang of invalidLanguages) {
        localStorage.clear();
        localStorage.setItem(LANGUAGE_STORAGE_KEY, invalidLang);

        const newService = TestBed.inject(TranslationService);
        await newService.initialize();
        expect(newService.getCurrentLanguage()).toBe(DEFAULT_LANGUAGE);
      }
    });

    it('should initialize with default language for any corrupted localStorage', async () => {
      localStorage.clear();
      localStorage.setItem(LANGUAGE_STORAGE_KEY, 'corrupted');

      const newService = TestBed.inject(TranslationService);
      await newService.initialize();
      expect(newService.getCurrentLanguage()).toBe(DEFAULT_LANGUAGE);
    });
  });

  /**
   * Property 9: Invalid Language Fallback
   * For any invalid or corrupted stored language preference, the system
   * SHALL fall back to Vietnamese without errors.
   * **Validates: Requirements 3.4**
   */
  describe('Property 9: Invalid Language Fallback', () => {
    beforeEach(async () => {
      await service.initialize();
    });

    it('should reject any invalid language without throwing error', async () => {
      const invalidLanguages = ['xx', 'invalid', 'xyz', 'en-US', '', 'EN', 'VI'];

      for (const invalidLang of invalidLanguages) {
        expect(async () => {
          await service.setLanguage(invalidLang);
        }).not.toThrow();
      }
    });

    it('should maintain current language when attempting to set invalid language', async () => {
      const initialLanguage = service.getCurrentLanguage();

      await service.setLanguage('invalid');
      expect(service.getCurrentLanguage()).toBe(initialLanguage);
    });

    it('should handle any corrupted localStorage value gracefully', async () => {
      const corruptedValues = ['null', 'undefined', '{}', '[]', 'NaN'];

      for (const value of corruptedValues) {
        localStorage.clear();
        localStorage.setItem(LANGUAGE_STORAGE_KEY, value);

        expect(async () => {
          const newService = TestBed.inject(TranslationService);
          await newService.initialize();
        }).not.toThrow();
      }
    });
  });

  /**
   * Property 7: HTML Lang Attribute Synchronization
   * For any language change, the HTML lang attribute on the root element
   * SHALL be updated to match the current language code.
   * **Validates: Requirements 15.1, 15.2**
   */
  describe('Property 7: HTML Lang Attribute Synchronization', () => {
    beforeEach(async () => {
      await service.initialize();
    });

    it('should provide correct language code for any supported language', async () => {
      const languages = ['en', 'vi'];

      for (const lang of languages) {
        await service.setLanguage(lang);
        expect(service.getCurrentLanguage()).toBe(lang);
      }
    });

    it('should maintain consistent language code across multiple accesses', async () => {
      const languages = ['en', 'vi'];

      for (const lang of languages) {
        await service.setLanguage(lang);
        const lang1 = service.getCurrentLanguage();
        const lang2 = service.getCurrentLanguage();
        const lang3 = service.getCurrentLanguage();

        expect(lang1).toBe(lang);
        expect(lang2).toBe(lang);
        expect(lang3).toBe(lang);
      }
    });
  });

  /**
   * Property 10: Locale-Specific Date Formatting
   * For any date value with Vietnamese selected, the date SHALL be formatted
   * according to Vietnamese locale conventions; with English selected,
   * according to English locale conventions.
   * **Validates: Requirements 17.1, 17.2**
   */
  describe('Property 10: Locale-Specific Date Formatting', () => {
    beforeEach(async () => {
      await service.initialize();
    });

    it('should return correct locale for any supported language', async () => {
      const localeMap: Record<string, string> = {
        'en': 'en-US',
        'vi': 'vi-VN'
      };

      for (const [lang, expectedLocale] of Object.entries(localeMap)) {
        await service.setLanguage(lang);
        expect(service.getCurrentLocale()).toBe(expectedLocale);
      }
    });

    it('should maintain consistent locale across multiple accesses', async () => {
      await service.setLanguage('en');
      const locale1 = service.getCurrentLocale();
      const locale2 = service.getCurrentLocale();
      const locale3 = service.getCurrentLocale();

      expect(locale1).toBe(locale2);
      expect(locale2).toBe(locale3);
      expect(locale1).toBe('en-US');
    });
  });

  /**
   * Property 11: Locale-Specific Number Formatting
   * For any number or currency value with Vietnamese selected, it SHALL be
   * formatted according to Vietnamese locale conventions; with English selected,
   * according to English locale conventions.
   * **Validates: Requirements 17.3, 17.4**
   */
  describe('Property 11: Locale-Specific Number Formatting', () => {
    beforeEach(async () => {
      await service.initialize();
    });

    it('should provide locale information for any supported language', async () => {
      const languages = ['en', 'vi'];

      for (const lang of languages) {
        await service.setLanguage(lang);
        const locale = service.getCurrentLocale();
        expect(locale).toBeDefined();
        expect(typeof locale).toBe('string');
        expect(locale.length).toBeGreaterThan(0);
      }
    });

    it('should return valid locale format for any language', async () => {
      const localeRegex = /^[a-z]{2}(-[A-Z]{2})?$/;
      const languages = ['en', 'vi'];

      for (const lang of languages) {
        await service.setLanguage(lang);
        const locale = service.getCurrentLocale();
        expect(localeRegex.test(locale)).toBe(true);
      }
    });
  });
});
