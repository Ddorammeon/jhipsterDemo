import { TestBed } from '@angular/core/testing';

import { sampleWithNewData, sampleWithRequiredData } from '../asset-service-record.test-samples';

import { AssetServiceRecordFormService } from './asset-service-record-form.service';

describe('AssetServiceRecord Form Service', () => {
  let service: AssetServiceRecordFormService;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(AssetServiceRecordFormService);
  });

  describe('Service methods', () => {
    describe('createAssetServiceRecordFormGroup', () => {
      it('should create a new form with FormControl', () => {
        const formGroup = service.createAssetServiceRecordFormGroup();

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            serviceDate: expect.any(Object),
            type: expect.any(Object),
            description: expect.any(Object),
            cost: expect.any(Object),
            nextServiceDate: expect.any(Object),
            warrantyClaim: expect.any(Object),
            asset: expect.any(Object),
            performedBy: expect.any(Object),
          }),
        );
      });

      it('passing IAssetServiceRecord should create a new form with FormGroup', () => {
        const formGroup = service.createAssetServiceRecordFormGroup(sampleWithRequiredData);

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            serviceDate: expect.any(Object),
            type: expect.any(Object),
            description: expect.any(Object),
            cost: expect.any(Object),
            nextServiceDate: expect.any(Object),
            warrantyClaim: expect.any(Object),
            asset: expect.any(Object),
            performedBy: expect.any(Object),
          }),
        );
      });
    });

    describe('getAssetServiceRecord', () => {
      it('should return NewAssetServiceRecord for default AssetServiceRecord initial value', () => {
        const formGroup = service.createAssetServiceRecordFormGroup(sampleWithNewData);

        const assetServiceRecord = service.getAssetServiceRecord(formGroup) as any;

        expect(assetServiceRecord).toMatchObject(sampleWithNewData);
      });

      it('should return NewAssetServiceRecord for empty AssetServiceRecord initial value', () => {
        const formGroup = service.createAssetServiceRecordFormGroup();

        const assetServiceRecord = service.getAssetServiceRecord(formGroup) as any;

        expect(assetServiceRecord).toMatchObject({});
      });

      it('should return IAssetServiceRecord', () => {
        const formGroup = service.createAssetServiceRecordFormGroup(sampleWithRequiredData);

        const assetServiceRecord = service.getAssetServiceRecord(formGroup) as any;

        expect(assetServiceRecord).toMatchObject(sampleWithRequiredData);
      });
    });

    describe('resetForm', () => {
      it('passing IAssetServiceRecord should not enable id FormControl', () => {
        const formGroup = service.createAssetServiceRecordFormGroup();
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, sampleWithRequiredData);

        expect(formGroup.controls.id.disabled).toBe(true);
      });

      it('passing NewAssetServiceRecord should disable id FormControl', () => {
        const formGroup = service.createAssetServiceRecordFormGroup(sampleWithRequiredData);
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, { id: null });

        expect(formGroup.controls.id.disabled).toBe(true);
      });
    });
  });
});
