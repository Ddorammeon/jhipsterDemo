import { Injectable } from '@angular/core';
import { FormControl, FormGroup, Validators } from '@angular/forms';

import { IEmployee, NewEmployee } from '../employee.model';

/**
 * A partial Type with required key is used as form input.
 */
type PartialWithRequiredKeyOf<T extends { id: unknown }> = Partial<Omit<T, 'id'>> & { id: T['id'] };

/**
 * Type for createFormGroup and resetForm argument.
 * It accepts IEmployee for edit and NewEmployeeFormGroupInput for create.
 */
type EmployeeFormGroupInput = IEmployee | PartialWithRequiredKeyOf<NewEmployee>;

type EmployeeFormDefaults = Pick<NewEmployee, 'id' | 'accessibleDepartments'>;

type EmployeeFormGroupContent = {
  id: FormControl<IEmployee['id'] | NewEmployee['id']>;
  code: FormControl<IEmployee['code']>;
  fullName: FormControl<IEmployee['fullName']>;
  phone: FormControl<IEmployee['phone']>;
  email: FormControl<IEmployee['email']>;
  employeeCode: FormControl<IEmployee['employeeCode']>;
  status: FormControl<IEmployee['status']>;
  note: FormControl<IEmployee['note']>;
  user: FormControl<IEmployee['user']>;
  department: FormControl<IEmployee['department']>;
  position: FormControl<IEmployee['position']>;
  accessibleDepartments: FormControl<IEmployee['accessibleDepartments']>;
};

export type EmployeeFormGroup = FormGroup<EmployeeFormGroupContent>;

@Injectable({ providedIn: 'root' })
export class EmployeeFormService {
  createEmployeeFormGroup(employee: EmployeeFormGroupInput = { id: null }): EmployeeFormGroup {
    const employeeRawValue = {
      ...this.getFormDefaults(),
      ...employee,
    };
    return new FormGroup<EmployeeFormGroupContent>({
      id: new FormControl(
        { value: employeeRawValue.id, disabled: true },
        {
          nonNullable: true,
          validators: [Validators.required],
        },
      ),
      code: new FormControl(employeeRawValue.code, {
        validators: [Validators.required],
      }),
      fullName: new FormControl(employeeRawValue.fullName, {
        validators: [Validators.required],
      }),
      phone: new FormControl(employeeRawValue.phone),
      email: new FormControl(employeeRawValue.email),
      employeeCode: new FormControl(employeeRawValue.employeeCode, {
        validators: [Validators.required],
      }),
      status: new FormControl(employeeRawValue.status, {
        validators: [Validators.required],
      }),
      note: new FormControl(employeeRawValue.note),
      user: new FormControl(employeeRawValue.user, {
        validators: [Validators.required],
      }),
      department: new FormControl(employeeRawValue.department, {
        validators: [Validators.required],
      }),
      position: new FormControl(employeeRawValue.position, {
        validators: [Validators.required],
      }),
      accessibleDepartments: new FormControl(employeeRawValue.accessibleDepartments ?? []),
    });
  }

  getEmployee(form: EmployeeFormGroup): IEmployee | NewEmployee {
    return form.getRawValue() as IEmployee | NewEmployee;
  }

  resetForm(form: EmployeeFormGroup, employee: EmployeeFormGroupInput): void {
    const employeeRawValue = { ...this.getFormDefaults(), ...employee };
    form.reset(
      {
        ...employeeRawValue,
        id: { value: employeeRawValue.id, disabled: true },
      } as any /* cast to workaround https://github.com/angular/angular/issues/46458 */,
    );
  }

  private getFormDefaults(): EmployeeFormDefaults {
    return {
      id: null,
      accessibleDepartments: [],
    };
  }
}
