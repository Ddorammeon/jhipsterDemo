import { inject } from '@angular/core';
import { HttpResponse } from '@angular/common/http';
import { ResolveFn } from '@angular/router';
import { of } from 'rxjs';
import { map } from 'rxjs/operators';
import { IRepairTicket } from '../repair-ticket.model';
import { RepairTicketService } from '../service/repair-ticket.service';

const repairTicketResolve: ResolveFn<IRepairTicket | null> = route => {
  const id = route.params['id'];
  if (id) {
    return inject(RepairTicketService)
      .find(+id)
      .pipe(map((res: HttpResponse<IRepairTicket>) => res.body));
  }
  return of(null);
};

export default repairTicketResolve;
