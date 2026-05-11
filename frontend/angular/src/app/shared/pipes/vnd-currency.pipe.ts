import { Pipe, PipeTransform } from '@angular/core';

/**
 * VND Currency Pipe
 *
 * Formats prices with Vietnamese locale and the đ symbol.
 * Prices are displayed as-is without multiplication.
 *
 * Usage:
 *   {{ product.price | vndCurrency }}   →  "50,000đ"
 *   {{ 0 | vndCurrency }}               →  "0đ"
 *   {{ 50000 | vndCurrency }}           →  "50,000đ"
 *
 * @param value - The price value to format (number, null, or undefined)
 * @returns Formatted price string with Vietnamese locale and đ symbol, or empty string if value is null/undefined
 *
 * @example
 * // Display product price
 * {{ product.price | vndCurrency }}
 *
 * @example
 * // Display order total
 * {{ order.totalPrice | vndCurrency }}
 */
@Pipe({
  name: 'vndCurrency',
  standalone: true,
  pure: true,
})
export class VndCurrencyPipe implements PipeTransform {
  /**
   * Transforms a numeric price value into a formatted Vietnamese currency string.
   *
   * @param value - The price value to format
   * @returns Formatted price string (e.g., "50,000đ") or empty string if value is null/undefined
   */
  transform(value: number | null | undefined): string {
    if (value === null || value === undefined) return '';
    return value.toLocaleString('vi-VN') + 'đ';
  }
}
