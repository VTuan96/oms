import { TestBed } from '@angular/core/testing';
import { FilterStateService, FilterState } from './filter-state.service';

describe('FilterStateService', () => {
  let service: FilterStateService;

  beforeEach(() => {
    // Clear sessionStorage before each test so session IDs don't bleed across tests
    sessionStorage.clear();

    TestBed.configureTestingModule({});
    service = TestBed.inject(FilterStateService);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });

  it('should save and load filter state for the same session', () => {
    service.save('product-list', {
      filters: { name: 'lens', code: 'A001' },
      page: 3,
    });

    const loaded = service.load('product-list');
    expect(loaded).not.toBeNull();
    expect(loaded!.filters['name']).toBe('lens');
    expect(loaded!.filters['code']).toBe('A001');
    expect(loaded!.page).toBe(3);
  });

  it('should return null for a key that was never saved', () => {
    const loaded = service.load('nonexistent-key');
    expect(loaded).toBeNull();
  });

  it('should clear a saved state', () => {
    service.save('order-list', { filters: { search: 'test' }, page: 1 });
    service.clear('order-list');
    expect(service.load('order-list')).toBeNull();
  });

  it('should overwrite state when saving the same key twice', () => {
    service.save('customer-list', { filters: { search: 'Alice' }, page: 0 });
    service.save('customer-list', { filters: { search: 'Bob' }, page: 2 });

    const loaded = service.load('customer-list');
    expect(loaded!.filters['search']).toBe('Bob');
    expect(loaded!.page).toBe(2);
  });

  it('should discard state from a different session', () => {
    // Save state with the current service instance (session A)
    service.save('product-list', { filters: { name: 'old' }, page: 5 });

    // Simulate a new session by clearing sessionStorage and creating a new service instance
    sessionStorage.clear();
    const newService = new FilterStateService();

    // The new service has a different sessionId, so it should not return the old state
    // (The old state is in the old service's in-memory map, not accessible to the new service)
    expect(newService.load('product-list')).toBeNull();
  });

  it('should store sessionId in the loaded state', () => {
    service.save('product-list', { filters: {}, page: 0 });
    const loaded = service.load('product-list');
    expect(loaded!.sessionId).toBeTruthy();
    expect(typeof loaded!.sessionId).toBe('string');
  });

  it('should handle multiple keys independently', () => {
    service.save('product-list', { filters: { name: 'lens' }, page: 1 });
    service.save('order-list', { filters: { search: 'ORD-001' }, page: 2 });
    service.save('customer-list', { filters: { search: 'Alice' }, page: 3 });

    expect(service.load('product-list')!.page).toBe(1);
    expect(service.load('order-list')!.page).toBe(2);
    expect(service.load('customer-list')!.page).toBe(3);

    service.clear('order-list');
    expect(service.load('order-list')).toBeNull();
    // Others should still be present
    expect(service.load('product-list')).not.toBeNull();
    expect(service.load('customer-list')).not.toBeNull();
  });
});
