import { TestBed } from '@angular/core/testing';

import { sampleWithNewData, sampleWithRequiredData } from '../country-of-origin.test-samples';

import { CountryOfOriginFormService } from './country-of-origin-form.service';

describe('CountryOfOrigin Form Service', () => {
  let service: CountryOfOriginFormService;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(CountryOfOriginFormService);
  });

  describe('Service methods', () => {
    describe('createCountryOfOriginFormGroup', () => {
      it('should create a new form with FormControl', () => {
        const formGroup = service.createCountryOfOriginFormGroup();

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            code: expect.any(Object),
            name: expect.any(Object),
          }),
        );
      });

      it('passing ICountryOfOrigin should create a new form with FormGroup', () => {
        const formGroup = service.createCountryOfOriginFormGroup(sampleWithRequiredData);

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            code: expect.any(Object),
            name: expect.any(Object),
          }),
        );
      });
    });

    describe('getCountryOfOrigin', () => {
      it('should return NewCountryOfOrigin for default CountryOfOrigin initial value', () => {
        const formGroup = service.createCountryOfOriginFormGroup(sampleWithNewData);

        const countryOfOrigin = service.getCountryOfOrigin(formGroup) as any;

        expect(countryOfOrigin).toMatchObject(sampleWithNewData);
      });

      it('should return NewCountryOfOrigin for empty CountryOfOrigin initial value', () => {
        const formGroup = service.createCountryOfOriginFormGroup();

        const countryOfOrigin = service.getCountryOfOrigin(formGroup) as any;

        expect(countryOfOrigin).toMatchObject({});
      });

      it('should return ICountryOfOrigin', () => {
        const formGroup = service.createCountryOfOriginFormGroup(sampleWithRequiredData);

        const countryOfOrigin = service.getCountryOfOrigin(formGroup) as any;

        expect(countryOfOrigin).toMatchObject(sampleWithRequiredData);
      });
    });

    describe('resetForm', () => {
      it('passing ICountryOfOrigin should not enable id FormControl', () => {
        const formGroup = service.createCountryOfOriginFormGroup();
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, sampleWithRequiredData);

        expect(formGroup.controls.id.disabled).toBe(true);
      });

      it('passing NewCountryOfOrigin should disable id FormControl', () => {
        const formGroup = service.createCountryOfOriginFormGroup(sampleWithRequiredData);
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, { id: null });

        expect(formGroup.controls.id.disabled).toBe(true);
      });
    });
  });
});
