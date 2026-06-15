import { inject } from '@angular/core';
import { HttpResponse } from '@angular/common/http';
import { ActivatedRouteSnapshot, Router } from '@angular/router';
import { EMPTY, Observable, of } from 'rxjs';
import { mergeMap } from 'rxjs/operators';

import { IInventoryCheck } from '../inventory-check.model';
import { InventoryCheckService } from '../service/inventory-check.service';

const inventoryCheckResolve = (route: ActivatedRouteSnapshot): Observable<null | IInventoryCheck> => {
  const id = route.params.id;
  if (id) {
    return inject(InventoryCheckService)
      .find(id)
      .pipe(
        mergeMap((inventoryCheck: HttpResponse<IInventoryCheck>) => {
          if (inventoryCheck.body) {
            return of(inventoryCheck.body);
          }
          inject(Router).navigate(['404']);
          return EMPTY;
        }),
      );
  }
  return of(null);
};

export default inventoryCheckResolve;
