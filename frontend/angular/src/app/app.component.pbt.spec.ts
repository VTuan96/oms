import { TestBed } from '@angular/core/testing';
import { DOCUMENT } from '@angular/common';
import { RouterModule } from '@angular/router';
import { AppComponent } from './app.component';
import { TranslationService } from './core/services/translation.service';
import { BehaviorSubject } from 'rxjs';

/**
 * Property-Based Tests for App Component
 * These tests verify universal properties that should hold across all valid inputs
 */
describe('AppComponent - Property-Based Tests', () => {
  let mockTranslationService: jasmine.SpyObj<TranslationService>;
  let mockDocument: Document;
  let languageChangeSubject: BehaviorSubject<string>;

  beforeEach(async () => {
    languageChangeSubject = new BehaviorSubject<string>('vi');

    mockTranslationService = jasmine.createSpyObj('TranslationService', [
      'initialize',
      'getCurrentLanguage'
    ], {
      languageChange$: languageChangeSubject.asObservable()
    });
    mockTranslationService.initialize.and.returnValue(Promise.resolve());
    mockTranslationService.getCurrentLanguage.and.returnValue('vi');

    await TestBed.configureTestingModule({
      imports: [AppComponent, RouterModule.forRoot([])],
      providers: [
        { provide: TranslationService, useValue: mockTranslationService }
      ]
    }).compileComponents();

    mockDocument = TestBed.inject(DOCUMENT);
  });

  /**
   * Property 6: HTML Lang Attribute Synchronization
   * For any language change, the HTML lang attribute on the root element
   * SHALL be updated to match the current language code.
   * **Validates: Requirements 15.1, 15.2**
   */
  describe('Property 6: HTML Lang Attribute Synchronization', () => {
    it('should update HTML lang attribute to match current language on initialization', (done) => {
      mockTranslationService.getCurrentLanguage.and.returnValue('vi');
      const fixture = TestBed.createComponent(AppComponent);
      fixture.detectChanges();

      setTimeout(() => {
        const htmlElement = mockDocument.documentElement;
        expect(htmlElement.getAttribute('lang')).toBe('vi');
        done();
      }, 100);
    });

    it('should update HTML lang attribute for any supported language', (done) => {
      const languages = ['en', 'vi'];
      let languageIndex = 0;

      const fixture = TestBed.createComponent(AppComponent);
      fixture.detectChanges();

      const testNextLanguage = () => {
        if (languageIndex < languages.length) {
          const lang = languages[languageIndex];
          mockTranslationService.getCurrentLanguage.and.returnValue(lang);
          languageChangeSubject.next(lang);

          setTimeout(() => {
            const htmlElement = mockDocument.documentElement;
            expect(htmlElement.getAttribute('lang')).toBe(lang);
            languageIndex++;
            testNextLanguage();
          }, 50);
        } else {
          done();
        }
      };

      testNextLanguage();
    });

    it('should maintain HTML lang attribute consistency across multiple language changes', (done) => {
      const languages = ['en', 'vi', 'en', 'vi'];
      let languageIndex = 0;

      const fixture = TestBed.createComponent(AppComponent);
      fixture.detectChanges();

      const testNextLanguage = () => {
        if (languageIndex < languages.length) {
          const lang = languages[languageIndex];
          mockTranslationService.getCurrentLanguage.and.returnValue(lang);
          languageChangeSubject.next(lang);

          setTimeout(() => {
            const htmlElement = mockDocument.documentElement;
            const currentLang = htmlElement.getAttribute('lang');
            expect(currentLang).toBe(lang);
            languageIndex++;
            testNextLanguage();
          }, 50);
        } else {
          done();
        }
      };

      testNextLanguage();
    });

    it('should set lang attribute to correct language code format', (done) => {
      const languages = ['en', 'vi'];
      let languageIndex = 0;

      const fixture = TestBed.createComponent(AppComponent);
      fixture.detectChanges();

      const testNextLanguage = () => {
        if (languageIndex < languages.length) {
          const lang = languages[languageIndex];
          mockTranslationService.getCurrentLanguage.and.returnValue(lang);
          languageChangeSubject.next(lang);

          setTimeout(() => {
            const htmlElement = mockDocument.documentElement;
            const langAttr = htmlElement.getAttribute('lang');
            expect(langAttr).toBe(lang);
            expect(langAttr).toMatch(/^[a-z]{2}$/);
            languageIndex++;
            testNextLanguage();
          }, 50);
        } else {
          done();
        }
      };

      testNextLanguage();
    });

    it('should update lang attribute immediately on language change event', (done) => {
      const fixture = TestBed.createComponent(AppComponent);
      fixture.detectChanges();

      setTimeout(() => {
        mockTranslationService.getCurrentLanguage.and.returnValue('en');
        languageChangeSubject.next('en');

        setTimeout(() => {
          const htmlElement = mockDocument.documentElement;
          expect(htmlElement.getAttribute('lang')).toBe('en');
          done();
        }, 50);
      }, 100);
    });

    it('should handle rapid language changes correctly', (done) => {
      const languages = ['en', 'vi', 'en', 'vi', 'en'];
      let languageIndex = 0;

      const fixture = TestBed.createComponent(AppComponent);
      fixture.detectChanges();

      const testNextLanguage = () => {
        if (languageIndex < languages.length) {
          const lang = languages[languageIndex];
          mockTranslationService.getCurrentLanguage.and.returnValue(lang);
          languageChangeSubject.next(lang);

          setTimeout(() => {
            const htmlElement = mockDocument.documentElement;
            expect(htmlElement.getAttribute('lang')).toBe(lang);
            languageIndex++;
            testNextLanguage();
          }, 10);
        } else {
          done();
        }
      };

      testNextLanguage();
    });

    it('should always have lang attribute set after initialization', (done) => {
      const fixture = TestBed.createComponent(AppComponent);
      fixture.detectChanges();

      setTimeout(() => {
        const htmlElement = mockDocument.documentElement;
        const langAttr = htmlElement.getAttribute('lang');
        expect(langAttr).not.toBeNull();
        expect(langAttr).toBeDefined();
        expect(typeof langAttr).toBe('string');
        expect(langAttr!.length).toBeGreaterThan(0);
        done();
      }, 100);
    });
  });
});
