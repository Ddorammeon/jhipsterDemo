import { inject } from '@angular/core';
import { HttpResponse } from '@angular/common/http';
import { ActivatedRouteSnapshot, Router } from '@angular/router';
import { EMPTY, Observable, of } from 'rxjs';
import { mergeMap } from 'rxjs/operators';

import { ITransferRecord } from '../transfer-record.model';
import { TransferRecordService } from '../service/transfer-record.service';

const transferRecordResolve = (route: ActivatedRouteSnapshot): Observable<null | ITransferRecord> => {
  const id = route.params.id;
  if (id) {
    return inject(TransferRecordService)
      .find(id)
      .pipe(
        mergeMap((transferRecord: HttpResponse<ITransferRecord>) => {
          if (transferRecord.body) {
            return of(transferRecord.body);
          }
          inject(Router).navigate(['404']);
          return EMPTY;
        }),
      );
  }
  return of(null);
};

export default transferRecordResolve;
