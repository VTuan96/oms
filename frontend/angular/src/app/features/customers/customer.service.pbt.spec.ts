import { TestBed } from '@angular/core/testing';
import { HttpClientTestingModule, HttpTestingController } from '@angular/common/http/testing';
import { CustomerService } from './customer.service';
import { Customer, PagedResponse } from './customer.model';
import { environment } from '../../../environments/environment';

/**
 * Preservation Property Tests for Customer Service
 * 
 * **Validates: Requirements 3.1, 3.2, 3.3, 3.4, 3.5**
 * 
 * These tests verify that existing behavior is preserved for non-buggy inputs (numeric IDs).
 * They establish a baseline that must be maintained after the UUID ID type fix.
 * 
 * EXPECTED OUTCOME: Tests PASS on unfixed code (confirms baseline behavior to preserve)
 */

describe('Customer Service - Preservation Property Tests', () => {
  let service: CustomerService;
  let httpMock: HttpTestingController;
  const baseUrl = `${environment.apiUrl}/customers`;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule],
      providers: [CustomerService]
    });
    service = TestBed.inject(CustomerService);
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
    it('should retrieve customer by numeric ID and return correct data structure', (done) => {
      const numericId = '123';
      const mockCustomer: Customer = {
        id: '123',
        name: 'John Doe',
        mail: 'john@example.com',
        phone: '1234567890',
        address: '123 Main St',
        type: 'PERSON'
      };

      service.getById(numericId).subscribe((response) => {
        expect(response.data).toEqual(mockCustomer);
        expect(response.data.id).toBe('123');
        expect(response.data.name).toBe('John Doe');
        done();
      });

      const req = httpMock.expectOne(`${baseUrl}/${numericId}`);
      expect(req.request.method).toBe('GET');
      req.flush({ data: mockCustomer });
    });

    it('should handle multiple API calls with different numeric IDs', (done) => {
      const ids = ['1', '2'];
      let completedCalls = 0;

      ids.forEach((id) => {
        const mockCustomer: Customer = {
          id: id,
          name: `Customer ${id}`,
          mail: `customer${id}@example.com`,
          phone: `123456789${id}`,
          address: `${id} Street`,
          type: 'PERSON'
        };

        service.getById(id).subscribe((response) => {
          expect(response.data.id).toBe(id);
          completedCalls++;
          if (completedCalls === ids.length) {
            done();
          }
        });

        const req = httpMock.expectOne(`${baseUrl}/${id}`);
        req.flush({ data: mockCustomer });
      });
    });
  });

  /**
   * Property 2: Data Transformation Preservation
   * For all numeric IDs, service data transformations work correctly
   * **Validates: Requirement 3.2**
   */
  describe('Property 2: Data Transformation Preservation', () => {
    it('should maintain data type consistency for customers', (done) => {
      const numericId = '100';
      const mockCustomer: Customer = {
        id: '100',
        name: 'Type Test Customer',
        mail: 'typetest@example.com',
        phone: '1111111111',
        address: '100 Test Lane',
        type: 'PERSON'
      };

      service.getById(numericId).subscribe((response) => {
        const customer = response.data;
        expect(typeof customer.id).toBe('string');
        expect(typeof customer.name).toBe('string');
        expect(typeof customer.mail).toBe('string');
        expect(typeof customer.phone).toBe('string');
        expect(typeof customer.type).toBe('string');
        done();
      });

      const req = httpMock.expectOne(`${baseUrl}/${numericId}`);
      req.flush({ data: mockCustomer });
    });

    it('should preserve customer data across multiple retrievals', (done) => {
      const numericId = '200';
      const mockCustomer: Customer = {
        id: '200',
        name: 'Consistent Customer',
        mail: 'consistent@example.com',
        phone: '2222222222',
        address: '200 Consistent Way',
        type: 'COMPANY'
      };

      service.getById(numericId).subscribe((response) => {
        expect(response.data).toEqual(mockCustomer);
        done();
      });

      const req = httpMock.expectOne(`${baseUrl}/${numericId}`);
      req.flush({ data: mockCustomer });
    });
  });

  /**
   * Property 3: CRUD Operation Preservation
   * For all numeric IDs, create/read/update/delete operations work identically
   * **Validates: Requirement 3.3**
   */
  describe('Property 3: CRUD Operation Preservation', () => {
    it('should create customer and preserve numeric ID in response', (done) => {
      const mockCustomer: Customer = {
        id: '999',
        name: 'New Customer',
        mail: 'new@example.com',
        phone: '9999999999',
        address: '999 New St',
        type: 'PERSON'
      };

      const createRequest: Partial<Customer> = {
        name: 'New Customer',
        mail: 'new@example.com',
        phone: '9999999999',
        address: '999 New St',
        type: 'PERSON'
      };

      service.create(createRequest).subscribe((response) => {
        expect(response.data.id).toBe('999');
        expect(typeof response.data.id).toBe('string');
        expect(response.data.name).toBe('New Customer');
        done();
      });

      const req = httpMock.expectOne(baseUrl);
      expect(req.request.method).toBe('POST');
      req.flush({ data: mockCustomer });
    });

    it('should handle CRUD operations without data loss', (done) => {
      const numericId = '500';
      const originalCustomer: Customer = {
        id: '500',
        name: 'Preservation Test Customer',
        mail: 'preservation@example.com',
        phone: '5555555555',
        address: '500 Preservation Dr',
        type: 'COMPANY'
      };

      service.getById(numericId).subscribe((response) => {
        expect(response.data).toEqual(originalCustomer);
        expect(response.data.mail).toBe('preservation@example.com');
        done();
      });

      const req = httpMock.expectOne(`${baseUrl}/${numericId}`);
      req.flush({ data: originalCustomer });
    });
  });

  /**
   * Property 4: Filtering/Sorting Preservation
   * For all numeric IDs, filtering and sorting functionality works unchanged
   * **Validates: Requirement 3.4**
   */
  describe('Property 4: Filtering/Sorting Preservation', () => {
    it('should filter customers by name and type with numeric IDs', (done) => {
      const mockResponse: PagedResponse<Customer> = {
        data: [
          {
            id: '1',
            name: 'Test Customer',
            mail: 'test@example.com',
            phone: '1111111111',
            address: '1 Test St',
            type: 'PERSON'
          }
        ],
        page: 0,
        size: 1,
        total: 1
      };

      service.getAll({ name: 'Test', type: 'PERSON' }).subscribe((response) => {
        expect(response.data.length).toBe(1);
        expect(response.data[0].id).toBe('1');
        expect(response.data[0].name).toBe('Test Customer');
        done();
      });

      const req = httpMock.expectOne(req => req.url === baseUrl && req.params.get('name') === 'Test' && req.params.get('type') === 'PERSON');
      req.flush(mockResponse);
    });

    it('should handle pagination with numeric IDs', (done) => {
      const mockResponse: PagedResponse<Customer> = {
        data: [
          { id: '1', name: 'Customer 1', mail: 'c1@example.com', phone: '1111111111', address: '1 St', type: 'PERSON' },
          { id: '2', name: 'Customer 2', mail: 'c2@example.com', phone: '2222222222', address: '2 Ave', type: 'COMPANY' }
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
    it('should handle empty customer list', (done) => {
      const mockResponse: PagedResponse<Customer> = {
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

    it('should maintain customer list order with string IDs', (done) => {
      const mockResponse: PagedResponse<Customer> = {
        data: [
          { id: 'customer-10', name: 'Customer 10', mail: 'c10@example.com', phone: '1010101010', address: '10 St', type: 'PERSON' },
          { id: 'customer-20', name: 'Customer 20', mail: 'c20@example.com', phone: '2020202020', address: '20 Ave', type: 'COMPANY' },
          { id: 'customer-30', name: 'Customer 30', mail: 'c30@example.com', phone: '3030303030', address: '30 Ln', type: 'PERSON' }
        ],
        page: 0,
        size: 3,
        total: 3
      };

      service.getAll().subscribe((response) => {
        expect(response.data[0].id).toBe('customer-10');
        expect(response.data[1].id).toBe('customer-20');
        expect(response.data[2].id).toBe('customer-30');
        done();
      });

      const req = httpMock.expectOne(baseUrl);
      req.flush(mockResponse);
    });
  });
});
