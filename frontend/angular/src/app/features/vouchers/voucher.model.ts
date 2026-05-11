export type VoucherType = 'DISCOUNT' | 'FREE_PRODUCT';
export type VoucherStatus = 'ACTIVE' | 'USED' | 'EXPIRED';
export type DiscountType = 'FIXED' | 'PERCENTAGE';
export type GiftCategory = 'CONTACT_LENS' | 'ACCESSORIES';
export type GiftMode = 'pre-selected' | 'deferred';

export interface Voucher {
  id: string;
  code: string;
  type: VoucherType;
  status: VoucherStatus;
  validFrom: string | null;
  validUntil: string | null;
  discountType: DiscountType | null;
  discountValue: number | null;
  freeProductId: string | null;
  freeVariantId: string | null;
  freeProductQuantity: number | null;
  /** Set for deferred gift vouchers */
  giftCategory: GiftCategory | null;
  /** "Pre-Selected Gift" | "Deferred Gift" | "Discount" */
  voucherTypeLabel: string | null;
  /** "Contact Lens" | "Accessories" | null */
  giftCategoryLabel: string | null;
}

export interface VoucherApplication {
  id: string;
  voucherCode: string;
  voucherType: VoucherType;
  discountType: DiscountType | null;
  discountValue: number | null;
  discountAmount: number | null;
  freeProductId: string | null;
  freeVariantId: string | null;
  freeProductQuantity: number | null;
  appliedAt: string;
  reversedAt: string | null;
}

export interface VoucherApplicationSummary {
  voucherCode: string;
  voucherType: VoucherType;
  discountAmount: number | null;
  freeProductId: string | null;
  freeItemId: string | null;
}

export interface VoucherRequest {
  code: string;
  type: VoucherType;
  validFrom?: string;
  validUntil?: string;
  discountType?: DiscountType;
  discountValue?: number;
  // Pre-selected gift
  freeProductId?: string;
  freeVariantId?: string;
  freeProductQuantity?: number;
  // Deferred gift
  giftCategory?: GiftCategory;
}

export interface ApplyVoucherRequest {
  code: string;
  /** Required for deferred gift vouchers */
  selectedProductId?: string;
  /** Required for deferred CONTACT_LENS gift vouchers */
  selectedVariantId?: string;
}
