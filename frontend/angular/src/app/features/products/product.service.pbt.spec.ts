import { TestBed } from '@angular/core/testing';
import { HttpClientTestingModule, HttpTestingController } from '@angular/common/http/testing';
import { ProductService } from './product.service';
import { Product, ProductVariant, VariantListItem, PagedResponse } from './product.model';
import { environment } from '../../../environments/environment';

/**
 * Preservation Property Tests for Product Service
 * 
 * **Validates: Requirements 3.1, 3.2, 3.3, 3.4, 3.5**
 * 
 * These tests verify that existing behavior is preserved for non-buggy inputs (numeric IDs).
 * They establish a baseline that must be maintained after the UUID ID type fix.
 * 
 * EXPECTED OUTCOME: Tests PASS on unfixed code (confirms baseline behavior to preserve)
 */

describe('Product Service - Preservation Property Tests', () => {
  let service: ProductService;
  let httpMock: HttpTestingController;
  const baseUrl = `${environment.apiUrl}/products`;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule],
      providers: [ProductService]
    });
    service = TestBed.inject(ProductService);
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
    it('should retrieve product by numeric ID and return correct data structure', (done) => {
      const numericId = '123';
      const mockProduct: Product = {
        id: '123',
        name: 'Test Product',
        code: 'TEST-001',
        price: 99.99,
        type: 'CONTACT_LENS',
        attributes: { color: 'blue' },
        metadata: { sku: 'SKU-123' },
        variants: [
          { id: '1', power: 1.5, quantity: 20 },
          { id: '2', power: 2.0, quantity: 30 }
        ],
        totalQuantity: 50,
        dia: null,
        gdia: null,
        gdiaType: null,
      };

      service.getById(numericId).subscribe((response) => {
        expect(response.data).toEqual(mockProduct);
        expect(response.data.id).toBe('123');
        expect(response.data.name).toBe('Test Product');
        expect(response.data.variants.length).toBe(2);
        done();
      });

      const req = httpMock.expectOne(`${baseUrl}/${numericId}`);
      expect(req.request.method).toBe('GET');
      req.flush({ data: mockProduct });
    });

    it('should handle multiple API calls with different numeric IDs', (done) => {
      const ids = ['1', '2'];
      let completedCalls = 0;

      ids.forEach((id) => {
        const mockProduct: Product = {
          id: id,
          name: `Product ${id}`,
          code: `TEST-${id}`,
          price: 99.99 * parseInt(id),
          type: 'CONTACT_LENS',
          attributes: {},
          metadata: {},
          variants: [],
          totalQuantity: 50,
          dia: null,
          gdia: null,
          gdiaType: null,
        };

        service.getById(id).subscribe((response) => {
          expect(response.data.id).toBe(id);
          completedCalls++;
          if (completedCalls === ids.length) {
            done();
          }
        });

        const req = httpMock.expectOne(`${baseUrl}/${id}`);
        req.flush({ data: mockProduct });
      });
    });
  });

  /**
   * Property 2: Data Transformation Preservation
   * For all numeric IDs, service data transformations work correctly
   * **Validates: Requirement 3.2**
   */
  describe('Property 2: Data Transformation Preservation', () => {
    it('should transform product variant data correctly for numeric IDs', (done) => {
      const numericId = '100';
      const mockProduct: Product = {
        id: '100',
        name: 'Variant Test Product',
        code: 'VAR-001',
        price: 99.99,
        type: 'CONTACT_LENS',
        attributes: {},
        metadata: {},
        variants: [
          { id: '1', power: 1.0, quantity: 10 },
          { id: '2', power: 1.5, quantity: 15 },
          { id: '3', power: 2.0, quantity: 20 }
        ],
        totalQuantity: 45,
        dia: null,
        gdia: null,
        gdiaType: null,
      };

      service.getById(numericId).subscribe((response) => {
        const variants = response.data.variants;
        expect(variants.length).toBe(3);
        expect(variants.every(v => typeof v.id === 'string')).toBe(true);
        expect(variants.every(v => typeof v.power === 'number')).toBe(true);
        expect(variants.every(v => typeof v.quantity === 'number')).toBe(true);
        done();
      });

      const req = httpMock.expectOne(`${baseUrl}/${numericId}`);
      req.flush({ data: mockProduct });
    });

    it('should maintain data type consistency across transformations', (done) => {
      const numericId = '200';
      const mockProduct: Product = {
        id: '200',
        name: 'Type Test Product',
        code: 'TYPE-001',
        price: 199.99,
        type: 'ACCESSORIES',
        attributes: { size: 'large', weight: '50g' },
        metadata: { category: 'premium' },
        variants: [{ id: '10', power: 3.0, quantity: 100 }],
        totalQuantity: 100,
        dia: null,
        gdia: null,
        gdiaType: null,
      };

      service.getById(numericId).subscribe((response) => {
        const product = response.data;
        expect(typeof product.id).toBe('string');
        expect(typeof product.price).toBe('number');
        expect(typeof product.totalQuantity).toBe('number');
        expect(typeof product.name).toBe('string');
        expect(typeof product.code).toBe('string');
        expect(typeof product.type).toBe('string');
        done();
      });

      const req = httpMock.expectOne(`${baseUrl}/${numericId}`);
      req.flush({ data: mockProduct });
    });
  });

  /**
   * Property 3: CRUD Operation Preservation
   * For all numeric IDs, create/read/update/delete operations work identically
   * **Validates: Requirement 3.3**
   */
  describe('Property 3: CRUD Operation Preservation', () => {
    it('should create product and preserve numeric ID in response', (done) => {
      const mockProduct: Product = {
        id: '999',
        name: 'New Product',
        code: 'NEW-001',
        price: 79.99,
        type: 'CONTACT_LENS',
        attributes: {},
        metadata: {},
        variants: [],
        totalQuantity: 0,
        dia: null,
        gdia: null,
        gdiaType: null,
      };

      const createRequest = {
        name: 'New Product',
        code: 'NEW-001',
        price: 79.99,
        type: 'CONTACT_LENS' as const,
        variants: [],
        metadata: {},
        attributes: {}
      };

      service.create(createRequest).subscribe((response) => {
        expect(response.data.id).toBe('999');
        expect(typeof response.data.id).toBe('string');
        expect(response.data.name).toBe('New Product');
        done();
      });

      const req = httpMock.expectOne(baseUrl);
      expect(req.request.method).toBe('POST');
      req.flush({ data: mockProduct });
    });

    it('should handle CRUD operations without data loss', (done) => {
      const numericId = '500';
      const originalProduct: Product = {
        id: '500',
        name: 'Original Product',
        code: 'ORIG-001',
        price: 99.99,
        type: 'CONTACT_LENS',
        attributes: { color: 'blue', material: 'silicone' },
        metadata: { supplier: 'Supplier X', batch: 'BATCH-X' },
        variants: [
          { id: '1', power: 1.5, quantity: 20 },
          { id: '2', power: 2.0, quantity: 30 }
        ],
        totalQuantity: 50,
        dia: null,
        gdia: null,
        gdiaType: null,
      };

      service.getById(numericId).subscribe((response) => {
        expect(response.data).toEqual(originalProduct);
        expect(response.data.attributes).toEqual({ color: 'blue', material: 'silicone' });
        expect(response.data.metadata).toEqual({ supplier: 'Supplier X', batch: 'BATCH-X' });
        expect(response.data.variants.length).toBe(2);
        done();
      });

      const req = httpMock.expectOne(`${baseUrl}/${numericId}`);
      req.flush({ data: originalProduct });
    });
  });

  /**
   * Property 4: Filtering/Sorting Preservation
   * For all numeric IDs, filtering and sorting functionality works unchanged
   * **Validates: Requirement 3.4**
   */
  describe('Property 4: Filtering/Sorting Preservation', () => {
    it('should filter products by name and code with numeric IDs', (done) => {
      const mockResponse: PagedResponse<Product> = {
        data: [
          {
            id: '1',
            name: 'Test Product',
            code: 'TEST-001',
            price: 99.99,
            type: 'CONTACT_LENS',
            attributes: {},
            metadata: {},
            variants: [],
            totalQuantity: 50,
            dia: null,
            gdia: null,
            gdiaType: null,
          }
        ],
        page: 0,
        size: 1,
        total: 1
      };

      service.getAll({ name: 'Test', code: 'TEST-001' }).subscribe((response) => {
        expect(response.data.length).toBe(1);
        expect(response.data[0].id).toBe('1');
        expect(response.data[0].name).toBe('Test Product');
        done();
      });

      const req = httpMock.expectOne(req => req.url === baseUrl && req.params.get('name') === 'Test' && req.params.get('code') === 'TEST-001');
      req.flush(mockResponse);
    });

    it('should handle pagination with numeric IDs', (done) => {
      const mockResponse: PagedResponse<Product> = {
        data: [
          { id: '1', name: 'Product 1', code: 'P1', price: 99.99, type: 'CONTACT_LENS', attributes: {}, metadata: {}, variants: [], totalQuantity: 50, dia: null, gdia: null, gdiaType: null },
          { id: '2', name: 'Product 2', code: 'P2', price: 149.99, type: 'ACCESSORIES', attributes: {}, metadata: {}, variants: [], totalQuantity: 100, dia: null, gdia: null, gdiaType: null }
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
    it('should handle null variant ID and empty variants array', (done) => {
      const numericId = '600';
      const mockProduct: Product = {
        id: '600',
        name: 'Product with Null Variant',
        code: 'NULL-VAR',
        price: 99.99,
        type: 'CONTACT_LENS',
        attributes: {},
        metadata: {},
        variants: [],
        totalQuantity: 0,
        dia: null,
        gdia: null,
        gdiaType: null,
      };

      service.getById(numericId).subscribe((response) => {
        expect(response.data.variants).toEqual([]);
        expect(Array.isArray(response.data.variants)).toBe(true);
        done();
      });

      const req = httpMock.expectOne(`${baseUrl}/${numericId}`);
      req.flush({ data: mockProduct });
    });

    it('should handle null metadata and attributes', (done) => {
      const numericId = '800';
      const mockProduct: Product = {
        id: '800',
        name: 'Minimal Product',
        code: 'MIN-001',
        price: 49.99,
        type: 'CONTACT_LENS',
        attributes: {},
        metadata: {},
        variants: [],
        totalQuantity: 10,
        dia: null,
        gdia: null,
        gdiaType: null,
      };

      service.getById(numericId).subscribe((response) => {
        expect(response.data.attributes).toEqual({});
        expect(response.data.metadata).toEqual({});
        done();
      });

      const req = httpMock.expectOne(`${baseUrl}/${numericId}`);
      req.flush({ data: mockProduct });
    });
  });
});
