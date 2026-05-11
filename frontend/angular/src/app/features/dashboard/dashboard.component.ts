import { Component, ChangeDetectionStrategy, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { TranslatePipe } from '../../shared/pipes/translate.pipe';
import { TranslationService } from '../../core/services/translation.service';

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [CommonModule, TranslatePipe],
  template: `<h1>{{ 'dashboard.title' | translate }}</h1>`,
  changeDetection: ChangeDetectionStrategy.OnPush
})
export class DashboardComponent {
  private translationService = inject(TranslationService);
}
