import { TestBed } from '@angular/core/testing';
import { TranslationService } from './translation.service';
import { DEFAULT_LANGUAGE, LANGUAGE_STORAGE_KEY } from '../models/translation.models';

describe('TranslationService', () => {
  let service: TranslationService;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [TranslationService]
    });
    service = TestBed.inject(TranslationService);

    // Clear localStorage before each test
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

  describe('initialization', () => {
    it('should initialize with default language when no stored preference', async () => {
      await service.initialize();
      expect(service.getCurrentLanguage()).toBe(DEFAULT_LANGUAGE);
    });

    it('should initialize with stored language preference', async () => {
      localStorage.setItem(LANGUAGE_STORAGE_KEY, 'en');
      await service.initialize();
      expect(service.getCurrentLanguage()).toBe('en');
    });

    it('should fallback to default language when stored language is invalid', async () => {
      localStorage.setItem(LANGUAGE_STORAGE_KEY, 'invalid');
      await service.initialize();
      expect(service.getCurrentLanguage()).toBe(DEFAULT_LANGUAGE);
    });

    it('should load translation resources on initialization', async () => {
      await service.initialize();
      const translation = service.translate('common.test.key');
      expect(translation).toBe('Test Value');
    });

    it('should handle localStorage unavailable gracefully', async () => {
      spyOn(localStorage, 'getItem').and.throwError('localStorage unavailable');
      await service.initialize();
      expect(service.getCurrentLanguage()).toBe(DEFAULT_LANGUAGE);
    });
  });

  describe('translation lookup', () => {
    beforeEach(async () => {
      await service.initialize();
    });

    it('should return translated string for valid key', () => {
      const translation = service.translate('common.test.key');
      expect(translation).toBe('Test Value');
    });

    it('should return key as fallback for missing translation', () => {
      const translation = service.translate('missing.key');
      expect(translation).toBe('missing.key');
    });

    it('should handle nested keys with dot notation', () => {
      const translation = service.translate('common.test.nested.key');
      expect(translation).toBe('Nested Value');
    });

    it('should log warning for missing translation key', () => {
      spyOn(console, 'warn');
      service.translate('missing.key');
      expect(console.warn).toHaveBeenCalledWith('Missing translation key: missing.key');
    });
  });

  describe('parameter interpolation', () => {
    beforeEach(async () => {
      await service.initialize();
    });

    it('should interpolate single parameter', () => {
      const translation = service.translate('common.test.param', { name: 'John' });
      expect(translation).toBe('Hello John');
    });

    it('should handle missing parameters gracefully', () => {
      const translation = service.translate('common.test.param', {});
      expect(translation).toBe('Hello {name}');
    });

    it('should handle undefined params', () => {
      const translation = service.translate('common.test.key', undefined);
      expect(translation).toBe('Test Value');
    });
  });

  describe('language switching', () => {
    beforeEach(async () => {
      await service.initialize();
    });

    it('should switch to valid language', async () => {
      await service.setLanguage('en');
      expect(service.getCurrentLanguage()).toBe('en');
    });

    it('should reject invalid language', async () => {
      const initialLanguage = service.getCurrentLanguage();
      await service.setLanguage('invalid');
      expect(service.getCurrentLanguage()).toBe(initialLanguage);
    });

    it('should log warning for invalid language', async () => {
      spyOn(console, 'warn');
      await service.setLanguage('invalid');
      expect(console.warn).toHaveBeenCalledWith('Invalid language: invalid');
    });

    it('should emit language change event', (done) => {
      service.languageChange$.subscribe(lang => {
        if (lang === 'en') {
          expect(lang).toBe('en');
          done();
        }
      });
      service.setLanguage('en');
    });

    it('should persist language preference to localStorage', async () => {
      await service.setLanguage('en');
      expect(localStorage.getItem(LANGUAGE_STORAGE_KEY)).toBe('en');
    });

    it('should handle localStorage error during persistence', async () => {
      spyOn(localStorage, 'setItem').and.throwError('localStorage unavailable');
      spyOn(console, 'warn');
      await service.setLanguage('en');
      expect(console.warn).toHaveBeenCalledWith(
        'Unable to store language preference',
        jasmine.any(Error)
      );
    });
  });

  describe('locale management', () => {
    beforeEach(async () => {
      await service.initialize();
    });

    it('should return correct locale for Vietnamese', () => {
      service.setLanguage('vi');
      expect(service.getCurrentLocale()).toBe('vi-VN');
    });

    it('should return correct locale for English', async () => {
      await service.setLanguage('en');
      expect(service.getCurrentLocale()).toBe('en-US');
    });
  });

  describe('resource caching', () => {
    it('should cache loaded resources', async () => {
      await service.initialize();
      const fetchCallCount = (window.fetch as jasmine.Spy).calls.count();

      // Switch to another language
      await service.setLanguage('en');
      const fetchCallCountAfterSwitch = (window.fetch as jasmine.Spy).calls.count();

      // Switch back to original language (should use cache)
      await service.setLanguage(DEFAULT_LANGUAGE);
      const fetchCallCountAfterReturn = (window.fetch as jasmine.Spy).calls.count();

      // Should not have additional fetch calls for cached language
      expect(fetchCallCountAfterReturn).toBe(fetchCallCountAfterSwitch);
    });
  });

  describe('error handling', () => {
    it('should handle failed resource loading gracefully', async () => {
      (window.fetch as jasmine.Spy).and.returnValue(
        Promise.resolve(new Response('Not Found', { status: 404 }))
      );

      spyOn(console, 'warn');
      await service.initialize();

      // Should still work with empty translations
      const translation = service.translate('any.key');
      expect(translation).toBe('any.key');
    });

    it('should handle network errors during resource loading', async () => {
      (window.fetch as jasmine.Spy).and.returnValue(
        Promise.reject(new Error('Network error'))
      );

      spyOn(console, 'warn');
      await service.initialize();

      // Should still work with empty translations
      const translation = service.translate('any.key');
      expect(translation).toBe('any.key');
    });
  });
});
