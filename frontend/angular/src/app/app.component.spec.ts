import { TestBed } from '@angular/core/testing';
import { RouterModule } from '@angular/router';
import { DOCUMENT } from '@angular/common';
import { AppComponent } from './app.component';
import { TranslationService } from './core/services/translation.service';
import { of } from 'rxjs';

describe('AppComponent', () => {
  let mockTranslationService: jasmine.SpyObj<TranslationService>;
  let mockDocument: Document;

  beforeEach(async () => {
    mockTranslationService = jasmine.createSpyObj('TranslationService', [
      'initialize',
      'getCurrentLanguage'
    ], {
      languageChange$: of('vi')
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

  it('should create the app', () => {
    const fixture = TestBed.createComponent(AppComponent);
    const app = fixture.componentInstance;
    expect(app).toBeTruthy();
  });

  it('should have the correct title', () => {
    const fixture = TestBed.createComponent(AppComponent);
    const app = fixture.componentInstance;
    expect(app.title).toEqual('Order Management System');
  });

  it('should initialize translation service on init', () => {
    const fixture = TestBed.createComponent(AppComponent);
    fixture.detectChanges();
    expect(mockTranslationService.initialize).toHaveBeenCalled();
  });

  it('should update HTML lang attribute on initialization', (done) => {
    const fixture = TestBed.createComponent(AppComponent);
    fixture.detectChanges();

    // Wait for async initialization
    setTimeout(() => {
      const htmlElement = mockDocument.documentElement;
      expect(htmlElement.getAttribute('lang')).toBe('vi');
      done();
    }, 100);
  });

  it('should update HTML lang attribute when language changes', (done) => {
    mockTranslationService.getCurrentLanguage.and.returnValue('en');
    const fixture = TestBed.createComponent(AppComponent);
    fixture.detectChanges();

    // Wait for async initialization and language change
    setTimeout(() => {
      const htmlElement = mockDocument.documentElement;
      expect(htmlElement.getAttribute('lang')).toBe('en');
      done();
    }, 100);
  });
});
