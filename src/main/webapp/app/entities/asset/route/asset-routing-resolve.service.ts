import { inject } from '@angular/core';
import { HttpResponse } from '@angular/common/http';
import { ActivatedRouteSnapshot, Router } from '@angular/router';
import { EMPTY, Observable, of } from 'rxjs';
import { mergeMap } from 'rxjs/operators';

import { IAsset } from '../asset.model';
import { AssetService } from '../service/asset.service';

const assetResolve = (route: ActivatedRouteSnapshot): Observable<null | IAsset> => {
  const id = route.params.id;
  if (id) {
    return inject(AssetService)
      .find(id)
      .pipe(
        mergeMap((asset: HttpResponse<IAsset>) => {
          if (asset.body) {
            return of(asset.body);
          }
          inject(Router).navigate(['404']);
          return EMPTY;
        }),
      );
  }
  return of(null);
};

export default assetResolve;
