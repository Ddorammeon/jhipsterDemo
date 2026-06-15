import { inject } from '@angular/core';
import { HttpResponse } from '@angular/common/http';
import { ActivatedRouteSnapshot, Router } from '@angular/router';
import { EMPTY, Observable, of } from 'rxjs';
import { mergeMap } from 'rxjs/operators';

import { IAssetServiceRecord } from '../asset-service-record.model';
import { AssetServiceRecordService } from '../service/asset-service-record.service';

const assetServiceRecordResolve = (route: ActivatedRouteSnapshot): Observable<null | IAssetServiceRecord> => {
  const id = route.params.id;
  if (id) {
    return inject(AssetServiceRecordService)
      .find(id)
      .pipe(
        mergeMap((assetServiceRecord: HttpResponse<IAssetServiceRecord>) => {
          if (assetServiceRecord.body) {
            return of(assetServiceRecord.body);
          }
          inject(Router).navigate(['404']);
          return EMPTY;
        }),
      );
  }
  return of(null);
};

export default assetServiceRecordResolve;
