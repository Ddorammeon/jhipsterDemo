import { TestBed } from '@angular/core/testing';

import { sampleWithNewData, sampleWithRequiredData } from '../transfer-record.test-samples';

import { TransferRecordFormService } from './transfer-record-form.service';

describe('TransferRecord Form Service', () => {
  let service: TransferRecordFormService;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(TransferRecordFormService);
  });

  describe('Service methods', () => {
    describe('createTransferRecordFormGroup', () => {
      it('should create a new form with FormControl', () => {
        const formGroup = service.createTransferRecordFormGroup();

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            transferDate: expect.any(Object),
            note: expect.any(Object),
            asset: expect.any(Object),
            fromDepartment: expect.any(Object),
            toDepartment: expect.any(Object),
            handledBy: expect.any(Object),
          }),
        );
      });

      it('passing ITransferRecord should create a new form with FormGroup', () => {
        const formGroup = service.createTransferRecordFormGroup(sampleWithRequiredData);

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            transferDate: expect.any(Object),
            note: expect.any(Object),
            asset: expect.any(Object),
            fromDepartment: expect.any(Object),
            toDepartment: expect.any(Object),
            handledBy: expect.any(Object),
          }),
        );
      });
    });

    describe('getTransferRecord', () => {
      it('should return NewTransferRecord for default TransferRecord initial value', () => {
        const formGroup = service.createTransferRecordFormGroup(sampleWithNewData);

        const transferRecord = service.getTransferRecord(formGroup) as any;

        expect(transferRecord).toMatchObject(sampleWithNewData);
      });

      it('should return NewTransferRecord for empty TransferRecord initial value', () => {
        const formGroup = service.createTransferRecordFormGroup();

        const transferRecord = service.getTransferRecord(formGroup) as any;

        expect(transferRecord).toMatchObject({});
      });

      it('should return ITransferRecord', () => {
        const formGroup = service.createTransferRecordFormGroup(sampleWithRequiredData);

        const transferRecord = service.getTransferRecord(formGroup) as any;

        expect(transferRecord).toMatchObject(sampleWithRequiredData);
      });
    });

    describe('resetForm', () => {
      it('passing ITransferRecord should not enable id FormControl', () => {
        const formGroup = service.createTransferRecordFormGroup();
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, sampleWithRequiredData);

        expect(formGroup.controls.id.disabled).toBe(true);
      });

      it('passing NewTransferRecord should disable id FormControl', () => {
        const formGroup = service.createTransferRecordFormGroup(sampleWithRequiredData);
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, { id: null });

        expect(formGroup.controls.id.disabled).toBe(true);
      });
    });
  });
});
