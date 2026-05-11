import { TestBed, ComponentFixture } from '@angular/core/testing';
import { Component, ChangeDetectionStrategy } from '@angular/core';
import { TranslatePipe } from './translate.pipe';
import { TranslationService } from '../../core/services/translation.service';
import { BehaviorSubject } from 'rxjs';

// Mock component to test pipe in template context
@Component({
  selector: 'app-test-translate',
  template: `
    <div>{{ key | translate }}</div>
    <div>{{ keyWithParams | translate: params }}</div>
    <div>{{ missingKey | translate }}</div>
  `,
  standalone: true,
  imports: [TranslatePipe]
})
class TestTranslateComponent {
  key = 'common.test.key';
  keyWithParams = 'common.test.param';
  missingKey = 'missing.key';
  params = { name: 'John' };
}

describe('TranslatePipe', () => {
  let pipe: TranslatePipe;
  let translationService: jasmine.SpyObj<TranslationService>;
  let languageChangeSubject: BehaviorSubject<string>;

  beforeEach(() => {
    languageChangeSubject = new BehaviorSubject<string>('vi');

    const translationServiceSpy = jasmine.createSpyObj('TranslationService', [
      'translate',
      'setLanguage',
      'getCurrentLanguage',
      'getCurrentLocale',
      'initialize'
    ]);

    translationServiceSpy.languageChange$ = languageChangeSubject.asObservable();
    translationServiceSpy.translate.and.callFake((key: string, params?: Record<string, any>) => {
      const translations: Record<string, string> = {
        'common.test.key': 'Test Value',
        'common.test.param': 'Hello {name}',
        'common.buttons.save': 'Save',
        'dashboard.title': 'Dashboard'
      };

      let value = translations[key] || key;

      // Interpolate parameters
      if (params) {
        for (const [paramKey, paramValue] of Object.entries(params)) {
          const placeholder = `{${paramKey}}`;
          value = value.replace(new RegExp(placeholder, 'g'), String(paramValue));
        }
      }

      return value;
    });

    TestBed.configureTestingModule({
      providers: [
        TranslatePipe,
        { provide: TranslationService, useValue: translationServiceSpy }
      ]
    });

    translationService = TestBed.inject(TranslationService) as jasmine.SpyObj<TranslationService>;
    pipe = TestBed.inject(TranslatePipe);
  });

  afterEach(() => {
    if (pipe) {
      pipe.ngOnDestroy();
    }
  });

  describe('translation lookup', () => {
    it('should return translated string for valid key', () => {
      const result = pipe.transform('common.test.key');
      expect(result).toBe('Test Value');
    });

    it('should return key as fallback for missing translation', () => {
      const result = pipe.transform('missing.key');
      expect(result).toBe('missing.key');
    });

    it('should call translation service with correct key', () => {
      pipe.transform('common.test.key');
      expect(translationService.translate).toHaveBeenCalledWith('common.test.key', undefined);
    });

    it('should handle empty key gracefully', () => {
      const result = pipe.transform('');
      expect(result).toBe('');
    });

    it('should handle null key gracefully', () => {
      const result = pipe.transform(null as any);
      expect(result).toBe('');
    });

    it('should handle undefined key gracefully', () => {
      const result = pipe.transform(undefined as any);
      expect(result).toBe('');
    });
  });

  describe('parameter interpolation', () => {
    it('should interpolate single parameter', () => {
      const result = pipe.transform('common.test.param', { name: 'John' });
      expect(result).toBe('Hello John');
    });

    it('should pass parameters to translation service', () => {
      const params = { name: 'Jane' };
      pipe.transform('common.test.param', params);
      expect(translationService.translate).toHaveBeenCalledWith('common.test.param', params);
    });

    it('should handle multiple parameters', () => {
      translationService.translate.and.callFake((key: string, params?: Record<string, any>) => {
        let value = 'Hello {firstName} {lastName}';
        if (params) {
          for (const [paramKey, paramValue] of Object.entries(params)) {
            const placeholder = `{${paramKey}}`;
            value = value.replace(new RegExp(placeholder, 'g'), String(paramValue));
          }
        }
        return value;
      });

      const result = pipe.transform('greeting', { firstName: 'John', lastName: 'Doe' });
      expect(result).toBe('Hello John Doe');
    });

    it('should handle undefined params', () => {
      const result = pipe.transform('common.test.key', undefined);
      expect(result).toBe('Test Value');
    });

    it('should handle empty params object', () => {
      const result = pipe.transform('common.test.key', {});
      expect(result).toBe('Test Value');
    });
  });

  describe('caching behavior', () => {
    it('should cache translation results', () => {
      pipe.transform('common.test.key');
      pipe.transform('common.test.key');
      pipe.transform('common.test.key');

      // Should only call service once due to caching
      expect(translationService.translate).toHaveBeenCalledTimes(1);
    });

    it('should cache results with different parameters separately', () => {
      pipe.transform('common.test.param', { name: 'John' });
      pipe.transform('common.test.param', { name: 'Jane' });

      // Should call service twice for different parameters
      expect(translationService.translate).toHaveBeenCalledTimes(2);
    });

    it('should use same cache for identical parameters', () => {
      const params = { name: 'John' };
      pipe.transform('common.test.param', params);
      pipe.transform('common.test.param', params);

      // Should only call service once
      expect(translationService.translate).toHaveBeenCalledTimes(1);
    });

    it('should invalidate cache on language change', (done) => {
      pipe.transform('common.test.key');
      expect(translationService.translate).toHaveBeenCalledTimes(1);

      // Emit language change
      languageChangeSubject.next('en');

      // After language change, cache should be cleared
      setTimeout(() => {
        pipe.transform('common.test.key');
        expect(translationService.translate).toHaveBeenCalledTimes(2);
        done();
      }, 0);
    });
  });

  describe('language change reactivity', () => {
    it('should clear cache on language change', (done) => {
      pipe.transform('common.test.key');
      expect(translationService.translate).toHaveBeenCalledTimes(1);

      // Emit language change
      languageChangeSubject.next('en');

      setTimeout(() => {
        // Cache should be cleared, so next call should invoke service again
        pipe.transform('common.test.key');
        expect(translationService.translate).toHaveBeenCalledTimes(2);
        done();
      }, 0);
    });

    it('should handle multiple language changes', (done) => {
      pipe.transform('common.test.key');
      expect(translationService.translate).toHaveBeenCalledTimes(1);

      languageChangeSubject.next('en');
      setTimeout(() => {
        pipe.transform('common.test.key');
        expect(translationService.translate).toHaveBeenCalledTimes(2);

        languageChangeSubject.next('vi');
        setTimeout(() => {
          pipe.transform('common.test.key');
          expect(translationService.translate).toHaveBeenCalledTimes(3);
          done();
        }, 0);
      }, 0);
    });
  });

  describe('pipe in template context', () => {
    let fixture: ComponentFixture<TestTranslateComponent>;
    let component: TestTranslateComponent;
    let templateTranslationService: jasmine.SpyObj<TranslationService>;
    let templateLanguageChangeSubject: BehaviorSubject<string>;

    beforeEach(() => {
      templateLanguageChangeSubject = new BehaviorSubject<string>('vi');

      const translationServiceSpy = jasmine.createSpyObj('TranslationService', [
        'translate',
        'setLanguage',
        'getCurrentLanguage',
        'getCurrentLocale',
        'initialize'
      ]);

      translationServiceSpy.languageChange$ = templateLanguageChangeSubject.asObservable();
      translationServiceSpy.translate.and.callFake((key: string, params?: Record<string, any>) => {
        const translations: Record<string, string> = {
          'common.test.key': 'Test Value',
          'common.test.param': 'Hello {name}',
          'common.buttons.save': 'Save',
          'dashboard.title': 'Dashboard'
        };

        let value = translations[key] || key;

        // Interpolate parameters
        if (params) {
          for (const [paramKey, paramValue] of Object.entries(params)) {
            const placeholder = `{${paramKey}}`;
            value = value.replace(new RegExp(placeholder, 'g'), String(paramValue));
          }
        }

        return value;
      });

      TestBed.resetTestingModule();
      TestBed.configureTestingModule({
        imports: [TestTranslateComponent, TranslatePipe],
        providers: [{ provide: TranslationService, useValue: translationServiceSpy }]
      });

      templateTranslationService = TestBed.inject(TranslationService) as jasmine.SpyObj<TranslationService>;
      fixture = TestBed.createComponent(TestTranslateComponent);
      component = fixture.componentInstance;
    });

    afterEach(() => {
      fixture.destroy();
    });

    it('should translate in template', () => {
      fixture.detectChanges();
      const compiled = fixture.nativeElement;
      const divs = compiled.querySelectorAll('div');

      expect(divs[0].textContent).toBe('Test Value');
    });

    it('should interpolate parameters in template', () => {
      fixture.detectChanges();
      const compiled = fixture.nativeElement;
      const divs = compiled.querySelectorAll('div');

      expect(divs[1].textContent).toBe('Hello John');
    });

    it('should show key as fallback for missing translation in template', () => {
      fixture.detectChanges();
      const compiled = fixture.nativeElement;
      const divs = compiled.querySelectorAll('div');

      expect(divs[2].textContent).toBe('missing.key');
    });

    it('should update template on language change', (done) => {
      fixture.detectChanges();
      const compiled = fixture.nativeElement;
      const divs = compiled.querySelectorAll('div');

      expect(divs[0].textContent).toBe('Test Value');

      // Change language
      templateLanguageChangeSubject.next('en');

      setTimeout(() => {
        fixture.detectChanges();
        expect(divs[0].textContent).toBe('Test Value');
        done();
      }, 0);
    });

    it('should update parameters in template', () => {
      fixture.detectChanges();
      const compiled = fixture.nativeElement;
      const divs = compiled.querySelectorAll('div');

      expect(divs[1].textContent).toBe('Hello John');

      // Change parameters - this should trigger a new pipe call with new cache key
      component.params = { name: 'Jane' };
      // Mark for check to ensure change detection runs
      fixture.componentInstance.params = { name: 'Jane' };
      fixture.detectChanges();

      // After change detection, the pipe should be called again with new params
      // and should generate a new cache key
      expect(divs[1].textContent).toBe('Hello Jane');
    });
  });

  describe('cleanup', () => {
    it('should unsubscribe from language changes on destroy', () => {
      const destroySpy = spyOn(pipe['destroy$'], 'next');
      const completeSpy = spyOn(pipe['destroy$'], 'complete');

      pipe.ngOnDestroy();

      expect(destroySpy).toHaveBeenCalled();
      expect(completeSpy).toHaveBeenCalled();
    });

    it('should not throw error when destroyed', () => {
      expect(() => {
        pipe.ngOnDestroy();
      }).not.toThrow();
    });

    it('should not throw error when destroyed multiple times', () => {
      expect(() => {
        pipe.ngOnDestroy();
        pipe.ngOnDestroy();
      }).not.toThrow();
    });
  });

  describe('edge cases', () => {
    it('should handle very long translation keys', () => {
      const longKey = 'a'.repeat(1000);
      const result = pipe.transform(longKey);
      expect(result).toBe(longKey);
    });

    it('should handle special characters in parameters', () => {
      translationService.translate.and.callFake((key: string, params?: Record<string, any>) => {
        let value = 'Value: {value}';
        if (params) {
          for (const [paramKey, paramValue] of Object.entries(params)) {
            const placeholder = `{${paramKey}}`;
            value = value.replace(new RegExp(placeholder, 'g'), String(paramValue));
          }
        }
        return value;
      });

      const result = pipe.transform('test', { value: '<script>alert("xss")</script>' });
      expect(result).toContain('<script>');
    });

    it('should handle numeric parameters', () => {
      translationService.translate.and.callFake((key: string, params?: Record<string, any>) => {
        let value = 'Count: {count}';
        if (params) {
          for (const [paramKey, paramValue] of Object.entries(params)) {
            const placeholder = `{${paramKey}}`;
            value = value.replace(new RegExp(placeholder, 'g'), String(paramValue));
          }
        }
        return value;
      });

      const result = pipe.transform('test', { count: 42 });
      expect(result).toBe('Count: 42');
    });

    it('should handle boolean parameters', () => {
      translationService.translate.and.callFake((key: string, params?: Record<string, any>) => {
        let value = 'Active: {active}';
        if (params) {
          for (const [paramKey, paramValue] of Object.entries(params)) {
            const placeholder = `{${paramKey}}`;
            value = value.replace(new RegExp(placeholder, 'g'), String(paramValue));
          }
        }
        return value;
      });

      const result = pipe.transform('test', { active: true });
      expect(result).toBe('Active: true');
    });
  });
});
