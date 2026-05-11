import { ComponentFixture, TestBed } from '@angular/core/testing';
import { LanguageSwitcherComponent } from './language-switcher.component';
import { TranslationService } from '../../core/services/translation.service';
import { BehaviorSubject } from 'rxjs';
import { SUPPORTED_LANGUAGES } from '../../core/models/translation.models';

/**
 * Language Switcher Component Tests
 * Validates: Requirements 1.1, 1.2, 1.3, 1.4, 1.5, 15.4, 20.2
 */
describe('LanguageSwitcherComponent', () => {
  let component: LanguageSwitcherComponent;
  let fixture: ComponentFixture<LanguageSwitcherComponent>;
  let mockTranslationService: jasmine.SpyObj<TranslationService>;
  let languageChangeSubject: BehaviorSubject<string>;

  beforeEach(async () => {
    languageChangeSubject = new BehaviorSubject<string>('vi');

    mockTranslationService = jasmine.createSpyObj('TranslationService', [
      'getCurrentLanguage',
      'setLanguage',
      'translate'
    ], {
      languageChange$: languageChangeSubject.asObservable()
    });

    mockTranslationService.getCurrentLanguage.and.returnValue('vi');

    await TestBed.configureTestingModule({
      imports: [LanguageSwitcherComponent],
      providers: [
        { provide: TranslationService, useValue: mockTranslationService }
      ]
    }).compileComponents();

    fixture = TestBed.createComponent(LanguageSwitcherComponent);
    component = fixture.componentInstance;
  });

  describe('Component Initialization', () => {
    it('should create the component', () => {
      expect(component).toBeTruthy();
    });

    it('should initialize with current language from Translation Service', () => {
      fixture.detectChanges();
      expect(component.currentLanguage).toBe('vi');
    });

    it('should display current language label', () => {
      fixture.detectChanges();
      expect(component.currentLanguageLabel).toBe('Tiếng Việt');
    });

    it('should have dropdown closed on initialization', () => {
      fixture.detectChanges();
      expect(component.isDropdownOpen).toBe(false);
    });

    it('should have available languages list', () => {
      fixture.detectChanges();
      expect(component.availableLanguages).toEqual(SUPPORTED_LANGUAGES);
    });
  });

  describe('Dropdown Toggle Functionality', () => {
    it('should toggle dropdown open when button is clicked', () => {
      fixture.detectChanges();
      expect(component.isDropdownOpen).toBe(false);

      component.toggleDropdown();
      expect(component.isDropdownOpen).toBe(true);

      component.toggleDropdown();
      expect(component.isDropdownOpen).toBe(false);
    });

    it('should close dropdown when closeDropdown is called', () => {
      fixture.detectChanges();
      component.isDropdownOpen = true;

      component.closeDropdown();
      expect(component.isDropdownOpen).toBe(false);
    });

    it('should close dropdown when language is selected', () => {
      fixture.detectChanges();
      component.isDropdownOpen = true;

      component.selectLanguage('en');
      expect(component.isDropdownOpen).toBe(false);
    });
  });

  describe('Language Selection', () => {
    it('should call setLanguage when a different language is selected', () => {
      fixture.detectChanges();
      component.currentLanguage = 'vi';

      component.selectLanguage('en');
      expect(mockTranslationService.setLanguage).toHaveBeenCalledWith('en');
    });

    it('should not call setLanguage when current language is selected', () => {
      fixture.detectChanges();
      component.currentLanguage = 'vi';

      component.selectLanguage('vi');
      expect(mockTranslationService.setLanguage).not.toHaveBeenCalled();
    });

    it('should update current language when language change is emitted', () => {
      fixture.detectChanges();
      expect(component.currentLanguage).toBe('vi');

      languageChangeSubject.next('en');
      fixture.detectChanges();

      expect(component.currentLanguage).toBe('en');
    });

    it('should update language label when language changes', () => {
      fixture.detectChanges();
      expect(component.currentLanguageLabel).toBe('Tiếng Việt');

      mockTranslationService.getCurrentLanguage.and.returnValue('en');
      languageChangeSubject.next('en');
      fixture.detectChanges();

      expect(component.currentLanguageLabel).toBe('English');
    });
  });

  describe('Current Language Display', () => {
    it('should display English label when English is selected', () => {
      fixture.detectChanges();
      mockTranslationService.getCurrentLanguage.and.returnValue('en');
      languageChangeSubject.next('en');
      fixture.detectChanges();

      expect(component.currentLanguageLabel).toBe('English');
    });

    it('should display Vietnamese label when Vietnamese is selected', () => {
      fixture.detectChanges();
      expect(component.currentLanguageLabel).toBe('Tiếng Việt');
    });

    it('should display language code as fallback if config not found', () => {
      fixture.detectChanges();
      component.currentLanguage = 'unknown';
      component['updateCurrentLanguageLabel']();

      expect(component.currentLanguageLabel).toBe('unknown');
    });
  });

  describe('Accessibility Attributes', () => {
    it('should have aria-label on switcher button', () => {
      fixture.detectChanges();
      const button = fixture.nativeElement.querySelector('.switcher-button');

      expect(button.getAttribute('aria-label')).toBe('Language');
    });

    it('should have aria-expanded attribute on button', () => {
      fixture.detectChanges();
      const button = fixture.nativeElement.querySelector('.switcher-button');

      expect(button.hasAttribute('aria-expanded')).toBe(true);
    });

    it('should update aria-expanded when dropdown opens', () => {
      fixture.detectChanges();
      const button = fixture.nativeElement.querySelector('.switcher-button');

      expect(button.getAttribute('aria-expanded')).toBe('false');

      component.toggleDropdown();
      fixture.detectChanges();

      expect(button.getAttribute('aria-expanded')).toBe('true');
    });

    it('should have aria-haspopup attribute on button', () => {
      fixture.detectChanges();
      const button = fixture.nativeElement.querySelector('.switcher-button');

      expect(button.getAttribute('aria-haspopup')).toBe('listbox');
    });

    it('should have role="listbox" on language options container', () => {
      fixture.detectChanges();
      component.isDropdownOpen = true;
      fixture.detectChanges();

      const options = fixture.nativeElement.querySelector('.language-options');
      expect(options.getAttribute('role')).toBe('listbox');
    });

    it('should have role="option" on language option buttons', () => {
      fixture.detectChanges();
      component.isDropdownOpen = true;
      fixture.detectChanges();

      const options = fixture.nativeElement.querySelectorAll('.language-option');
      options.forEach((option: HTMLElement) => {
        expect(option.getAttribute('role')).toBe('option');
      });
    });

    it('should have aria-selected on language options', () => {
      fixture.detectChanges();
      component.isDropdownOpen = true;
      fixture.detectChanges();

      const options = fixture.nativeElement.querySelectorAll('.language-option');
      options.forEach((option: HTMLElement, index: number) => {
        const isSelected = SUPPORTED_LANGUAGES[index].code === component.currentLanguage;
        expect(option.getAttribute('aria-selected')).toBe(String(isSelected));
      });
    });

    it('should have type="button" on all buttons', () => {
      fixture.detectChanges();
      component.isDropdownOpen = true;
      fixture.detectChanges();

      const buttons = fixture.nativeElement.querySelectorAll('button');
      buttons.forEach((button: HTMLElement) => {
        expect(button.getAttribute('type')).toBe('button');
      });
    });
  });

  describe('Component Cleanup', () => {
    it('should unsubscribe from language changes on destroy', () => {
      fixture.detectChanges();
      spyOn(component['destroy$'], 'next');
      spyOn(component['destroy$'], 'complete');

      component.ngOnDestroy();

      expect(component['destroy$'].next).toHaveBeenCalled();
      expect(component['destroy$'].complete).toHaveBeenCalled();
    });
  });

  describe('Edge Cases', () => {
    it('should handle rapid language changes', () => {
      fixture.detectChanges();

      languageChangeSubject.next('en');
      fixture.detectChanges();
      expect(component.currentLanguage).toBe('en');

      languageChangeSubject.next('vi');
      fixture.detectChanges();
      expect(component.currentLanguage).toBe('vi');

      languageChangeSubject.next('en');
      fixture.detectChanges();
      expect(component.currentLanguage).toBe('en');
    });

    it('should handle multiple dropdown toggles', () => {
      fixture.detectChanges();

      component.toggleDropdown();
      expect(component.isDropdownOpen).toBe(true);

      component.toggleDropdown();
      expect(component.isDropdownOpen).toBe(false);

      component.toggleDropdown();
      expect(component.isDropdownOpen).toBe(true);
    });
  });
});
