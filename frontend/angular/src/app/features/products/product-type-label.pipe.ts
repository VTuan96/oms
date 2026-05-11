import { Pipe, PipeTransform } from '@angular/core';
import { ProductType } from './product.model';

@Pipe({ name: 'productTypeLabel', standalone: true })
export class ProductTypeLabelPipe implements PipeTransform {
  transform(value: ProductType | string | null | undefined): string {
    if (value === 'CONTACT_LENS') return 'Contact Lens';
    if (value === 'ACCESSORIES') return 'Accessories';
    return value ?? '';
  }
}
