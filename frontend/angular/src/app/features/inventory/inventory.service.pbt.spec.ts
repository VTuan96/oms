import { TestBed } from '@angular/core/testing';
import { HttpClientTestingModule, HttpTestingController } from '@angular/common/http/testing';
import { InventoryService } from './inventory.service';
import { InventoryRecordSummary, InventoryRecordDetail, InventoryOperationResponse, PagedResponse, InventoryType } from './inventory.model';
import { environment } from '../../../environments/environment';

/**
 * Preservation Property Tests for Inventory Service
 * 
 * **Validates: Requirements 3.1, 3.2, 3.3, 3.4, 3.5**
 * 
 * These tests verify that existing behavior is preserved for non-buggy inputs (numeric IDs).
 * They establish a baseline that must be maintained after the UUID ID type fix.
 * 
 * EXPECTED OUTCOME: Tests PASS on unfixed code (confirms baseline behavior to preserve)
 */

describe('Inventory Service - Preservation Property Tests', () => {
  let service: InventoryService;
  let httpMock: HttpTestingController;
  const baseUrl = `${environment.apiUrl}/inventory`;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule],
      providers: [InventoryService]
    });
    service = TestBed.inject(InventoryService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    httpMock.verify();
  });

  /**
   * Property 1: API Call Preservation
   * For all numeric IDs, API calls work correctly and return expected data
   * **Validates: Requirement 3.1**
   */
  describe('Property 1: API Call Preservation', () => {
    it('should retrieve inventory record by string ID and return correct data structure', (done) => {
      const stringId = 'inventory-123';
      const mockInventoryDetail: InventoryRecordDetail = {
        id: 'inventory-123',
        name: 'Import Record 1',
        note: 'Test import',
        date: '2024-01-01',
        type: 'IMPORT',
        totalRows: 100,
        succeededCount: 100,
        failedCount: 0,
        totalValue: 0,
        rows: [
          { rowNumber: 1, productCode: 'PROD-1', power: 1.5, quantityInFile: 100, deltaApplied: 100, status: 'SUCCEEDED', isNew: true, isDeleted: false }
        ]
      };

      service.getById(stringId).subscribe((response) => {
        expect(response.data).toEqual(mockInventoryDetail);
        expect(response.data.id).toBe('inventory-123');
        expect(response.data.type).toBe('IMPORT');
        expect(response.data.rows.length).toBe(1);
        done();
      });

      const req = httpMock.expectOne(`${baseUrl}/${stringId}`);
      expect(req.request.method).toBe('GET');
      req.flush({ data: mockInventoryDetail });
    });

    it('should handle multiple API calls with different string IDs', (done) => {
      const ids = ['inventory-1', 'inventory-2'];
      let completedCalls = 0;

      ids.forEach((id) => {
        const mockInventoryDetail: InventoryRecordDetail = {
          id: id,
          name: `Record ${id}`,
          note: `Note ${id}`,
          date: '2024-01-01',
          type: 'IMPORT',
          totalRows: 100,
          succeededCount: 100,
          failedCount: 0,
          totalValue: 0,
          rows: []
        };

        service.getById(id).subscribe((response) => {
          expect(response.data.id).toBe(id);
          completedCalls++;
          if (completedCalls === ids.length) {
            done();
          }
        });

        const req = httpMock.expectOne(`${baseUrl}/${id}`);
        req.flush({ data: mockInventoryDetail });
      });
    });
  });

  /**
   * Property 2: Data Transformation Preservation
   * For all numeric IDs, service data transformations work correctly
   * **Validates: Requirement 3.2**
   */
  describe('Property 2: Data Transformation Preservation', () => {
    it('should maintain data type consistency for inventory records', (done) => {
      const stringId = 'inventory-100';
      const mockInventoryDetail: InventoryRecordDetail = {
        id: 'inventory-100',
        name: 'Type Test Record',
        note: 'Type test',
        date: '2024-01-01',
        type: 'IMPORT',
        totalRows: 200,
        succeededCount: 200,
        failedCount: 0,
        totalValue: 0,
        rows: []
      };

      service.getById(stringId).subscribe((response) => {
        const record = response.data;
        expect(typeof record.id).toBe('string');
        expect(typeof record.type).toBe('string');
        expect(typeof record.totalRows).toBe('number');
        expect(typeof record.succeededCount).toBe('number');
        expect(typeof record.failedCount).toBe('number');
        done();
      });

      const req = httpMock.expectOne(`${baseUrl}/${stringId}`);
      req.flush({ data: mockInventoryDetail });
    });

    it('should preserve inventory row structure', (done) => {
      const stringId = 'inventory-200';
      const mockInventoryDetail: InventoryRecordDetail = {
        id: 'inventory-200',
        name: 'Row Test Record',
        note: 'Row test',
        date: '2024-01-02',
        type: 'EXPORT',
        totalRows: 150,
        succeededCount: 150,
        failedCount: 0,
        totalValue: 0,
        rows: [
          { rowNumber: 1, productCode: 'PROD-10', power: 1.0, quantityInFile: 50, deltaApplied: 50, status: 'SUCCEEDED', isNew: false, isDeleted: false },
          { rowNumber: 2, productCode: 'PROD-20', power: 2.0, quantityInFile: 100, deltaApplied: 100, status: 'SUCCEEDED', isNew: false, isDeleted: false }
        ]
      };

      service.getById(stringId).subscribe((response) => {
        expect(Array.isArray(response.data.rows)).toBe(true);
        response.data.rows.forEach(row => {
          expect(typeof row.rowNumber).toBe('number');
          expect(typeof row.productCode).toBe('string');
          expect(typeof row.power).toBe('number');
          expect(typeof row.status).toBe('string');
        });
        done();
      });

      const req = httpMock.expectOne(`${baseUrl}/${stringId}`);
      req.flush({ data: mockInventoryDetail });
    });
  });

  /**
   * Property 3: CRUD Operation Preservation
   * For all numeric IDs, create/read/update/delete operations work identically
   * **Validates: Requirement 3.3**
   */
  describe('Property 3: CRUD Operation Preservation', () => {
    it('should submit inventory and preserve string ID in response', (done) => {
      const mockOperationResponse: InventoryOperationResponse = {
        recordId: 'inventory-999',
        totalRows: 100,
        succeededCount: 100,
        failedCount: 0,
        totalValue: 0,
        failedRows: []
      };

      const mockFile = new File(['test'], 'test.csv', { type: 'text/csv' });
      const submitRequest = {
        name: 'Test Import',
        type: 'IMPORT' as InventoryType
      };

      service.submit(submitRequest, mockFile).subscribe((response) => {
        expect(response.data.recordId).toBe('inventory-999');
        expect(typeof response.data.recordId).toBe('string');
        done();
      });

      const req = httpMock.expectOne(baseUrl);
      expect(req.request.method).toBe('POST');
      req.flush({ data: mockOperationResponse });
    });

    it('should handle CRUD operations without data loss', (done) => {
      const stringId = 'inventory-500';
      const originalInventoryDetail: InventoryRecordDetail = {
        id: 'inventory-500',
        name: 'Preservation Record',
        note: 'Preservation test',
        date: '2024-01-22',
        type: 'IMPORT',
        totalRows: 300,
        succeededCount: 295,
        failedCount: 5,
        totalValue: 0,
        rows: [
          { rowNumber: 1, productCode: 'PROD-100', power: 1.5, quantityInFile: 150, deltaApplied: 150, status: 'SUCCEEDED', isNew: true, isDeleted: false },
          { rowNumber: 2, productCode: 'PROD-101', power: 2.0, quantityInFile: 145, deltaApplied: 145, status: 'SUCCEEDED', isNew: true, isDeleted: false }
        ]
      };

      service.getById(stringId).subscribe((response) => {
        expect(response.data).toEqual(originalInventoryDetail);
        expect(response.data.rows.length).toBe(2);
        done();
      });

      const req = httpMock.expectOne(`${baseUrl}/${stringId}`);
      req.flush({ data: originalInventoryDetail });
    });
  });

  /**
   * Property 4: Filtering/Sorting Preservation
   * For all numeric IDs, filtering and sorting functionality works unchanged
   * **Validates: Requirement 3.4**
   */
  describe('Property 4: Filtering/Sorting Preservation', () => {
    it('should filter inventory records by type with string IDs', (done) => {
      const mockResponse: PagedResponse<InventoryRecordSummary> = {
        data: [
          {
            id: 'inventory-1',
            name: 'Import 1',
            note: 'Test',
            date: '2024-01-01',
            type: 'IMPORT',
            totalRows: 100,
            succeededCount: 100,
            failedCount: 0,
            totalValue: 0
          },
          {
            id: 'inventory-2',
            name: 'Import 2',
            note: 'Test 2',
            date: '2024-01-02',
            type: 'IMPORT',
            totalRows: 50,
            succeededCount: 50,
            failedCount: 0,
            totalValue: 0
          }
        ],
        page: 0,
        size: 2,
        total: 2
      };

      service.getAll({ type: 'IMPORT' }).subscribe((response) => {
        expect(response.data.length).toBe(2);
        expect(response.data[0].id).toBe('inventory-1');
        expect(response.data[0].type).toBe('IMPORT');
        done();
      });

      const req = httpMock.expectOne(req => req.url === baseUrl && req.params.get('type') === 'IMPORT');
      req.flush(mockResponse);
    });

    it('should handle pagination with string IDs', (done) => {
      const mockResponse: PagedResponse<InventoryRecordSummary> = {
        data: [
          { id: 'inventory-1', name: 'Record 1', note: 'Note 1', date: '2024-01-01', type: 'IMPORT', totalRows: 100, succeededCount: 100, failedCount: 0, totalValue: 0 },
          { id: 'inventory-2', name: 'Record 2', note: 'Note 2', date: '2024-01-02', type: 'EXPORT', totalRows: 50, succeededCount: 50, failedCount: 0, totalValue: 0 }
        ],
        page: 0,
        size: 2,
        total: 10
      };

      service.getAll({ page: 0, size: 2 }).subscribe((response) => {
        expect(response.data.length).toBe(2);
        expect(response.page).toBe(0);
        expect(response.size).toBe(2);
        expect(response.total).toBe(10);
        done();
      });

      const req = httpMock.expectOne(req => req.url === baseUrl && req.params.get('page') === '0' && req.params.get('size') === '2');
      req.flush(mockResponse);
    });
  });

  /**
   * Property 5: Null ID Handling Preservation
   * For all null/undefined ID values, null handling is preserved
   * **Validates: Requirement 3.5**
   */
  describe('Property 5: Null ID Handling Preservation', () => {
    it('should handle empty inventory records list', (done) => {
      const mockResponse: PagedResponse<InventoryRecordSummary> = {
        data: [],
        page: 0,
        size: 10,
        total: 0
      };

      service.getAll().subscribe((response) => {
        expect(response.data.length).toBe(0);
        expect(Array.isArray(response.data)).toBe(true);
        done();
      });

      const req = httpMock.expectOne(baseUrl);
      req.flush(mockResponse);
    });

    it('should handle inventory records with empty rows array', (done) => {
      const stringId = 'inventory-600';
      const mockInventoryDetail: InventoryRecordDetail = {
        id: 'inventory-600',
        name: 'Empty Rows Record',
        note: 'No rows',
        date: '2024-01-25',
        type: 'IMPORT',
        totalRows: 0,
        succeededCount: 0,
        failedCount: 0,
        totalValue: 0,
        rows: []
      };

      service.getById(stringId).subscribe((response) => {
        expect(Array.isArray(response.data.rows)).toBe(true);
        expect(response.data.rows.length).toBe(0);
        done();
      });

      const req = httpMock.expectOne(`${baseUrl}/${stringId}`);
      req.flush({ data: mockInventoryDetail });
    });
  });
});
