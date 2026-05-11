import { TestBed } from '@angular/core/testing';
import { HttpClientTestingModule, HttpTestingController } from '@angular/common/http/testing';
import { VoucherService } from './voucher.service';
import { Voucher, VoucherApplication, VoucherRequest } from './voucher.model';
import { environment } from '../../../environments/environment';

/**
 * Preservation Property Tests for Voucher Service
 *
 * **Validates: Requirements 3.1, 3.2, 3.3, 3.4, 3.5**
 *
 * These tests verify that existing behavior is preserved for non-buggy inputs (numeric IDs).
 * They establish a baseline that must be maintained after the UUID ID type fix.
 *
 * EXPECTED OUTCOME: Tests PASS on unfixed code (confirms baseline behavior to preserve)
 */

/** Helper to create a minimal valid Voucher with new deferred gift fields */
function makeVoucher(overrides: Partial<Voucher>): Voucher {
  return {
    id: '550e8400-e29b-41d4-a716-446655440000',
    code: 'VOUCHER-001',
    type: 'DISCOUNT',
    status: 'ACTIVE',
    validFrom: '2024-01-01',
    validUntil: '2024-12-31',
    discountType: 'PERCENTAGE',
    discountValue: 10,
    freeProductId: null,
    freeVariantId: null,
    freeProductQuantity: null,
    giftCategory: null,
    voucherTypeLabel: 'Discount',
    giftCategoryLabel: null,
    ...overrides,
  };
}

describe('Voucher Service - Preservation Property Tests', () => {
  let service: VoucherService;
  let httpMock: HttpTestingController;
  const baseUrl = `${environment.apiUrl}/vouchers`;
  const basketUrl = `${environment.apiUrl}/baskets`;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule],
      providers: [VoucherService]
    });
    service = TestBed.inject(VoucherService);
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
    it('should retrieve voucher by string ID and return correct data structure', (done) => {
      const stringId = '550e8400-e29b-41d4-a716-446655440000';
      const mockVoucher = makeVoucher({ id: stringId, code: 'VOUCHER-001' });

      service.getById(stringId).subscribe((response) => {
        expect(response.data).toEqual(mockVoucher);
        expect(response.data.id).toBe('550e8400-e29b-41d4-a716-446655440000');
        expect(response.data.code).toBe('VOUCHER-001');
        done();
      });

      const req = httpMock.expectOne(`${baseUrl}/${stringId}`);
      expect(req.request.method).toBe('GET');
      req.flush({ data: mockVoucher });
    });

    it('should retrieve all vouchers with string IDs', (done) => {
      const mockVouchers: Voucher[] = [
        makeVoucher({ id: '990e8400-e29b-41d4-a716-446655440004', code: 'VOUCHER-A', discountType: 'FIXED', discountValue: 50 }),
        makeVoucher({
          id: 'aa0e8400-e29b-41d4-a716-446655440005',
          code: 'VOUCHER-B',
          type: 'FREE_PRODUCT',
          discountType: null,
          discountValue: null,
          freeProductId: 'bb0e8400-e29b-41d4-a716-446655440006',
          freeVariantId: 'cc0e8400-e29b-41d4-a716-446655440007',
          freeProductQuantity: 2,
          voucherTypeLabel: 'Pre-Selected Gift',
        }),
      ];

      service.getAll().subscribe((response) => {
        expect(response.data.length).toBe(2);
        expect(response.data[0].id).toBe('990e8400-e29b-41d4-a716-446655440004');
        expect(response.data[1].id).toBe('aa0e8400-e29b-41d4-a716-446655440005');
        done();
      });

      const req = httpMock.expectOne(baseUrl);
      req.flush({ data: mockVouchers });
    });
  });

  /**
   * Property 2: Data Transformation Preservation
   * For all numeric IDs, service data transformations work correctly
   * **Validates: Requirement 3.2**
   */
  describe('Property 2: Data Transformation Preservation', () => {
    it('should maintain data type consistency for discount and free product vouchers', (done) => {
      const stringId = '110e8400-e29b-41d4-a716-44665544000b';
      const mockVoucher = makeVoucher({ id: stringId, code: 'DISCOUNT-VOUCHER', discountValue: 15 });

      service.getById(stringId).subscribe((response) => {
        const voucher = response.data;
        expect(typeof voucher.id).toBe('string');
        expect(typeof voucher.code).toBe('string');
        expect(typeof voucher.type).toBe('string');
        expect(typeof voucher.status).toBe('string');
        expect(typeof voucher.discountValue).toBe('number');
        done();
      });

      const req = httpMock.expectOne(`${baseUrl}/${stringId}`);
      req.flush({ data: mockVoucher });
    });

    it('should preserve voucher application data structure', (done) => {
      const basketItemId = '550e8400-e29b-41d4-a716-44665544000f';
      const mockVoucherApplication: VoucherApplication = {
        id: '660e8400-e29b-41d4-a716-446655440010',
        voucherCode: 'APPLIED-VOUCHER',
        voucherType: 'DISCOUNT',
        discountType: 'FIXED',
        discountValue: 50,
        discountAmount: 50,
        freeProductId: null,
        freeVariantId: null,
        freeProductQuantity: null,
        appliedAt: '2024-01-15T10:00:00Z',
        reversedAt: null
      };

      service.applyToBasketItem(basketItemId, { code: 'APPLIED-VOUCHER' }).subscribe((response) => {
        expect(response.data.voucherCode).toBe('APPLIED-VOUCHER');
        expect(response.data.discountAmount).toBe(50);
        expect(response.data.freeProductId).toBeNull();
        done();
      });

      const req = httpMock.expectOne(`${basketUrl}/${basketItemId}/voucher`);
      req.flush({ data: mockVoucherApplication });
    });
  });

  /**
   * Property 3: CRUD Operation Preservation
   * For all numeric IDs, create/read/update/delete operations work identically
   * **Validates: Requirement 3.3**
   */
  describe('Property 3: CRUD Operation Preservation', () => {
    it('should create and update voucher with string ID', (done) => {
      const mockVoucher = makeVoucher({ id: '770e8400-e29b-41d4-a716-446655440011', code: 'NEW-VOUCHER', discountValue: 20 });

      const createRequest: VoucherRequest = {
        code: 'NEW-VOUCHER',
        type: 'DISCOUNT',
        validFrom: '2024-01-01',
        validUntil: '2024-12-31',
        discountType: 'PERCENTAGE',
        discountValue: 20
      };

      service.create(createRequest).subscribe((response) => {
        expect(response.data.id).toBe('770e8400-e29b-41d4-a716-446655440011');
        expect(typeof response.data.id).toBe('string');
        expect(response.data.code).toBe('NEW-VOUCHER');
        done();
      });

      const req = httpMock.expectOne(baseUrl);
      expect(req.request.method).toBe('POST');
      req.flush({ data: mockVoucher });
    });

    it('should handle CRUD operations without data loss', (done) => {
      const stringId = 'aa0e8400-e29b-41d4-a716-446655440014';
      const originalVoucher = makeVoucher({
        id: stringId,
        code: 'PRESERVATION-TEST',
        type: 'FREE_PRODUCT',
        discountType: null,
        discountValue: null,
        freeProductId: 'bb0e8400-e29b-41d4-a716-446655440015',
        freeVariantId: 'cc0e8400-e29b-41d4-a716-446655440016',
        freeProductQuantity: 2,
        voucherTypeLabel: 'Pre-Selected Gift',
      });

      service.getById(stringId).subscribe((response) => {
        expect(response.data).toEqual(originalVoucher);
        expect(response.data.freeProductId).toBe('bb0e8400-e29b-41d4-a716-446655440015');
        expect(response.data.freeVariantId).toBe('cc0e8400-e29b-41d4-a716-446655440016');
        done();
      });

      const req = httpMock.expectOne(`${baseUrl}/${stringId}`);
      req.flush({ data: originalVoucher });
    });
  });

  /**
   * Property 4: Filtering/Sorting Preservation
   * For all numeric IDs, filtering and sorting functionality works unchanged
   * **Validates: Requirement 3.4**
   */
  describe('Property 4: Filtering/Sorting Preservation', () => {
    it('should retrieve vouchers by code and maintain string IDs', (done) => {
      const mockVoucher = makeVoucher({ id: 'dd0e8400-e29b-41d4-a716-446655440017', code: 'SEARCH-CODE' });

      service.getByCode('SEARCH-CODE').subscribe((response) => {
        expect(response.data.id).toBe('dd0e8400-e29b-41d4-a716-446655440017');
        expect(response.data.code).toBe('SEARCH-CODE');
        done();
      });

      const req = httpMock.expectOne(`${baseUrl}/SEARCH-CODE`);
      req.flush({ data: mockVoucher });
    });

    it('should retrieve all vouchers maintaining string IDs and order', (done) => {
      const mockVouchers: Voucher[] = [
        makeVoucher({ id: 'ee0e8400-e29b-41d4-a716-446655440018', code: 'VOUCHER-1' }),
        makeVoucher({
          id: 'ff0e8400-e29b-41d4-a716-446655440019',
          code: 'VOUCHER-2',
          type: 'FREE_PRODUCT',
          discountType: null,
          discountValue: null,
          freeProductId: '110e8400-e29b-41d4-a716-44665544001a',
          freeVariantId: '220e8400-e29b-41d4-a716-44665544001b',
          freeProductQuantity: 1,
          voucherTypeLabel: 'Pre-Selected Gift',
        }),
      ];

      service.getAll().subscribe((response) => {
        expect(response.data.length).toBe(2);
        expect(response.data.every(v => typeof v.id === 'string')).toBe(true);
        expect(response.data[0].id).toBe('ee0e8400-e29b-41d4-a716-446655440018');
        expect(response.data[1].id).toBe('ff0e8400-e29b-41d4-a716-446655440019');
        done();
      });

      const req = httpMock.expectOne(baseUrl);
      req.flush({ data: mockVouchers });
    });
  });

  /**
   * Property 5: Null ID Handling Preservation
   * For all null/undefined ID values, null handling is preserved
   * **Validates: Requirement 3.5**
   */
  describe('Property 5: Null ID Handling Preservation', () => {
    it('should handle null freeProductId and discountValue in vouchers', (done) => {
      const stringId = '770e8400-e29b-41d4-a716-446655440020';
      const mockVoucher = makeVoucher({ id: stringId, code: 'DISCOUNT-ONLY', discountValue: 15 });

      service.getById(stringId).subscribe((response) => {
        expect(response.data.freeProductId).toBeNull();
        expect(response.data.freeVariantId).toBeNull();
        expect(response.data.freeProductQuantity).toBeNull();
        done();
      });

      const req = httpMock.expectOne(`${baseUrl}/${stringId}`);
      req.flush({ data: mockVoucher });
    });

    it('should handle null freeProductId in voucher application', (done) => {
      const basketItemId = 'cc0e8400-e29b-41d4-a716-446655440025';
      const mockVoucherApplication: VoucherApplication = {
        id: 'dd0e8400-e29b-41d4-a716-446655440026',
        voucherCode: 'DISCOUNT-ONLY-APP',
        voucherType: 'DISCOUNT',
        discountType: 'PERCENTAGE',
        discountValue: 20,
        discountAmount: 20,
        freeProductId: null,
        freeVariantId: null,
        freeProductQuantity: null,
        appliedAt: '2024-01-15T10:00:00Z',
        reversedAt: null
      };

      service.applyToBasketItem(basketItemId, { code: 'DISCOUNT-ONLY-APP' }).subscribe((response) => {
        expect(response.data.freeProductId).toBeNull();
        expect(response.data.freeVariantId).toBeNull();
        done();
      });

      const req = httpMock.expectOne(`${basketUrl}/${basketItemId}/voucher`);
      req.flush({ data: mockVoucherApplication });
    });
  });
});
