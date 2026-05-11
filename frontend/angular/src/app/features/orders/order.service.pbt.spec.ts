import { TestBed } from '@angular/core/testing';
import { HttpClientTestingModule, HttpTestingController } from '@angular/common/http/testing';
import { OrderService } from './order.service';
import { Order, OrderDetail, CartItem, PagedResponse, OrderStatus } from './order.model';
import { environment } from '../../../environments/environment';

/**
 * Preservation Property Tests for Order Service
 * 
 * **Validates: Requirements 3.1, 3.2, 3.3, 3.4, 3.5**
 * 
 * These tests verify that existing behavior is preserved for non-buggy inputs (numeric IDs).
 * They establish a baseline that must be maintained after the UUID ID type fix.
 * 
 * EXPECTED OUTCOME: Tests PASS on unfixed code (confirms baseline behavior to preserve)
 */

describe('Order Service - Preservation Property Tests', () => {
  let service: OrderService;
  let httpMock: HttpTestingController;
  const baseUrl = `${environment.apiUrl}/orders`;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule],
      providers: [OrderService]
    });
    service = TestBed.inject(OrderService);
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
    it('should retrieve order by string ID and return correct data structure', (done) => {
      const stringId = '550e8400-e29b-41d4-a716-446655440000';
      const mockOrderDetail: OrderDetail = {
        id: '550e8400-e29b-41d4-a716-446655440000',
        customerId: '660e8400-e29b-41d4-a716-446655440001',
        customerName: 'John Doe',
        totalPrice: 299.97,
        totalQuantity: 3,
        date: '2024-01-01',
        note: 'Test order',
        cancelReason: null,
        status: 'CONFIRMED',
        items: [
          {
            id: 'dd0e8400-e29b-41d4-a716-446655440008',
            productId: 'ee0e8400-e29b-41d4-a716-446655440009',
            productName: 'Product A',
            productCode: 'PROD-A',
            price: 99.99,
            originalPrice: 119.99,
            quantity: 2,
            variantId: 'ff0e8400-e29b-41d4-a716-44665544000a',
            power: 1.5,
            voucherApplication: null
          }
        ]
      };

      service.getById(stringId).subscribe((response) => {
        expect(response.data).toEqual(mockOrderDetail);
        expect(response.data.id).toBe('550e8400-e29b-41d4-a716-446655440000');
        expect(response.data.items.length).toBe(1);
        done();
      });

      const req = httpMock.expectOne(`${baseUrl}/${stringId}`);
      expect(req.request.method).toBe('GET');
      req.flush({ data: mockOrderDetail });
    });

    it('should handle multiple API calls with different string IDs', (done) => {
      const ids = ['550e8400-e29b-41d4-a716-446655440000', '660e8400-e29b-41d4-a716-446655440001'];
      let completedCalls = 0;

      ids.forEach((id, index) => {
        const mockOrderDetail: OrderDetail = {
          id: id,
          customerId: ['880e8400-e29b-41d4-a716-446655440003', '990e8400-e29b-41d4-a716-446655440004'][index],
          customerName: `Customer ${index + 1}`,
          totalPrice: 99.99 * (index + 1),
          totalQuantity: index + 1,
          date: '2024-01-01',
          note: '',
          cancelReason: null,
          status: 'CONFIRMED',
          items: []
        };

        service.getById(id).subscribe((response) => {
          expect(response.data.id).toBe(id);
          completedCalls++;
          if (completedCalls === ids.length) {
            done();
          }
        });

        const req = httpMock.expectOne(`${baseUrl}/${id}`);
        req.flush({ data: mockOrderDetail });
      });
    });
  });

  /**
   * Property 2: Data Transformation Preservation
   * For all numeric IDs, service data transformations work correctly
   * **Validates: Requirement 3.2**
   */
  describe('Property 2: Data Transformation Preservation', () => {
    it('should transform cart item data correctly for string IDs', (done) => {
      const stringId = '550e8400-e29b-41d4-a716-446655440010';
      const mockOrderDetail: OrderDetail = {
        id: '550e8400-e29b-41d4-a716-446655440010',
        customerId: '660e8400-e29b-41d4-a716-446655440011',
        customerName: 'Test Customer',
        totalPrice: 299.97,
        totalQuantity: 3,
        date: '2024-01-01',
        note: '',
        cancelReason: null,
        status: 'CONFIRMED',
        items: [
          {
            id: '770e8400-e29b-41d4-a716-446655440012',
            productId: '880e8400-e29b-41d4-a716-446655440013',
            productName: 'Product 1',
            productCode: 'P1',
            price: 99.99,
            originalPrice: null,
            quantity: 1,
            variantId: '990e8400-e29b-41d4-a716-446655440014',
            power: 1.5,
            voucherApplication: null
          },
          {
            id: 'aa0e8400-e29b-41d4-a716-446655440015',
            productId: 'bb0e8400-e29b-41d4-a716-446655440016',
            productName: 'Product 2',
            productCode: 'P2',
            price: 149.99,
            originalPrice: 199.99,
            quantity: 2,
            variantId: null,
            power: null,
            voucherApplication: {
              voucherCode: 'VOUCHER-001',
              voucherType: 'DISCOUNT',
              discountAmount: 50,
              freeProductId: null
            }
          }
        ]
      };

      service.getById(stringId).subscribe((response) => {
        const items = response.data.items;
        expect(items.length).toBe(2);
        expect(items.every(item => typeof item.id === 'string')).toBe(true);
        expect(items.every(item => typeof item.productId === 'string')).toBe(true);
        expect(items.every(item => typeof item.quantity === 'number')).toBe(true);
        done();
      });

      const req = httpMock.expectOne(`${baseUrl}/${stringId}`);
      req.flush({ data: mockOrderDetail });
    });

    it('should maintain data type consistency across transformations', (done) => {
      const stringId = 'cc0e8400-e29b-41d4-a716-446655440017';
      const mockOrderDetail: OrderDetail = {
        id: 'cc0e8400-e29b-41d4-a716-446655440017',
        customerId: 'dd0e8400-e29b-41d4-a716-446655440018',
        customerName: 'Type Test Customer',
        totalPrice: 199.99,
        totalQuantity: 2,
        date: '2024-01-02',
        note: 'Type test',
        cancelReason: null,
        status: 'CONFIRMED',
        items: []
      };

      service.getById(stringId).subscribe((response) => {
        const order = response.data;
        expect(typeof order.id).toBe('string');
        expect(typeof order.customerId).toBe('string');
        expect(typeof order.totalPrice).toBe('number');
        expect(typeof order.totalQuantity).toBe('number');
        expect(typeof order.customerName).toBe('string');
        expect(typeof order.date).toBe('string');
        expect(typeof order.status).toBe('string');
        done();
      });

      const req = httpMock.expectOne(`${baseUrl}/${stringId}`);
      req.flush({ data: mockOrderDetail });
    });
  });

  /**
   * Property 3: CRUD Operation Preservation
   * For all numeric IDs, create/read/update/delete operations work identically
   * **Validates: Requirement 3.3**
   */
  describe('Property 3: CRUD Operation Preservation', () => {
    it('should update order status with string ID', (done) => {
      const stringId = '330e8400-e29b-41d4-a716-44665544001d';
      const newStatus: OrderStatus = 'CANCELLED';
      const mockOrder: Order = {
        id: '330e8400-e29b-41d4-a716-44665544001d',
        customerId: '440e8400-e29b-41d4-a716-44665544001e',
        customerName: 'Status Update Test',
        totalPrice: 299.97,
        totalQuantity: 3,
        date: '2024-01-04',
        note: '',
        cancelReason: null,
        status: newStatus
      };

      service.updateStatus(stringId, newStatus).subscribe((response) => {
        expect(response.data.id).toBe('330e8400-e29b-41d4-a716-44665544001d');
        expect(response.data.status).toBe('CANCELLED');
        done();
      });

      const req = httpMock.expectOne(`${baseUrl}/${stringId}/status`);
      expect(req.request.method).toBe('PATCH');
      req.flush({ data: mockOrder });
    });

    it('should handle CRUD operations without data loss', (done) => {
      const stringId = 'bb0e8400-e29b-41d4-a716-446655440025';
      const originalOrder: OrderDetail = {
        id: 'bb0e8400-e29b-41d4-a716-446655440025',
        customerId: 'cc0e8400-e29b-41d4-a716-446655440026',
        customerName: 'Data Preservation Test',
        totalPrice: 599.97,
        totalQuantity: 5,
        date: '2024-01-06',
        note: 'Important order',
        cancelReason: null,
        status: 'CONFIRMED',
        items: [
          {
            id: 'dd0e8400-e29b-41d4-a716-446655440027',
            productId: 'ee0e8400-e29b-41d4-a716-446655440028',
            productName: 'Product X',
            productCode: 'PROD-X',
            price: 99.99,
            originalPrice: null,
            quantity: 3,
            variantId: 'ff0e8400-e29b-41d4-a716-446655440029',
            power: 2.0,
            voucherApplication: null
          },
          {
            id: '110e8400-e29b-41d4-a716-44665544002a',
            productId: '220e8400-e29b-41d4-a716-44665544002b',
            productName: 'Product Y',
            productCode: 'PROD-Y',
            price: 199.99,
            originalPrice: 249.99,
            quantity: 2,
            variantId: null,
            power: null,
            voucherApplication: {
              voucherCode: 'PROMO-100',
              voucherType: 'DISCOUNT',
              discountAmount: 100,
              freeProductId: null
            }
          }
        ]
      };

      service.getById(stringId).subscribe((response) => {
        expect(response.data).toEqual(originalOrder);
        expect(response.data.items.length).toBe(2);
        expect(response.data.items[0].productId).toBe('ee0e8400-e29b-41d4-a716-446655440028');
        expect(response.data.items[1].voucherApplication?.discountAmount).toBe(100);
        done();
      });

      const req = httpMock.expectOne(`${baseUrl}/${stringId}`);
      req.flush({ data: originalOrder });
    });
  });

  /**
   * Property 4: Filtering/Sorting Preservation
   * For all numeric IDs, filtering and sorting functionality works unchanged
   * **Validates: Requirement 3.4**
   */
  describe('Property 4: Filtering/Sorting Preservation', () => {
    it('should filter orders by customer name and date range with string IDs', (done) => {
      const mockResponse: PagedResponse<Order> = {
        data: [
          {
            id: '330e8400-e29b-41d4-a716-44665544002c',
            customerId: '440e8400-e29b-41d4-a716-44665544002d',
            customerName: 'John Doe',
            totalPrice: 299.97,
            totalQuantity: 3,
            date: '2024-01-01',
            note: '',
            cancelReason: null,
            status: 'CONFIRMED'
          }
        ],
        page: 0,
        size: 1,
        total: 1
      };

      service.getAll({ customerName: 'John', from: '2024-01-01', to: '2024-01-10' }).subscribe((response) => {
        expect(response.data.length).toBe(1);
        expect(response.data[0].id).toBe('330e8400-e29b-41d4-a716-44665544002c');
        expect(response.data[0].customerName).toBe('John Doe');
        done();
      });

      const req = httpMock.expectOne(req => 
        req.url === baseUrl && 
        req.params.get('customerName') === 'John' &&
        req.params.get('from') === '2024-01-01' &&
        req.params.get('to') === '2024-01-10'
      );
      req.flush(mockResponse);
    });

    it('should handle pagination with string IDs', (done) => {
      const mockResponse: PagedResponse<Order> = {
        data: [
          { id: '770e8400-e29b-41d4-a716-446655440030', customerId: '880e8400-e29b-41d4-a716-446655440031', customerName: 'Customer 1', totalPrice: 99.99, totalQuantity: 1, date: '2024-01-01', note: '', cancelReason: null, status: 'CONFIRMED' },
          { id: '990e8400-e29b-41d4-a716-446655440032', customerId: 'aa0e8400-e29b-41d4-a716-446655440033', customerName: 'Customer 2', totalPrice: 149.99, totalQuantity: 2, date: '2024-01-02', note: '', cancelReason: null, status: 'CONFIRMED' }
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
    it('should handle null variant ID and voucherApplication in cart items', (done) => {
      const stringId = 'dd0e8400-e29b-41d4-a716-446655440036';
      const mockOrderDetail: OrderDetail = {
        id: 'dd0e8400-e29b-41d4-a716-446655440036',
        customerId: 'ee0e8400-e29b-41d4-a716-446655440037',
        customerName: 'Null Variant Test',
        totalPrice: 99.99,
        totalQuantity: 1,
        date: '2024-01-20',
        note: '',
        cancelReason: null,
        status: 'CONFIRMED',
        items: [
          {
            id: 'ff0e8400-e29b-41d4-a716-446655440038',
            productId: '110e8400-e29b-41d4-a716-446655440039',
            productName: 'Product No Variant',
            productCode: 'NO-VAR',
            price: 99.99,
            originalPrice: null,
            quantity: 1,
            variantId: null,
            power: null,
            voucherApplication: null
          }
        ]
      };

      service.getById(stringId).subscribe((response) => {
        expect(response.data.items[0].variantId).toBeNull();
        expect(response.data.items[0].power).toBeNull();
        expect(response.data.items[0].voucherApplication).toBeNull();
        done();
      });

      const req = httpMock.expectOne(`${baseUrl}/${stringId}`);
      req.flush({ data: mockOrderDetail });
    });

    it('should handle empty items array', (done) => {
      const stringId = '660e8400-e29b-41d4-a716-44665544003e';
      const mockOrderDetail: OrderDetail = {
        id: '660e8400-e29b-41d4-a716-44665544003e',
        customerId: '770e8400-e29b-41d4-a716-44665544003f',
        customerName: 'Empty Items Test',
        totalPrice: 0,
        totalQuantity: 0,
        date: '2024-01-22',
        note: '',
        cancelReason: null,
        status: 'DRAFT',
        items: []
      };

      service.getById(stringId).subscribe((response) => {
        expect(Array.isArray(response.data.items)).toBe(true);
        expect(response.data.items.length).toBe(0);
        done();
      });

      const req = httpMock.expectOne(`${baseUrl}/${stringId}`);
      req.flush({ data: mockOrderDetail });
    });
  });
});
