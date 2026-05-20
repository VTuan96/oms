export type PointTransactionType = 'EARN' | 'DEDUCT' | 'ADJUST' | 'REVERSE';

export type PointTransactionStatus = 'SUCCESS' | 'FAILED' | 'REVERSED';

export interface PointTransaction {
  id: string;
  customerId: string;
  orderId?: string;
  type: PointTransactionType;
  pointChange: number;
  balanceAfter: number;
  description?: string;
  status: PointTransactionStatus;
  createdAt: string;
  createdBy?: string;
}

export interface AdjustPointsRequest {
  amount: number;
  description: string;
}
