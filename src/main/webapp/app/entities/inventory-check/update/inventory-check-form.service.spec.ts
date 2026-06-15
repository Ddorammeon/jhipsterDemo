import { TestBed } from '@angular/core/testing';

import { sampleWithNewData, sampleWithRequiredData } from '../inventory-check.test-samples';

import { InventoryCheckFormService } from './inventory-check-form.service';

describe('InventoryCheck Form Service', () => {
  let service: InventoryCheckFormService;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(InventoryCheckFormService);
  });

  describe('Service methods', () => {
    describe('createInventoryCheckFormGroup', () => {
      it('should create a new form with FormControl', () => {
        const formGroup = service.createInventoryCheckFormGroup();

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            checkDate: expect.any(Object),
            result: expect.any(Object),
            note: expect.any(Object),
            asset: expect.any(Object),
            department: expect.any(Object),
            checkedBy: expect.any(Object),
          }),
        );
      });

      it('passing IInventoryCheck should create a new form with FormGroup', () => {
        const formGroup = service.createInventoryCheckFormGroup(sampleWithRequiredData);

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            checkDate: expect.any(Object),
            result: expect.any(Object),
            note: expect.any(Object),
            asset: expect.any(Object),
            department: expect.any(Object),
            checkedBy: expect.any(Object),
          }),
        );
      });
    });

    describe('getInventoryCheck', () => {
      it('should return NewInventoryCheck for default InventoryCheck initial value', () => {
        const formGroup = service.createInventoryCheckFormGroup(sampleWithNewData);

        const inventoryCheck = service.getInventoryCheck(formGroup) as any;

        expect(inventoryCheck).toMatchObject(sampleWithNewData);
      });

      it('should return NewInventoryCheck for empty InventoryCheck initial value', () => {
        const formGroup = service.createInventoryCheckFormGroup();

        const inventoryCheck = service.getInventoryCheck(formGroup) as any;

        expect(inventoryCheck).toMatchObject({});
      });

      it('should return IInventoryCheck', () => {
        const formGroup = service.createInventoryCheckFormGroup(sampleWithRequiredData);

        const inventoryCheck = service.getInventoryCheck(formGroup) as any;

        expect(inventoryCheck).toMatchObject(sampleWithRequiredData);
      });
    });

    describe('resetForm', () => {
      it('passing IInventoryCheck should not enable id FormControl', () => {
        const formGroup = service.createInventoryCheckFormGroup();
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, sampleWithRequiredData);

        expect(formGroup.controls.id.disabled).toBe(true);
      });

      it('passing NewInventoryCheck should disable id FormControl', () => {
        const formGroup = service.createInventoryCheckFormGroup(sampleWithRequiredData);
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, { id: null });

        expect(formGroup.controls.id.disabled).toBe(true);
      });
    });
  });
});
