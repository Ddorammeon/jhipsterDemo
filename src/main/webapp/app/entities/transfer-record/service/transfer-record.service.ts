import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpResponse } from '@angular/common/http';
import { Observable, map } from 'rxjs';

import dayjs from 'dayjs/esm';

import { isPresent } from 'app/core/util/operators';
import { DATE_FORMAT } from 'app/config/input.constants';
import { ApplicationConfigService } from 'app/core/config/application-config.service';
import { createRequestOption } from 'app/core/request/request-util';
import { ITransferRecord, NewTransferRecord } from '../transfer-record.model';

export type PartialUpdateTransferRecord = Partial<ITransferRecord> & Pick<ITransferRecord, 'id'>;

type RestOf<T extends ITransferRecord | NewTransferRecord> = Omit<T, 'transferDate'> & {
  transferDate?: string | null;
};

export type RestTransferRecord = RestOf<ITransferRecord>;

export type NewRestTransferRecord = RestOf<NewTransferRecord>;

export type PartialUpdateRestTransferRecord = RestOf<PartialUpdateTransferRecord>;

export type EntityResponseType = HttpResponse<ITransferRecord>;
export type EntityArrayResponseType = HttpResponse<ITransferRecord[]>;

@Injectable({ providedIn: 'root' })
export class TransferRecordService {
  protected readonly http = inject(HttpClient);
  protected readonly applicationConfigService = inject(ApplicationConfigService);

  protected resourceUrl = this.applicationConfigService.getEndpointFor('api/transfer-records');

  create(transferRecord: NewTransferRecord): Observable<EntityResponseType> {
    const copy = this.convertDateFromClient(transferRecord);
    return this.http
      .post<RestTransferRecord>(this.resourceUrl, copy, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  update(transferRecord: ITransferRecord): Observable<EntityResponseType> {
    const copy = this.convertDateFromClient(transferRecord);
    return this.http
      .put<RestTransferRecord>(`${this.resourceUrl}/${this.getTransferRecordIdentifier(transferRecord)}`, copy, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  partialUpdate(transferRecord: PartialUpdateTransferRecord): Observable<EntityResponseType> {
    const copy = this.convertDateFromClient(transferRecord);
    return this.http
      .patch<RestTransferRecord>(`${this.resourceUrl}/${this.getTransferRecordIdentifier(transferRecord)}`, copy, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  find(id: number): Observable<EntityResponseType> {
    return this.http
      .get<RestTransferRecord>(`${this.resourceUrl}/${id}`, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  query(req?: any): Observable<EntityArrayResponseType> {
    const options = createRequestOption(req);
    return this.http
      .get<RestTransferRecord[]>(this.resourceUrl, { params: options, observe: 'response' })
      .pipe(map(res => this.convertResponseArrayFromServer(res)));
  }

  delete(id: number): Observable<HttpResponse<{}>> {
    return this.http.delete(`${this.resourceUrl}/${id}`, { observe: 'response' });
  }

  getTransferRecordIdentifier(transferRecord: Pick<ITransferRecord, 'id'>): number {
    return transferRecord.id;
  }

  compareTransferRecord(o1: Pick<ITransferRecord, 'id'> | null, o2: Pick<ITransferRecord, 'id'> | null): boolean {
    return o1 && o2 ? this.getTransferRecordIdentifier(o1) === this.getTransferRecordIdentifier(o2) : o1 === o2;
  }

  addTransferRecordToCollectionIfMissing<Type extends Pick<ITransferRecord, 'id'>>(
    transferRecordCollection: Type[],
    ...transferRecordsToCheck: (Type | null | undefined)[]
  ): Type[] {
    const transferRecords: Type[] = transferRecordsToCheck.filter(isPresent);
    if (transferRecords.length > 0) {
      const transferRecordCollectionIdentifiers = transferRecordCollection.map(transferRecordItem =>
        this.getTransferRecordIdentifier(transferRecordItem),
      );
      const transferRecordsToAdd = transferRecords.filter(transferRecordItem => {
        const transferRecordIdentifier = this.getTransferRecordIdentifier(transferRecordItem);
        if (transferRecordCollectionIdentifiers.includes(transferRecordIdentifier)) {
          return false;
        }
        transferRecordCollectionIdentifiers.push(transferRecordIdentifier);
        return true;
      });
      return [...transferRecordsToAdd, ...transferRecordCollection];
    }
    return transferRecordCollection;
  }

  protected convertDateFromClient<T extends ITransferRecord | NewTransferRecord | PartialUpdateTransferRecord>(
    transferRecord: T,
  ): RestOf<T> {
    return {
      ...transferRecord,
      transferDate: transferRecord.transferDate?.format(DATE_FORMAT) ?? null,
    };
  }

  protected convertDateFromServer(restTransferRecord: RestTransferRecord): ITransferRecord {
    return {
      ...restTransferRecord,
      transferDate: restTransferRecord.transferDate ? dayjs(restTransferRecord.transferDate) : undefined,
    };
  }

  protected convertResponseFromServer(res: HttpResponse<RestTransferRecord>): HttpResponse<ITransferRecord> {
    return res.clone({
      body: res.body ? this.convertDateFromServer(res.body) : null,
    });
  }

  protected convertResponseArrayFromServer(res: HttpResponse<RestTransferRecord[]>): HttpResponse<ITransferRecord[]> {
    return res.clone({
      body: res.body ? res.body.map(item => this.convertDateFromServer(item)) : null,
    });
  }
}
