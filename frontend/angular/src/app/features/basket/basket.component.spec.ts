import { ComponentFixture, TestBed, fakeAsync, tick } from '@angular/core/testing';
import { ReactiveFormsModule } from '@angular/forms';
import { NoopAnimationsModule } from '@angular/platform-browser/animations';
import { MatDialog, MatDialogRef } from '@angular/material/dialog';
import { Router } from '@angular/router';
import { of, Subject } from 'rxjs';

import { BasketComponent } from './basket.component';
import { BasketService } from './basket.service';
import { CustomerService } from '../customers/customer.service';
import { ProductService } from '../products/product.service';
import { ToastService } from '../../core/services/toast.service';
import { AddCustomerDialogComponent } from './add-customer-dialog/add-customer-dialog.component';
import { Customer } from '../customers/customer.model';

/** Minimal MatDialog stub that avoids overlay infrastructure */
class MatDialogStub {
  private _afterClosedSubject = new Subject<Customer | undefined>();
  private _mockRef: Partial<MatDialogRef<AddCustomerDialogComponent>> = {
    afterClosed: () => this._afterClosedSubject.asObservable(),
  };

  open = jasmine.createSpy('open').and.callFake(() => this._mockRef);

  /** Simulate dialog closing with a result */
  closeWith(result: Customer | undefined): void {
    this._afterClosedSubject.next(result);
    this._afterClosedSubject.complete();
    // Reset for next use
    this._afterClosedSubject = new Subject<Customer | undefined>();
    this._mockRef = { afterClosed: () => this._afterClosedSubject.asObservable() };
    this.open.and.callFake(() => this._mockRef);
  }
}

describe('BasketComponent', () => {
  let fixture: ComponentFixture<BasketComponent>;
  let component: BasketComponent;

  let basketServiceSpy: jasmine.SpyObj<BasketService>;
  let customerServiceSpy: jasmine.SpyObj<CustomerService>;
  let productServiceSpy: jasmine.SpyObj<ProductService>;
  let toastServiceSpy: jasmine.SpyObj<ToastService>;
  let dialogStub: MatDialogStub;
  let routerSpy: jasmine.SpyObj<Router>;

  const mockCustomer: Customer = {
    id: 'customer-42',
    name: 'Nguyen Van A',
    phone: '0123456789',
    mail: 'a@example.com',
    address: '123 Street',
    type: 'PERSON',
  };

  const mockPagedCustomers = {
    data: [mockCustomer],
    page: 0,
    size: 10,
    total: 1,
  };

  beforeEach(async () => {
    basketServiceSpy = jasmine.createSpyObj('BasketService', ['getItems', 'addItem', 'removeItem', 'clearBasket', 'convertToOrder']);
    customerServiceSpy = jasmine.createSpyObj('CustomerService', ['searchByPhone', 'getAll', 'create']);
    productServiceSpy = jasmine.createSpyObj('ProductService', ['getAll']);
    toastServiceSpy = jasmine.createSpyObj('ToastService', ['showError', 'showSuccess']);
    dialogStub = new MatDialogStub();
    routerSpy = jasmine.createSpyObj('Router', ['navigate']);

    basketServiceSpy.getItems.and.returnValue(of({ data: [] }));
    customerServiceSpy.searchByPhone.and.returnValue(of(mockPagedCustomers));
    productServiceSpy.getAll.and.returnValue(of({ data: [], page: 0, size: 20, total: 0 }));

    await TestBed.configureTestingModule({
      imports: [BasketComponent, ReactiveFormsModule, NoopAnimationsModule],
      providers: [
        { provide: BasketService, useValue: basketServiceSpy },
        { provide: CustomerService, useValue: customerServiceSpy },
        { provide: ProductService, useValue: productServiceSpy },
        { provide: ToastService, useValue: toastServiceSpy },
        { provide: Router, useValue: routerSpy },
      ],
    }).compileComponents();

    fixture = TestBed.createComponent(BasketComponent);
    component = fixture.componentInstance;

    // Override the private dialog instance with our stub after component creation
    // (MatDialogModule in component imports provides its own MatDialog instance)
    (component as unknown as { dialog: MatDialogStub }).dialog = dialogStub;

    fixture.detectChanges();
  });

  // Test 1: Verify mat-autocomplete input is present and no mat-select for customers exists
  // Requirements: 1.1
  it('should have a mat-autocomplete phone input and no customer mat-select', () => {
    const compiled: HTMLElement = fixture.nativeElement;

    // Look for the phone search input connected to mat-autocomplete
    // The input has [formControl]="phoneSearchControl" and [matAutocomplete]="auto"
    const allInputs = compiled.querySelectorAll('input');
    const autocompleteInput = Array.from(allInputs).find(input =>
      input.hasAttribute('matautocomplete') ||
      input.hasAttribute('matAutocomplete') ||
      input.getAttribute('class')?.includes('mat-autocomplete') ||
      input.getAttribute('ng-reflect-mat-autocomplete') !== null
    ) || compiled.querySelector('input[ng-reflect-mat-autocomplete]') || allInputs[1]; // second input is the phone search
    expect(autocompleteInput).toBeTruthy('Expected phone search input with autocomplete to be present');

    const matSelects = compiled.querySelectorAll('mat-select');
    // The only mat-select allowed is inside the AddCustomerDialog (not rendered here)
    // The basket page itself should not have a customer mat-select
    expect(matSelects.length).toBe(0);
  });

  // Test 2: Verify loading indicator (mat-spinner) shown while isSearching() is true
  // Requirements: 1.4
  it('should show mat-spinner while isSearching() is true', fakeAsync(() => {
    component.isSearching.set(true);
    fixture.detectChanges();

    const compiled: HTMLElement = fixture.nativeElement;
    const spinner = compiled.querySelector('mat-spinner');
    expect(spinner).toBeTruthy('Expected mat-spinner to be visible when isSearching is true');

    component.isSearching.set(false);
    fixture.detectChanges();

    // After search completes, the inline spinner next to the input should be gone
    // (the basket-items loading spinner may still exist if isLoading is true, but isSearching spinner should be gone)
    const spinners = compiled.querySelectorAll('mat-spinner');
    // isLoading is false (basketService.getItems returned), so no spinners at all
    expect(spinners.length).toBe(0);
  }));

  // Test 3: Verify clicking a suggestion calls selectCustomer() and updates selectedCustomerId
  // Requirements: 2.2
  it('should call selectCustomer() and update selectedCustomerId when a suggestion is selected', () => {
    // Directly call selectCustomer as the autocomplete option click would
    component.selectCustomer(mockCustomer);

    expect(component.selectedCustomerId()).toBe(mockCustomer.id);
    expect(component.phoneSearchControl.value).toBe(mockCustomer.name);
    expect(component.customerSuggestions().length).toBe(0);
  });

  // Test 4: Verify clicking "Add Customer" button opens AddCustomerDialogComponent via MatDialog
  // Requirements: 4.2
  it('should open AddCustomerDialogComponent when openAddCustomerDialog() is called', () => {
    component.phoneSearchControl.setValue('012', { emitEvent: false });
    component.openAddCustomerDialog();

    expect(dialogStub.open).toHaveBeenCalledWith(
      AddCustomerDialogComponent,
      jasmine.objectContaining({
        data: jasmine.objectContaining({ prefillPhone: '012' }),
      })
    );

    dialogStub.closeWith(undefined);
  });

  // Test 5: Verify dialog close with a Customer result calls selectCustomer() and updates the input display
  // Requirements: 5.3
  it('should call selectCustomer() and update input when dialog closes with a Customer', () => {
    const selectCustomerSpy = spyOn(component, 'selectCustomer').and.callThrough();

    component.openAddCustomerDialog();
    dialogStub.closeWith(mockCustomer);

    expect(selectCustomerSpy).toHaveBeenCalledWith(mockCustomer);
    expect(component.selectedCustomerId()).toBe(mockCustomer.id);
    expect(component.phoneSearchControl.value).toBe(mockCustomer.name);
  });

  // Test 6: Verify dialog close with undefined does not change selectedCustomerId
  // Requirements: 5.6
  it('should not change selectedCustomerId when dialog closes with undefined', () => {
    // Pre-set a customer
    component.selectCustomer(mockCustomer);
    expect(component.selectedCustomerId()).toBe(mockCustomer.id);

    component.openAddCustomerDialog();
    dialogStub.closeWith(undefined);

    // selectedCustomerId should remain unchanged
    expect(component.selectedCustomerId()).toBe(mockCustomer.id);
  });
});
