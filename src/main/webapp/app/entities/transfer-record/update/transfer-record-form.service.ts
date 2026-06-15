import { Injectable } from '@angular/core';
import { FormControl, FormGroup, Validators } from '@angular/forms';

import { ITransferRecord, NewTransferRecord } from '../transfer-record.model';

/**
 * A partial Type with required key is used as form input.
 */
type PartialWithRequiredKeyOf<T extends { id: unknown }> = Partial<Omit<T, 'id'>> & { id: T['id'] };

/**
 * Type for createFormGroup and resetForm argument.
 * It accepts ITransferRecord for edit and NewTransferRecordFormGroupInput for create.
 */
type TransferRecordFormGroupInput = ITransferRecord | PartialWithRequiredKeyOf<NewTransferRecord>;

type TransferRecordFormDefaults = Pick<NewTransferRecord, 'id'>;

type TransferRecordFormGroupContent = {
  id: FormControl<ITransferRecord['id'] | NewTransferRecord['id']>;
  transferDate: FormControl<ITransferRecord['transferDate']>;
  note: FormControl<ITransferRecord['note']>;
  asset: FormControl<ITransferRecord['asset']>;
  fromDepartment: FormControl<ITransferRecord['fromDepartment']>;
  toDepartment: FormControl<ITransferRecord['toDepartment']>;
  handledBy: FormControl<ITransferRecord['handledBy']>;
};

export type TransferRecordFormGroup = FormGroup<TransferRecordFormGroupContent>;

@Injectable({ providedIn: 'root' })
export class TransferRecordFormService {
  createTransferRecordFormGroup(transferRecord: TransferRecordFormGroupInput = { id: null }): TransferRecordFormGroup {
    const transferRecordRawValue = {
      ...this.getFormDefaults(),
      ...transferRecord,
    };
    return new FormGroup<TransferRecordFormGroupContent>({
      id: new FormControl(
        { value: transferRecordRawValue.id, disabled: true },
        {
          nonNullable: true,
          validators: [Validators.required],
        },
      ),
      transferDate: new FormControl(transferRecordRawValue.transferDate, {
        validators: [Validators.required],
      }),
      note: new FormControl(transferRecordRawValue.note),
      asset: new FormControl(transferRecordRawValue.asset, {
        validators: [Validators.required],
      }),
      fromDepartment: new FormControl(transferRecordRawValue.fromDepartment, {
        validators: [Validators.required],
      }),
      toDepartment: new FormControl(transferRecordRawValue.toDepartment, {
        validators: [Validators.required],
      }),
      handledBy: new FormControl(transferRecordRawValue.handledBy, {
        validators: [Validators.required],
      }),
    });
  }

  getTransferRecord(form: TransferRecordFormGroup): ITransferRecord | NewTransferRecord {
    return form.getRawValue() as ITransferRecord | NewTransferRecord;
  }

  resetForm(form: TransferRecordFormGroup, transferRecord: TransferRecordFormGroupInput): void {
    const transferRecordRawValue = { ...this.getFormDefaults(), ...transferRecord };
    form.reset(
      {
        ...transferRecordRawValue,
        id: { value: transferRecordRawValue.id, disabled: true },
      } as any /* cast to workaround https://github.com/angular/angular/issues/46458 */,
    );
  }

  private getFormDefaults(): TransferRecordFormDefaults {
    return {
      id: null,
    };
  }
}
