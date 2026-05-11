export type InventoryType = 'IMPORT' | 'EXPORT';
export type RowStatus = 'SUCCEEDED' | 'FAILED';

export interface ColumnMapping {
  productCodeColumn: number;
  productNameColumn?: number;
  powerColumn: number;
  quantityColumn: number;
  priceColumn?: number;
  typeColumn?: number;
  costPriceColumn?: number;
  diaColumn?: number;
  gdiaColumn?: number;
  gdiaTypeColumn?: number;
}

export interface InventoryRequest {
  name: string;
  note?: string;
  date?: string; // ISO date string yyyy-MM-dd, optional — backend defaults to today
  type?: InventoryType; // optional — backend defaults to IMPORT
  columnMapping?: ColumnMapping;
}

export interface FailedRowResult {
  rowNumber: number;
  errorDetail: string;
}

export interface InventoryOperationResponse {
  recordId: string;
  totalRows: number;
  succeededCount: number;
  failedCount: number;
  totalValue: number;
  failedRows: FailedRowResult[];
}

export interface InventoryRecordSummary {
  id: string;
  name: string;
  note?: string;
  date: string;
  type: InventoryType;
  totalRows: number;
  succeededCount: number;
  failedCount: number;
  totalValue: number;
}

export interface InventoryRowDetail {
  rowNumber: number;
  productCode: string;
  power: number;
  quantityInFile: number;
  deltaApplied: number;
  status: RowStatus;
  errorDetail?: string;
  isNew: boolean;
  isDeleted: boolean;
  price?: number;
  costPrice?: number;
  type?: string;
}

export interface InventoryRecordDetail {
  id: string;
  name: string;
  note?: string;
  date: string;
  type: InventoryType;
  totalRows: number;
  succeededCount: number;
  failedCount: number;
  totalValue: number;
  rows: InventoryRowDetail[];
}

export interface PagedResponse<T> {
  data: T[];
  page: number;
  size: number;
  total: number;
}
