export type OrderStatus = 'CONFIRMED' | 'CANCELLED' | 'RETURNED' | 'DRAFT';
export type DisplayMode = 'CUSTOMERS' | 'ORDERS';

export interface IndividualOrderRow {
  orderId: string;
  customerName: string;
  status: OrderStatus;
  date: string;
  totalPrice: number;
}

export interface CustomerOrderSummary {
  customerId: number;
  customerName: string;
  orderCount: number;
  totalRevenue: number;
}

export interface OrderReportSummary {
  totalOrders: number;
  totalRevenue: number;
  byCustomer: CustomerOrderSummary[];
  orders: IndividualOrderRow[];
}

export interface InventoryReportItem {
  productId: number;
  name: string;
  code: string;
  price: number;
  stock: number;
}

export interface SalesReportItem {
  productId: number;
  name: string;
  code: string;
  totalSold: number;
}
