import { Injectable } from '@angular/core';
import { FormControl, FormGroup, Validators } from '@angular/forms';

import { IAssetServiceRecord, NewAssetServiceRecord } from '../asset-service-record.model';

/**
 * A partial Type with required key is used as form input.
 */
type PartialWithRequiredKeyOf<T extends { id: unknown }> = Partial<Omit<T, 'id'>> & { id: T['id'] };

/**
 * Type for createFormGroup and resetForm argument.
 * It accepts IAssetServiceRecord for edit and NewAssetServiceRecordFormGroupInput for create.
 */
type AssetServiceRecordFormGroupInput = IAssetServiceRecord | PartialWithRequiredKeyOf<NewAssetServiceRecord>;

type AssetServiceRecordFormDefaults = Pick<NewAssetServiceRecord, 'id' | 'warrantyClaim'>;

type AssetServiceRecordFormGroupContent = {
  id: FormControl<IAssetServiceRecord['id'] | NewAssetServiceRecord['id']>;
  serviceDate: FormControl<IAssetServiceRecord['serviceDate']>;
  type: FormControl<IAssetServiceRecord['type']>;
  description: FormControl<IAssetServiceRecord['description']>;
  cost: FormControl<IAssetServiceRecord['cost']>;
  nextServiceDate: FormControl<IAssetServiceRecord['nextServiceDate']>;
  warrantyClaim: FormControl<IAssetServiceRecord['warrantyClaim']>;
  asset: FormControl<IAssetServiceRecord['asset']>;
  performedBy: FormControl<IAssetServiceRecord['performedBy']>;
};

export type AssetServiceRecordFormGroup = FormGroup<AssetServiceRecordFormGroupContent>;

@Injectable({ providedIn: 'root' })
export class AssetServiceRecordFormService {
  createAssetServiceRecordFormGroup(assetServiceRecord: AssetServiceRecordFormGroupInput = { id: null }): AssetServiceRecordFormGroup {
    const assetServiceRecordRawValue = {
      ...this.getFormDefaults(),
      ...assetServiceRecord,
    };
    return new FormGroup<AssetServiceRecordFormGroupContent>({
      id: new FormControl(
        { value: assetServiceRecordRawValue.id, disabled: true },
        {
          nonNullable: true,
          validators: [Validators.required],
        },
      ),
      serviceDate: new FormControl(assetServiceRecordRawValue.serviceDate, {
        validators: [Validators.required],
      }),
      type: new FormControl(assetServiceRecordRawValue.type, {
        validators: [Validators.required],
      }),
      description: new FormControl(assetServiceRecordRawValue.description),
      cost: new FormControl(assetServiceRecordRawValue.cost),
      nextServiceDate: new FormControl(assetServiceRecordRawValue.nextServiceDate),
      warrantyClaim: new FormControl(assetServiceRecordRawValue.warrantyClaim),
      asset: new FormControl(assetServiceRecordRawValue.asset, {
        validators: [Validators.required],
      }),
      performedBy: new FormControl(assetServiceRecordRawValue.performedBy, {
        validators: [Validators.required],
      }),
    });
  }

  getAssetServiceRecord(form: AssetServiceRecordFormGroup): IAssetServiceRecord | NewAssetServiceRecord {
    return form.getRawValue() as IAssetServiceRecord | NewAssetServiceRecord;
  }

  resetForm(form: AssetServiceRecordFormGroup, assetServiceRecord: AssetServiceRecordFormGroupInput): void {
    const assetServiceRecordRawValue = { ...this.getFormDefaults(), ...assetServiceRecord };
    form.reset(
      {
        ...assetServiceRecordRawValue,
        id: { value: assetServiceRecordRawValue.id, disabled: true },
      } as any /* cast to workaround https://github.com/angular/angular/issues/46458 */,
    );
  }

  private getFormDefaults(): AssetServiceRecordFormDefaults {
    return {
      id: null,
      warrantyClaim: false,
    };
  }
}
