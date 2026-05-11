export type OrderStatus = 'DRAFT' | 'CONFIRMED' | 'CANCELLED' | 'RETURNED';

export interface Order {
  id: string;
  customerId: string;
  customerName?: string;
  totalPrice: number;
  totalQuantity: number;
  date: string;
  note: string;
  cancelReason: string | null;
  status: OrderStatus;
}

export interface CartItem {
  id: string;
  productId: string;
  productName: string;
  productCode: string;
  price: number;
  originalPrice: number | null;
  quantity: number;
  variantId: string | null;
  power: number | null;
  voucherApplication: {
    voucherCode: string;
    voucherType: 'DISCOUNT' | 'FREE_PRODUCT';
    discountAmount: number | null;
    freeProductId: string | null;
  } | null;
}

export interface OrderDetail extends Order {
  items: CartItem[];
}

export interface PagedResponse<T> {
  data: T[];
  page: number;
  size: number;
  total: number;
}
