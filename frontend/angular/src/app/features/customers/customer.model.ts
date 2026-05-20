export type CustomerType = 'PERSON' | 'COMPANY';

export interface Customer {
  id: string;
  name: string;
  mail: string;
  phone: string;
  address: string;
  type: CustomerType;
  currentPoint: number;
  lifetimePoint: number;
}

export interface PagedResponse<T> {
  data: T[];
  page: number;
  size: number;
  total: number;
}
