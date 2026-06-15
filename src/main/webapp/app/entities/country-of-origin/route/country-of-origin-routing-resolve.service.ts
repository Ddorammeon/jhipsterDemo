import { inject } from '@angular/core';
import { HttpResponse } from '@angular/common/http';
import { ActivatedRouteSnapshot, Router } from '@angular/router';
import { EMPTY, Observable, of } from 'rxjs';
import { mergeMap } from 'rxjs/operators';

import { ICountryOfOrigin } from '../country-of-origin.model';
import { CountryOfOriginService } from '../service/country-of-origin.service';

const countryOfOriginResolve = (route: ActivatedRouteSnapshot): Observable<null | ICountryOfOrigin> => {
  const id = route.params.id;
  if (id) {
    return inject(CountryOfOriginService)
      .find(id)
      .pipe(
        mergeMap((countryOfOrigin: HttpResponse<ICountryOfOrigin>) => {
          if (countryOfOrigin.body) {
            return of(countryOfOrigin.body);
          }
          inject(Router).navigate(['404']);
          return EMPTY;
        }),
      );
  }
  return of(null);
};

export default countryOfOriginResolve;
