import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpResponse } from '@angular/common/http';
import { Observable, map } from 'rxjs';
import dayjs from 'dayjs/esm';

import { ApplicationConfigService } from 'app/core/config/application-config.service';
import { createRequestOption } from 'app/core/request/request-util';
import { DATE_FORMAT } from 'app/config/input.constants';
import { IRepairTicket, IRepairTicketAction, IRepairTicketWorkflowContext, NewRepairTicket } from '../repair-ticket.model';

type RestOf<T extends IRepairTicket | NewRepairTicket> = Omit<T, 'reportDate' | 'completedDate'> & {
  reportDate?: string | null;
  completedDate?: string | null;
};

export type RestRepairTicket = RestOf<IRepairTicket>;
export type NewRestRepairTicket = RestOf<NewRepairTicket>;
export type EntityResponseType = HttpResponse<IRepairTicket>;
export type EntityArrayResponseType = HttpResponse<IRepairTicket[]>;
export type WorkflowContextResponseType = HttpResponse<IRepairTicketWorkflowContext>;

@Injectable({ providedIn: 'root' })
export class RepairTicketService {
  protected readonly http = inject(HttpClient);
  protected readonly applicationConfigService = inject(ApplicationConfigService);
  protected resourceUrl = this.applicationConfigService.getEndpointFor('api/repair-tickets');

  create(repairTicket: NewRepairTicket): Observable<EntityResponseType> {
    return this.http
      .post<RestRepairTicket>(this.resourceUrl, this.convertDateFromClient(repairTicket), { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  update(repairTicket: IRepairTicket): Observable<EntityResponseType> {
    return this.http
      .put<RestRepairTicket>(`${this.resourceUrl}/${repairTicket.id}`, this.convertDateFromClient(repairTicket), { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  find(id: number): Observable<EntityResponseType> {
    return this.http
      .get<RestRepairTicket>(`${this.resourceUrl}/${id}`, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  query(req?: any): Observable<EntityArrayResponseType> {
    const options = createRequestOption(req);
    return this.http
      .get<RestRepairTicket[]>(this.resourceUrl, { params: options, observe: 'response' })
      .pipe(map(res => this.convertResponseArrayFromServer(res)));
  }

  getWorkflowContext(): Observable<WorkflowContextResponseType> {
    return this.http.get<IRepairTicketWorkflowContext>(`${this.resourceUrl}/workflow-context`, { observe: 'response' });
  }

  delete(id: number): Observable<HttpResponse<{}>> {
    return this.http.delete(`${this.resourceUrl}/${id}`, { observe: 'response' });
  }

  receive(id: number, action?: IRepairTicketAction): Observable<EntityResponseType> {
    return this.action(id, 'receive', action);
  }

  assess(id: number, action: IRepairTicketAction): Observable<EntityResponseType> {
    return this.action(id, 'assess', action);
  }

  approveFinance(id: number, action?: IRepairTicketAction): Observable<EntityResponseType> {
    return this.action(id, 'approve-finance', action);
  }

  rejectFinance(id: number, action?: IRepairTicketAction): Observable<EntityResponseType> {
    return this.action(id, 'reject-finance', action);
  }

  completeRepair(id: number, action?: IRepairTicketAction): Observable<EntityResponseType> {
    return this.action(id, 'complete-repair', action);
  }

  sendForAcceptance(id: number): Observable<EntityResponseType> {
    return this.action(id, 'send-for-acceptance');
  }

  accept(id: number, action?: IRepairTicketAction): Observable<EntityResponseType> {
    return this.action(id, 'accept', action);
  }

  rejectAcceptance(id: number, action: IRepairTicketAction): Observable<EntityResponseType> {
    return this.action(id, 'reject-acceptance', action);
  }

  cancel(id: number, action?: IRepairTicketAction): Observable<EntityResponseType> {
    return this.action(id, 'cancel', action);
  }

  getRepairTicketIdentifier(repairTicket: Pick<IRepairTicket, 'id'>): number {
    return repairTicket.id;
  }

  compareRepairTicket(o1: Pick<IRepairTicket, 'id'> | null, o2: Pick<IRepairTicket, 'id'> | null): boolean {
    return o1 && o2 ? this.getRepairTicketIdentifier(o1) === this.getRepairTicketIdentifier(o2) : o1 === o2;
  }

  private action(id: number, path: string, body?: IRepairTicketAction): Observable<EntityResponseType> {
    return this.http
      .post<RestRepairTicket>(`${this.resourceUrl}/${id}/${path}`, body ?? {}, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  protected convertDateFromClient<T extends IRepairTicket | NewRepairTicket>(repairTicket: T): RestOf<T> {
    return {
      ...repairTicket,
      reportDate: repairTicket.reportDate?.format(DATE_FORMAT) ?? null,
      completedDate: repairTicket.completedDate?.format(DATE_FORMAT) ?? null,
    };
  }

  protected convertDateFromServer(restRepairTicket: RestRepairTicket): IRepairTicket {
    return {
      ...restRepairTicket,
      reportDate: restRepairTicket.reportDate ? dayjs(restRepairTicket.reportDate) : undefined,
      completedDate: restRepairTicket.completedDate ? dayjs(restRepairTicket.completedDate) : undefined,
    };
  }

  protected convertResponseFromServer(res: HttpResponse<RestRepairTicket>): HttpResponse<IRepairTicket> {
    return res.clone({ body: res.body ? this.convertDateFromServer(res.body) : null });
  }

  protected convertResponseArrayFromServer(res: HttpResponse<RestRepairTicket[]>): HttpResponse<IRepairTicket[]> {
    return res.clone({ body: res.body ? res.body.map(item => this.convertDateFromServer(item)) : null });
  }
}
