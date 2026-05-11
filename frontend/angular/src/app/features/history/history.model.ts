export interface OrderSummary {
  id: string;
  status: string;
  totalPrice: number;
  totalQuantity: number;
  date: string;
  note: string | null;
  cancelReason: string | null;
}

export interface OrderStatusEvent {
  id: string;
  orderId: string;
  fromStatus: string | null;
  toStatus: string;
  reason: string | null;
  occurredAt: string;
}

export interface ProductStockEvent {
  id: string;
  productId: string;
  variantId: string | null;
  delta: number;
  quantityBefore: number;
  quantityAfter: number;
  source: string;
  sourceReferenceId: string | null;
  createdAt: string;
}
