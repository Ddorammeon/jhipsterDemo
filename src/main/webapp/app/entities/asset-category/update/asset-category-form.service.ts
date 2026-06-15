import { Injectable } from '@angular/core';
import { FormControl, FormGroup, Validators } from '@angular/forms';

import { IAssetCategory, NewAssetCategory } from '../asset-category.model';

/**
 * A partial Type with required key is used as form input.
 */
type PartialWithRequiredKeyOf<T extends { id: unknown }> = Partial<Omit<T, 'id'>> & { id: T['id'] };

/**
 * Type for createFormGroup and resetForm argument.
 * It accepts IAssetCategory for edit and NewAssetCategoryFormGroupInput for create.
 */
type AssetCategoryFormGroupInput = IAssetCategory | PartialWithRequiredKeyOf<NewAssetCategory>;

type AssetCategoryFormDefaults = Pick<NewAssetCategory, 'id'>;

type AssetCategoryFormGroupContent = {
  id: FormControl<IAssetCategory['id'] | NewAssetCategory['id']>;
  code: FormControl<IAssetCategory['code']>;
  name: FormControl<IAssetCategory['name']>;
  description: FormControl<IAssetCategory['description']>;
};

export type AssetCategoryFormGroup = FormGroup<AssetCategoryFormGroupContent>;

@Injectable({ providedIn: 'root' })
export class AssetCategoryFormService {
  createAssetCategoryFormGroup(assetCategory: AssetCategoryFormGroupInput = { id: null }): AssetCategoryFormGroup {
    const assetCategoryRawValue = {
      ...this.getFormDefaults(),
      ...assetCategory,
    };
    return new FormGroup<AssetCategoryFormGroupContent>({
      id: new FormControl(
        { value: assetCategoryRawValue.id, disabled: true },
        {
          nonNullable: true,
          validators: [Validators.required],
        },
      ),
      code: new FormControl(assetCategoryRawValue.code, {
        validators: [Validators.required],
      }),
      name: new FormControl(assetCategoryRawValue.name, {
        validators: [Validators.required],
      }),
      description: new FormControl(assetCategoryRawValue.description),
    });
  }

  getAssetCategory(form: AssetCategoryFormGroup): IAssetCategory | NewAssetCategory {
    return form.getRawValue() as IAssetCategory | NewAssetCategory;
  }

  resetForm(form: AssetCategoryFormGroup, assetCategory: AssetCategoryFormGroupInput): void {
    const assetCategoryRawValue = { ...this.getFormDefaults(), ...assetCategory };
    form.reset(
      {
        ...assetCategoryRawValue,
        id: { value: assetCategoryRawValue.id, disabled: true },
      } as any /* cast to workaround https://github.com/angular/angular/issues/46458 */,
    );
  }

  private getFormDefaults(): AssetCategoryFormDefaults {
    return {
      id: null,
    };
  }
}
