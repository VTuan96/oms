import { Component, inject, OnInit, OnDestroy } from '@angular/core';
import { CommonModule } from '@angular/common';
import { TranslationService } from '../../core/services/translation.service';
import { SUPPORTED_LANGUAGES, LanguageConfig } from '../../core/models/translation.models';
import { TranslatePipe } from '../../shared/pipes/translate.pipe';
import { Subject } from 'rxjs';
import { takeUntil } from 'rxjs/operators';

/**
 * Language Switcher Component
 * Provides a dropdown UI for users to select between available languages
 * 
 * Validates: Requirements 1.1, 1.2, 1.3, 1.4, 1.5, 15.4
 */
@Component({
  selector: 'app-language-switcher',
  standalone: true,
  imports: [CommonModule, TranslatePipe],
  templateUrl: './language-switcher.component.html',
  styleUrl: './language-switcher.component.scss'
})
export class LanguageSwitcherComponent implements OnInit, OnDestroy {
  private translationService = inject(TranslationService);
  private destroy$ = new Subject<void>();

  availableLanguages: LanguageConfig[] = SUPPORTED_LANGUAGES;
  currentLanguage: string = '';
  currentLanguageLabel: string = '';
  isDropdownOpen: boolean = false;

  ngOnInit(): void {
    // Initialize current language
    this.currentLanguage = this.translationService.getCurrentLanguage();
    this.updateCurrentLanguageLabel();

    // Subscribe to language changes
    this.translationService.languageChange$
      .pipe(takeUntil(this.destroy$))
      .subscribe((language: string) => {
        this.currentLanguage = language;
        this.updateCurrentLanguageLabel();
      });
  }

  ngOnDestroy(): void {
    this.destroy$.next();
    this.destroy$.complete();
  }

  /**
   * Toggle dropdown visibility
   */
  toggleDropdown(): void {
    this.isDropdownOpen = !this.isDropdownOpen;
  }

  /**
   * Handle language selection
   * @param languageCode Language code to switch to
   */
  selectLanguage(languageCode: string): void {
    if (languageCode !== this.currentLanguage) {
      this.translationService.setLanguage(languageCode);
    }
    // Close dropdown after selection
    this.isDropdownOpen = false;
  }

  /**
   * Update current language label
   */
  private updateCurrentLanguageLabel(): void {
    const config = SUPPORTED_LANGUAGES.find(lang => lang.code === this.currentLanguage);
    this.currentLanguageLabel = config?.label || this.currentLanguage;
  }

  /**
   * Close dropdown when clicking outside
   */
  closeDropdown(): void {
    this.isDropdownOpen = false;
  }
}
