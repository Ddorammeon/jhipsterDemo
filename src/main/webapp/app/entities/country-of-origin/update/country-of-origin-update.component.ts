import { Component, OnInit, inject } from '@angular/core';
import { HttpResponse } from '@angular/common/http';
import { ActivatedRoute } from '@angular/router';
import { Observable } from 'rxjs';
import { finalize } from 'rxjs/operators';

import SharedModule from 'app/shared/shared.module';
import { FormsModule, ReactiveFormsModule } from '@angular/forms';

import { ICountryOfOrigin } from '../country-of-origin.model';
import { CountryOfOriginService } from '../service/country-of-origin.service';
import { CountryOfOriginFormGroup, CountryOfOriginFormService } from './country-of-origin-form.service';

@Component({
  selector: 'jhi-country-of-origin-update',
  templateUrl: './country-of-origin-update.component.html',
  imports: [SharedModule, FormsModule, ReactiveFormsModule],
})
export class CountryOfOriginUpdateComponent implements OnInit {
  isSaving = false;
  countryOfOrigin: ICountryOfOrigin | null = null;

  protected countryOfOriginService = inject(CountryOfOriginService);
  protected countryOfOriginFormService = inject(CountryOfOriginFormService);
  protected activatedRoute = inject(ActivatedRoute);

  // eslint-disable-next-line @typescript-eslint/member-ordering
  editForm: CountryOfOriginFormGroup = this.countryOfOriginFormService.createCountryOfOriginFormGroup();

  ngOnInit(): void {
    this.activatedRoute.data.subscribe(({ countryOfOrigin }) => {
      this.countryOfOrigin = countryOfOrigin;
      if (countryOfOrigin) {
        this.updateForm(countryOfOrigin);
      }
    });
  }

  previousState(): void {
    window.history.back();
  }

  save(): void {
    this.isSaving = true;
    const countryOfOrigin = this.countryOfOriginFormService.getCountryOfOrigin(this.editForm);
    if (countryOfOrigin.id !== null) {
      this.subscribeToSaveResponse(this.countryOfOriginService.update(countryOfOrigin));
    } else {
      this.subscribeToSaveResponse(this.countryOfOriginService.create(countryOfOrigin));
    }
  }

  protected subscribeToSaveResponse(result: Observable<HttpResponse<ICountryOfOrigin>>): void {
    result.pipe(finalize(() => this.onSaveFinalize())).subscribe({
      next: () => this.onSaveSuccess(),
      error: () => this.onSaveError(),
    });
  }

  protected onSaveSuccess(): void {
    this.previousState();
  }

  protected onSaveError(): void {
    // Api for inheritance.
  }

  protected onSaveFinalize(): void {
    this.isSaving = false;
  }

  protected updateForm(countryOfOrigin: ICountryOfOrigin): void {
    this.countryOfOrigin = countryOfOrigin;
    this.countryOfOriginFormService.resetForm(this.editForm, countryOfOrigin);
  }
}
