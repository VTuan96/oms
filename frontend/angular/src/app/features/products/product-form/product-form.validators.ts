import { AbstractControl, ValidationErrors, ValidatorFn } from '@angular/forms';

export function minLengthArray(min: number): ValidatorFn {
  return (control: AbstractControl): ValidationErrors | null => {
    if (!control.value || control.value.length < min) {
      return { minLengthArray: { requiredLength: min, actualLength: control.value?.length ?? 0 } };
    }
    return null;
  };
}

export function noDuplicatePowers(): ValidatorFn {
  return (control: AbstractControl): ValidationErrors | null => {
    const groups = control.value as Array<{ power: number | null }>;
    if (!groups || groups.length === 0) return null;

    const powers = groups.map(g => g.power).filter(p => p !== null && p !== undefined);
    const unique = new Set(powers);
    if (unique.size !== powers.length) {
      return { duplicatePowers: true };
    }
    return null;
  };
}
