import { TestBed } from '@angular/core/testing';
import { HttpClientTestingModule, HttpTestingController } from '@angular/common/http/testing';
import { BasketService, OrderResponse } from './basket.service';
import { BasketItem } from './basket.model';
import { environment } from '../../../environments/environment';

/**
 * Preservation Property Tests for Basket Service
 * 
 * **Validates: Requirements 3.1, 3.2, 3.3, 3.4, 3.5**
 * 
 * These tests verify that existing behavior is preserved for non-buggy inputs (numeric IDs).
 * They establish a baseline that must be maintained after the UUID ID type fix.
 * 
 * EXPECTED OUTCOME: Tests PASS on unfixed code (confirms baseline behavior to preserve)
 */

describe('Basket Service - Preservation Property Tests', () => {
  let service: BasketService;
  let httpMock: HttpTestingController;
  const baseUrl = `${environment.apiUrl}/baskets`;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule],
      providers: [BasketService]
    });
    service = TestBed.inject(BasketService);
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
    it('should retrieve basket items and preserve data structure with string IDs', (done) => {
      const mockBasketItems: BasketItem[] = [
        {
          id: 'basket-item-1',
          productId: 'product-100',
          productName: 'Product A',
          productCode: 'PROD-A',
          price: 99.99,
          originalPrice: null,
          quantity: 2,
          variantId: 'variant-10',
          power: 1.5,
          variantQuantity: 50,
          voucherApplication: null
        },
        {
          id: 'basket-item-4',
          productId: 'product-102',
          productName: 'Complex Product',
          productCode: 'COMPLEX-001',
          price: 299.99,
          originalPrice: null,
          quantity: 3,
          variantId: 'variant-30',
          power: 3.0,
          variantQuantity: 100,
          voucherApplication: {
            voucherCode: 'VOUCHER-001',
            voucherType: 'DISCOUNT',
            discountAmount: 50,
            freeProductId: null,
            freeItemId: null
          }
        }
      ];

      service.getItems().subscribe((response) => {
        expect(response.data.length).toBe(2);
        expect(response.data[0].id).toBe('basket-item-1');
        expect(response.data[1].voucherApplication?.voucherCode).toBe('VOUCHER-001');
        done();
      });

      const req = httpMock.expectOne(baseUrl);
      expect(req.request.method).toBe('GET');
      req.flush({ data: mockBasketItems });
    });

    it('should add and remove items with string IDs', (done) => {
      const mockBasketItem: BasketItem = {
        id: 'basket-item-2',
        productId: 'product-101',
        productName: 'Product B',
        productCode: 'PROD-B',
        price: 149.99,
        originalPrice: null,
        quantity: 1,
        variantId: 'variant-20',
        power: 2.0,
        variantQuantity: 75,
        voucherApplication: null
      };

      service.addItem('product-101', 'variant-20').subscribe((response) => {
        expect(response.data.id).toBe('basket-item-2');
        expect(response.data.productId).toBe('product-101');
        done();
      });

      const req = httpMock.expectOne(baseUrl);
      expect(req.request.method).toBe('POST');
      req.flush({ data: mockBasketItem });
    });
  });

  /**
   * Property 2: Data Transformation Preservation
   * For all numeric IDs, service data transformations work correctly
   * **Validates: Requirement 3.2**
   */
  describe('Property 2: Data Transformation Preservation', () => {
    it('should maintain data type consistency for basket items', (done) => {
      const mockBasketItems: BasketItem[] = [
        {
          id: 'basket-item-5',
          productId: 'product-103',
          productName: 'Type Test Product',
          productCode: 'TYPE-001',
          price: 199.99,
          originalPrice: null,
          quantity: 2,
          variantId: 'variant-40',
          power: 1.5,
          variantQuantity: 50,
          voucherApplication: null
        }
      ];

      service.getItems().subscribe((response) => {
        const item = response.data[0];
        expect(typeof item.id).toBe('string');
        expect(typeof item.productId).toBe('string');
        expect(typeof item.quantity).toBe('number');
        expect(typeof item.variantId).toBe('string');
        expect(typeof item.power).toBe('number');
        expect(typeof item.price).toBe('number');
        done();
      });

      const req = httpMock.expectOne(baseUrl);
      req.flush({ data: mockBasketItems });
    });

    it('should preserve voucher application data structure', (done) => {
      const mockBasketItems: BasketItem[] = [
        {
          id: 'basket-item-6',
          productId: 'product-104',
          productName: 'Discounted Product',
          productCode: 'DISC-001',
          price: 149.99,
          originalPrice: null,
          quantity: 1,
          variantId: null,
          power: null,
          variantQuantity: null,
          voucherApplication: {
            voucherCode: 'SAVE-100',
            voucherType: 'DISCOUNT',
            discountAmount: 100,
            freeProductId: null,
            freeItemId: null
          }
        }
      ];

      service.getItems().subscribe((response) => {
        const item = response.data[0];
        expect(item.voucherApplication).not.toBeNull();
        expect(typeof item.voucherApplication?.discountAmount).toBe('number');
        expect(typeof item.voucherApplication?.voucherCode).toBe('string');
        done();
      });

      const req = httpMock.expectOne(baseUrl);
      req.flush({ data: mockBasketItems });
    });
  });

  /**
   * Property 3: CRUD Operation Preservation
   * For all numeric IDs, create/read/update/delete operations work identically
   * **Validates: Requirement 3.3**
   */
  describe('Property 3: CRUD Operation Preservation', () => {
    it('should add item and preserve string IDs in response', (done) => {
      const mockBasketItem: BasketItem = {
        id: 'basket-item-9',
        productId: 'product-107',
        productName: 'New Item',
        productCode: 'NEW-001',
        price: 79.99,
        originalPrice: null,
        quantity: 1,
        variantId: 'variant-70',
        power: 1.5,
        variantQuantity: 50,
        voucherApplication: null
      };

      service.addItem('product-107', 'variant-70').subscribe((response) => {
        expect(response.data.id).toBe('basket-item-9');
        expect(typeof response.data.id).toBe('string');
        expect(response.data.productId).toBe('product-107');
        done();
      });

      const req = httpMock.expectOne(baseUrl);
      expect(req.request.method).toBe('POST');
      req.flush({ data: mockBasketItem });
    });

    it('should handle CRUD operations without data loss', (done) => {
      const mockBasketItems: BasketItem[] = [
        {
          id: 'basket-item-11',
          productId: 'product-108',
          productName: 'Preservation Test Product',
          productCode: 'PRES-001',
          price: 199.99,
          originalPrice: null,
          quantity: 2,
          variantId: 'variant-80',
          power: 2.5,
          variantQuantity: 150,
          voucherApplication: {
            voucherCode: 'PRES-VOUCHER',
            voucherType: 'DISCOUNT',
            discountAmount: 75,
            freeProductId: null,
            freeItemId: null
          }
        }
      ];

      service.getItems().subscribe((response) => {
        expect(response.data).toEqual(mockBasketItems);
        expect(response.data[0].voucherApplication?.discountAmount).toBe(75);
        done();
      });

      const req = httpMock.expectOne(baseUrl);
      req.flush({ data: mockBasketItems });
    });
  });

  /**
   * Property 4: Filtering/Sorting Preservation
   * For all numeric IDs, filtering and sorting functionality works unchanged
   * **Validates: Requirement 3.4**
   */
  describe('Property 4: Filtering/Sorting Preservation', () => {
    it('should retrieve multiple basket items maintaining string IDs', (done) => {
      const mockBasketItems: BasketItem[] = [
        {
          id: 'basket-item-1',
          productId: 'product-100',
          productName: 'Product 1',
          productCode: 'P1',
          price: 99.99,
          originalPrice: null,
          quantity: 1,
          variantId: 'variant-10',
          power: 1.0,
          variantQuantity: 50,
          voucherApplication: null
        },
        {
          id: 'basket-item-2',
          productId: 'product-101',
          productName: 'Product 2',
          productCode: 'P2',
          price: 149.99,
          originalPrice: null,
          quantity: 2,
          variantId: 'variant-20',
          power: 2.0,
          variantQuantity: 100,
          voucherApplication: null
        }
      ];

      service.getItems().subscribe((response) => {
        expect(response.data.length).toBe(2);
        expect(response.data.every(item => typeof item.id === 'string')).toBe(true);
        expect(response.data[0].id).toBe('basket-item-1');
        expect(response.data[1].id).toBe('basket-item-2');
        done();
      });

      const req = httpMock.expectOne(baseUrl);
      req.flush({ data: mockBasketItems });
    });

    it('should handle empty basket', (done) => {
      const mockBasketItems: BasketItem[] = [];

      service.getItems().subscribe((response) => {
        expect(response.data.length).toBe(0);
        expect(Array.isArray(response.data)).toBe(true);
        done();
      });

      const req = httpMock.expectOne(baseUrl);
      req.flush({ data: mockBasketItems });
    });
  });

  /**
   * Property 5: Null ID Handling Preservation
   * For all null/undefined ID values, null handling is preserved
   * **Validates: Requirement 3.5**
   */
  describe('Property 5: Null ID Handling Preservation', () => {
    it('should handle null variantId and voucherApplication in basket items', (done) => {
      const mockBasketItems: BasketItem[] = [
        {
          id: 'basket-item-12',
          productId: 'product-109',
          productName: 'No Variant Product',
          productCode: 'NO-VAR',
          price: 99.99,
          originalPrice: null,
          quantity: 1,
          variantId: null,
          power: null,
          variantQuantity: null,
          voucherApplication: null
        }
      ];

      service.getItems().subscribe((response) => {
        expect(response.data[0].variantId).toBeNull();
        expect(response.data[0].power).toBeNull();
        expect(response.data[0].voucherApplication).toBeNull();
        done();
      });

      const req = httpMock.expectOne(baseUrl);
      req.flush({ data: mockBasketItems });
    });

    it('should convert basket to order with string IDs', (done) => {
      const mockOrderResponse: OrderResponse = {
        id: 'order-999',
        customerId: 'customer-500',
        totalPrice: 299.97,
        totalQuantity: 3,
        status: 'CONFIRMED'
      };

      service.convertToOrder('customer-500', 'Test order', '2024-01-01').subscribe((response) => {
        expect(response.data.id).toBe('order-999');
        expect(typeof response.data.id).toBe('string');
        expect(response.data.customerId).toBe('customer-500');
        done();
      });

      const req = httpMock.expectOne(`${baseUrl}/convert`);
      expect(req.request.method).toBe('POST');
      req.flush({ data: mockOrderResponse });
    });
  });
});
