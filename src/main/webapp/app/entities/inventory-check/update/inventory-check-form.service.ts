import { Injectable } from '@angular/core';
import { FormControl, FormGroup, Validators } from '@angular/forms';

import { IInventoryCheck, NewInventoryCheck } from '../inventory-check.model';

/**
 * A partial Type with required key is used as form input.
 */
type PartialWithRequiredKeyOf<T extends { id: unknown }> = Partial<Omit<T, 'id'>> & { id: T['id'] };

/**
 * Type for createFormGroup and resetForm argument.
 * It accepts IInventoryCheck for edit and NewInventoryCheckFormGroupInput for create.
 */
type InventoryCheckFormGroupInput = IInventoryCheck | PartialWithRequiredKeyOf<NewInventoryCheck>;

type InventoryCheckFormDefaults = Pick<NewInventoryCheck, 'id'>;

type InventoryCheckFormGroupContent = {
  id: FormControl<IInventoryCheck['id'] | NewInventoryCheck['id']>;
  checkDate: FormControl<IInventoryCheck['checkDate']>;
  result: FormControl<IInventoryCheck['result']>;
  note: FormControl<IInventoryCheck['note']>;
  asset: FormControl<IInventoryCheck['asset']>;
  department: FormControl<IInventoryCheck['department']>;
  checkedBy: FormControl<IInventoryCheck['checkedBy']>;
};

export type InventoryCheckFormGroup = FormGroup<InventoryCheckFormGroupContent>;

@Injectable({ providedIn: 'root' })
export class InventoryCheckFormService {
  createInventoryCheckFormGroup(inventoryCheck: InventoryCheckFormGroupInput = { id: null }): InventoryCheckFormGroup {
    const inventoryCheckRawValue = {
      ...this.getFormDefaults(),
      ...inventoryCheck,
    };
    return new FormGroup<InventoryCheckFormGroupContent>({
      id: new FormControl(
        { value: inventoryCheckRawValue.id, disabled: true },
        {
          nonNullable: true,
          validators: [Validators.required],
        },
      ),
      checkDate: new FormControl(inventoryCheckRawValue.checkDate, {
        validators: [Validators.required],
      }),
      result: new FormControl(inventoryCheckRawValue.result, {
        validators: [Validators.required],
      }),
      note: new FormControl(inventoryCheckRawValue.note),
      asset: new FormControl(inventoryCheckRawValue.asset, {
        validators: [Validators.required],
      }),
      department: new FormControl(inventoryCheckRawValue.department, {
        validators: [Validators.required],
      }),
      checkedBy: new FormControl(inventoryCheckRawValue.checkedBy, {
        validators: [Validators.required],
      }),
    });
  }

  getInventoryCheck(form: InventoryCheckFormGroup): IInventoryCheck | NewInventoryCheck {
    return form.getRawValue() as IInventoryCheck | NewInventoryCheck;
  }

  resetForm(form: InventoryCheckFormGroup, inventoryCheck: InventoryCheckFormGroupInput): void {
    const inventoryCheckRawValue = { ...this.getFormDefaults(), ...inventoryCheck };
    form.reset(
      {
        ...inventoryCheckRawValue,
        id: { value: inventoryCheckRawValue.id, disabled: true },
      } as any /* cast to workaround https://github.com/angular/angular/issues/46458 */,
    );
  }

  private getFormDefaults(): InventoryCheckFormDefaults {
    return {
      id: null,
    };
  }
}
