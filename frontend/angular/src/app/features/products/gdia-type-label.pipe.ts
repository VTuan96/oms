import { Pipe, PipeTransform } from '@angular/core';
import { GDiaType } from './product.model';

@Pipe({ name: 'gdiaTypeLabel', standalone: true })
export class GDiaTypeLabelPipe implements PipeTransform {
  private static readonly LABELS: Record<GDiaType, string> = {
    NON_ENLARGING: 'Không giãn',
    SLIGHTLY_ENLARGING: 'Giãn nhẹ',
    MEDIUM_ENLARGING: 'Giãn vừa',
    LARGE_ENLARGING: 'Giãn to',
  };

  transform(value: GDiaType | string | null | undefined): string {
    if (!value) return '';
    return GDiaTypeLabelPipe.LABELS[value as GDiaType] ?? value;
  }
}
