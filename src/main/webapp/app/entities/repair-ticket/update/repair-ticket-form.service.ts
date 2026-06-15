import { Injectable } from '@angular/core';
import { FormControl, FormGroup, Validators } from '@angular/forms';
import { IRepairTicket, NewRepairTicket } from '../repair-ticket.model';

type PartialWithRequiredKeyOf<T extends { id: unknown }> = Partial<Omit<T, 'id'>> & { id: T['id'] };
type RepairTicketFormGroupInput = IRepairTicket | PartialWithRequiredKeyOf<NewRepairTicket>;
type RepairTicketFormDefaults = Pick<NewRepairTicket, 'id'>;

type RepairTicketFormGroupContent = {
  id: FormControl<IRepairTicket['id'] | NewRepairTicket['id']>;
  ticketCode: FormControl<IRepairTicket['ticketCode']>;
  reportDate: FormControl<IRepairTicket['reportDate']>;
  description: FormControl<IRepairTicket['description']>;
  asset: FormControl<IRepairTicket['asset']>;
  reportedBy: FormControl<IRepairTicket['reportedBy']>;
};

export type RepairTicketFormGroup = FormGroup<RepairTicketFormGroupContent>;

@Injectable({ providedIn: 'root' })
export class RepairTicketFormService {
  createRepairTicketFormGroup(repairTicket: RepairTicketFormGroupInput = { id: null }): RepairTicketFormGroup {
    const rawValue = { ...this.getFormDefaults(), ...repairTicket };
    return new FormGroup<RepairTicketFormGroupContent>({
      id: new FormControl({ value: rawValue.id, disabled: true }, { nonNullable: true, validators: [Validators.required] }),
      ticketCode: new FormControl(rawValue.ticketCode),
      reportDate: new FormControl(rawValue.reportDate, { validators: [Validators.required] }),
      description: new FormControl(rawValue.description),
      asset: new FormControl(rawValue.asset, { validators: [Validators.required] }),
      reportedBy: new FormControl(rawValue.reportedBy, { validators: [Validators.required] }),
    });
  }

  getRepairTicket(form: RepairTicketFormGroup): IRepairTicket | NewRepairTicket {
    return form.getRawValue() as IRepairTicket | NewRepairTicket;
  }

  resetForm(form: RepairTicketFormGroup, repairTicket: RepairTicketFormGroupInput): void {
    const rawValue = { ...this.getFormDefaults(), ...repairTicket };
    form.reset({ ...rawValue, id: { value: rawValue.id, disabled: true } } as any);
  }

  private getFormDefaults(): RepairTicketFormDefaults {
    return { id: null };
  }
}
