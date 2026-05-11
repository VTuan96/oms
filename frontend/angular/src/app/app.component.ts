import { Component, inject, OnInit, Renderer2 } from '@angular/core';
import { DOCUMENT } from '@angular/common';
import { RouterOutlet } from '@angular/router';
import { NavbarComponent } from './layout/navbar/navbar.component';
import { AuthService } from './core/services/auth.service';
import { TranslationService } from './core/services/translation.service';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [RouterOutlet, NavbarComponent],
  template: `
    @if (authService.isAuthenticated()) {
      <app-navbar />
    }
    <router-outlet />
  `,
  styles: []
})
export class AppComponent implements OnInit {
  authService = inject(AuthService);
  private translationService = inject(TranslationService);
  private renderer = inject(Renderer2);
  private document = inject(DOCUMENT);
  title = 'Order Management System';

  ngOnInit(): void {
    // Initialize translation service
    this.translationService.initialize().then(() => {
      this.updateHtmlLangAttribute();
    });

    // Subscribe to language changes
    this.translationService.languageChange$.subscribe(() => {
      this.updateHtmlLangAttribute();
    });
  }

  /**
   * Update HTML lang attribute to match current language
   */
  private updateHtmlLangAttribute(): void {
    const lang = this.translationService.getCurrentLanguage();
    this.renderer.setAttribute(
      this.document.documentElement,
      'lang',
      lang
    );
  }
}
