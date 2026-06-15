import { Component, input } from '@angular/core';
import { RouterModule } from '@angular/router';

import SharedModule from 'app/shared/shared.module';
import { ICountryOfOrigin } from '../country-of-origin.model';

@Component({
  selector: 'jhi-country-of-origin-detail',
  templateUrl: './country-of-origin-detail.component.html',
  imports: [SharedModule, RouterModule],
})
export class CountryOfOriginDetailComponent {
  countryOfOrigin = input<ICountryOfOrigin | null>(null);

  previousState(): void {
    window.history.back();
  }
}
