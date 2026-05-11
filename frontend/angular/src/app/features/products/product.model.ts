export type ProductType = 'CONTACT_LENS' | 'ACCESSORIES';

export type GDiaType = 'NON_ENLARGING' | 'SLIGHTLY_ENLARGING' | 'MEDIUM_ENLARGING' | 'LARGE_ENLARGING';

export interface ProductVariant {
  id: string;
  power: number;
  quantity: number;
}

export interface VariantListItem {
  variantId: string;
  productId: string;
  productName: string;
  productCode: string;
  productPrice: number;
  packagingColor: string | null;
  power: number;
  quantity: number;
}

export interface Product {
  id: string;
  name: string;
  code: string;
  price: number;
  type: ProductType;
  attributes: Record<string, string>;
  metadata: Record<string, string>;
  variants: ProductVariant[];
  totalQuantity: number;
  dia: number | null;
  gdia: number | null;
  gdiaType: GDiaType | null;
}

export interface PagedResponse<T> {
  data: T[];
  page: number;
  size: number;
  total: number;
}
