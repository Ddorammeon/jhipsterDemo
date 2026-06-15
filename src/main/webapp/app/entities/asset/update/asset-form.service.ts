import { Injectable } from '@angular/core';
import { FormControl, FormGroup, Validators } from '@angular/forms';

import { IAsset, NewAsset } from '../asset.model';

/**
 * A partial Type with required key is used as form input.
 */
type PartialWithRequiredKeyOf<T extends { id: unknown }> = Partial<Omit<T, 'id'>> & { id: T['id'] };

/**
 * Type for createFormGroup and resetForm argument.
 * It accepts IAsset for edit and NewAssetFormGroupInput for create.
 */
type AssetFormGroupInput = IAsset | PartialWithRequiredKeyOf<NewAsset>;

type AssetFormDefaults = Pick<NewAsset, 'id'>;

type AssetFormGroupContent = {
  id: FormControl<IAsset['id'] | NewAsset['id']>;
  code: FormControl<IAsset['code']>;
  name: FormControl<IAsset['name']>;
  serialNumber: FormControl<IAsset['serialNumber']>;
  model: FormControl<IAsset['model']>;
  purchaseDate: FormControl<IAsset['purchaseDate']>;
  warrantyUntil: FormControl<IAsset['warrantyUntil']>;
  originalCost: FormControl<IAsset['originalCost']>;
  currentValue: FormControl<IAsset['currentValue']>;
  status: FormControl<IAsset['status']>;
  note: FormControl<IAsset['note']>;
  category: FormControl<IAsset['category']>;
  department: FormControl<IAsset['department']>;
  managingDepartment: FormControl<IAsset['managingDepartment']>;
  location: FormControl<IAsset['location']>;
  supplier: FormControl<IAsset['supplier']>;
  manufacturer: FormControl<IAsset['manufacturer']>;
  countryOfOrigin: FormControl<IAsset['countryOfOrigin']>;
};

export type AssetFormGroup = FormGroup<AssetFormGroupContent>;

@Injectable({ providedIn: 'root' })
export class AssetFormService {
  createAssetFormGroup(asset: AssetFormGroupInput = { id: null }): AssetFormGroup {
    const assetRawValue = {
      ...this.getFormDefaults(),
      ...asset,
    };
    return new FormGroup<AssetFormGroupContent>({
      id: new FormControl(
        { value: assetRawValue.id, disabled: true },
        {
          nonNullable: true,
          validators: [Validators.required],
        },
      ),
      code: new FormControl(assetRawValue.code, {
        validators: [Validators.required],
      }),
      name: new FormControl(assetRawValue.name, {
        validators: [Validators.required],
      }),
      serialNumber: new FormControl(assetRawValue.serialNumber),
      model: new FormControl(assetRawValue.model),
      purchaseDate: new FormControl(assetRawValue.purchaseDate),
      warrantyUntil: new FormControl(assetRawValue.warrantyUntil),
      originalCost: new FormControl(assetRawValue.originalCost, {
        validators: [Validators.required],
      }),
      currentValue: new FormControl(assetRawValue.currentValue),
      status: new FormControl(assetRawValue.status, {
        validators: [Validators.required],
      }),
      note: new FormControl(assetRawValue.note),
      category: new FormControl(assetRawValue.category, {
        validators: [Validators.required],
      }),
      department: new FormControl(assetRawValue.department, {
        validators: [Validators.required],
      }),
      managingDepartment: new FormControl(assetRawValue.managingDepartment, {
        validators: [Validators.required],
      }),
      location: new FormControl(assetRawValue.location),
      supplier: new FormControl(assetRawValue.supplier),
      manufacturer: new FormControl(assetRawValue.manufacturer),
      countryOfOrigin: new FormControl(assetRawValue.countryOfOrigin),
    });
  }

  getAsset(form: AssetFormGroup): IAsset | NewAsset {
    return form.getRawValue() as IAsset | NewAsset;
  }

  resetForm(form: AssetFormGroup, asset: AssetFormGroupInput): void {
    const assetRawValue = { ...this.getFormDefaults(), ...asset };
    form.reset(
      {
        ...assetRawValue,
        id: { value: assetRawValue.id, disabled: true },
      } as any /* cast to workaround https://github.com/angular/angular/issues/46458 */,
    );
  }

  private getFormDefaults(): AssetFormDefaults {
    return {
      id: null,
    };
  }
}
