import { VoucherApplicationSummary } from '../vouchers/voucher.model';

export interface BasketItem {
  id: string;
  productId: string;
  productName: string;
  productCode: string;
  price: number;
  originalPrice: number | null;
  quantity: number;
  variantId: string | null;
  power: number | null;
  variantQuantity: number | null;
  voucherApplication: VoucherApplicationSummary | null;
}
