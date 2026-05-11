import { ComponentFixture, TestBed, fakeAsync, tick } from '@angular/core/testing';
import { NoopAnimationsModule } from '@angular/platform-browser/animations';
import { MAT_DIALOG_DATA, MatDialogRef } from '@angular/material/dialog';
import { HttpErrorResponse } from '@angular/common/http';
import { of, throwError } from 'rxjs';

import { AddCustomerDialogComponent } from './add-customer-dialog.component';
import { CustomerService } from '../../customers/customer.service';
import { Customer } from '../../customers/customer.model';

describe('AddCustomerDialogComponent', () => {
  let fixture: ComponentFixture<AddCustomerDialogComponent>;
  let component: AddCustomerDialogComponent;
  let customerServiceSpy: jasmine.SpyObj<CustomerService>;
  let dialogRefSpy: jasmine.SpyObj<MatDialogRef<AddCustomerDialogComponent>>;

  const mockCustomer: Customer = {
    id: 'customer-1',
    name: 'Nguyen Van A',
    phone: '0123456789',
    mail: 'a@example.com',
    address: '123 Street',
    type: 'PERSON',
  };

  beforeEach(async () => {
    customerServiceSpy = jasmine.createSpyObj('CustomerService', ['create']);
    dialogRefSpy = jasmine.createSpyObj('MatDialogRef', ['close']);

    await TestBed.configureTestingModule({
      imports: [AddCustomerDialogComponent, NoopAnimationsModule],
      providers: [
        { provide: CustomerService, useValue: customerServiceSpy },
        { provide: MatDialogRef, useValue: dialogRefSpy },
        { provide: MAT_DIALOG_DATA, useValue: { prefillPhone: '0123456789' } },
      ],
    }).compileComponents();

    fixture = TestBed.createComponent(AddCustomerDialogComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  // Test 1: All fields are present in the rendered form
  // Requirements: 5.1
  it('should render all required form fields: name, phone, mail, address, type', () => {
    const compiled: HTMLElement = fixture.nativeElement;

    const nameInput = compiled.querySelector('input[formcontrolname="name"]');
    expect(nameInput).toBeTruthy('Expected name input to be present');

    const phoneInput = compiled.querySelector('input[formcontrolname="phone"]');
    expect(phoneInput).toBeTruthy('Expected phone input to be present');

    const mailInput = compiled.querySelector('input[formcontrolname="mail"]');
    expect(mailInput).toBeTruthy('Expected mail input to be present');

    const addressInput = compiled.querySelector('input[formcontrolname="address"]');
    expect(addressInput).toBeTruthy('Expected address input to be present');

    const typeSelect = compiled.querySelector('mat-select[formcontrolname="type"]');
    expect(typeSelect).toBeTruthy('Expected type select to be present');
  });

  // Test 2: Phone field is pre-filled with data.prefillPhone
  // Requirements: 5.1
  it('should pre-fill the phone field with data.prefillPhone', () => {
    expect(component.form.get('phone')?.value).toBe('0123456789');
  });

  // Test 3: Cancel closes dialog with undefined
  // Requirements: 5.6
  it('should close dialog with undefined when cancel is clicked', () => {
    const compiled: HTMLElement = fixture.nativeElement;
    const cancelButton = compiled.querySelector('button[type="button"]') as HTMLButtonElement;
    expect(cancelButton).toBeTruthy('Expected cancel button to be present');

    cancelButton.click();

    expect(dialogRefSpy.close).toHaveBeenCalledWith(undefined);
  });

  // Test 4: Submit button is disabled when name is blank
  // Requirements: 5.8
  it('should disable submit button when name is blank', () => {
    component.form.get('name')?.setValue('');
    component.form.get('type')?.setValue('PERSON');
    fixture.detectChanges();

    const compiled: HTMLElement = fixture.nativeElement;
    const submitButton = compiled.querySelector('button[type="submit"]') as HTMLButtonElement;
    expect(submitButton).toBeTruthy('Expected submit button to be present');
    expect(submitButton.disabled).toBeTrue();
  });

  // Test 5: Submit button is disabled when type is null
  // Requirements: 5.8
  it('should disable submit button when type is null', () => {
    component.form.get('name')?.setValue('Valid Name');
    component.form.get('type')?.setValue(null);
    fixture.detectChanges();

    const compiled: HTMLElement = fixture.nativeElement;
    const submitButton = compiled.querySelector('button[type="submit"]') as HTMLButtonElement;
    expect(submitButton).toBeTruthy('Expected submit button to be present');
    expect(submitButton.disabled).toBeTrue();
  });

  // Test 6: Successful create closes dialog with the returned Customer
  // Requirements: 5.5
  it('should close dialog with the created Customer on successful submit', fakeAsync(() => {
    customerServiceSpy.create.and.returnValue(of({ data: mockCustomer }));

    component.form.get('name')?.setValue('Nguyen Van A');
    component.form.get('phone')?.setValue('0123456789');
    component.form.get('type')?.setValue('PERSON');
    fixture.detectChanges();

    component.submit();
    tick();

    expect(customerServiceSpy.create).toHaveBeenCalled();
    expect(dialogRefSpy.close).toHaveBeenCalledWith(mockCustomer);
  }));

  // Test 7: API error keeps dialog open and displays error message inline
  // Requirements: 5.5, 5.7
  it('should display inline error and keep dialog open when API returns an error', fakeAsync(() => {
    customerServiceSpy.create.and.returnValue(
      throwError(() => new HttpErrorResponse({ error: { message: 'Email already exists' }, status: 400 }))
    );

    component.form.get('name')?.setValue('Nguyen Van A');
    component.form.get('phone')?.setValue('0123456789');
    component.form.get('type')?.setValue('PERSON');
    fixture.detectChanges();

    component.submit();
    tick();
    fixture.detectChanges();

    expect(dialogRefSpy.close).not.toHaveBeenCalled();
    expect(component.errorMessage()).toBe('Email already exists');

    const compiled: HTMLElement = fixture.nativeElement;
    const errorEl = compiled.querySelector('.error-message');
    expect(errorEl).toBeTruthy('Expected error message element to be present');
    expect(errorEl?.textContent?.trim()).toBe('Email already exists');
  }));
});
