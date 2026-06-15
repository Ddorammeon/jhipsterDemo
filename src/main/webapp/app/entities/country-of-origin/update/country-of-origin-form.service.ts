import { Injectable } from '@angular/core';
import { FormControl, FormGroup, Validators } from '@angular/forms';

import { ICountryOfOrigin, NewCountryOfOrigin } from '../country-of-origin.model';

/**
 * A partial Type with required key is used as form input.
 */
type PartialWithRequiredKeyOf<T extends { id: unknown }> = Partial<Omit<T, 'id'>> & { id: T['id'] };

/**
 * Type for createFormGroup and resetForm argument.
 * It accepts ICountryOfOrigin for edit and NewCountryOfOriginFormGroupInput for create.
 */
type CountryOfOriginFormGroupInput = ICountryOfOrigin | PartialWithRequiredKeyOf<NewCountryOfOrigin>;

type CountryOfOriginFormDefaults = Pick<NewCountryOfOrigin, 'id'>;

type CountryOfOriginFormGroupContent = {
  id: FormControl<ICountryOfOrigin['id'] | NewCountryOfOrigin['id']>;
  code: FormControl<ICountryOfOrigin['code']>;
  name: FormControl<ICountryOfOrigin['name']>;
};

export type CountryOfOriginFormGroup = FormGroup<CountryOfOriginFormGroupContent>;

@Injectable({ providedIn: 'root' })
export class CountryOfOriginFormService {
  createCountryOfOriginFormGroup(countryOfOrigin: CountryOfOriginFormGroupInput = { id: null }): CountryOfOriginFormGroup {
    const countryOfOriginRawValue = {
      ...this.getFormDefaults(),
      ...countryOfOrigin,
    };
    return new FormGroup<CountryOfOriginFormGroupContent>({
      id: new FormControl(
        { value: countryOfOriginRawValue.id, disabled: true },
        {
          nonNullable: true,
          validators: [Validators.required],
        },
      ),
      code: new FormControl(countryOfOriginRawValue.code, {
        validators: [Validators.required],
      }),
      name: new FormControl(countryOfOriginRawValue.name, {
        validators: [Validators.required],
      }),
    });
  }

  getCountryOfOrigin(form: CountryOfOriginFormGroup): ICountryOfOrigin | NewCountryOfOrigin {
    return form.getRawValue() as ICountryOfOrigin | NewCountryOfOrigin;
  }

  resetForm(form: CountryOfOriginFormGroup, countryOfOrigin: CountryOfOriginFormGroupInput): void {
    const countryOfOriginRawValue = { ...this.getFormDefaults(), ...countryOfOrigin };
    form.reset(
      {
        ...countryOfOriginRawValue,
        id: { value: countryOfOriginRawValue.id, disabled: true },
      } as any /* cast to workaround https://github.com/angular/angular/issues/46458 */,
    );
  }

  private getFormDefaults(): CountryOfOriginFormDefaults {
    return {
      id: null,
    };
  }
}
