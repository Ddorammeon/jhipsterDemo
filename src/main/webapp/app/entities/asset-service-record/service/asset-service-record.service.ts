import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpResponse } from '@angular/common/http';
import { Observable, map } from 'rxjs';

import dayjs from 'dayjs/esm';

import { isPresent } from 'app/core/util/operators';
import { DATE_FORMAT } from 'app/config/input.constants';
import { ApplicationConfigService } from 'app/core/config/application-config.service';
import { createRequestOption } from 'app/core/request/request-util';
import { IAssetServiceRecord, NewAssetServiceRecord } from '../asset-service-record.model';

export type PartialUpdateAssetServiceRecord = Partial<IAssetServiceRecord> & Pick<IAssetServiceRecord, 'id'>;

type RestOf<T extends IAssetServiceRecord | NewAssetServiceRecord> = Omit<T, 'serviceDate' | 'nextServiceDate'> & {
  serviceDate?: string | null;
  nextServiceDate?: string | null;
};

export type RestAssetServiceRecord = RestOf<IAssetServiceRecord>;

export type NewRestAssetServiceRecord = RestOf<NewAssetServiceRecord>;

export type PartialUpdateRestAssetServiceRecord = RestOf<PartialUpdateAssetServiceRecord>;

export type EntityResponseType = HttpResponse<IAssetServiceRecord>;
export type EntityArrayResponseType = HttpResponse<IAssetServiceRecord[]>;

@Injectable({ providedIn: 'root' })
export class AssetServiceRecordService {
  protected readonly http = inject(HttpClient);
  protected readonly applicationConfigService = inject(ApplicationConfigService);

  protected resourceUrl = this.applicationConfigService.getEndpointFor('api/asset-service-records');

  create(assetServiceRecord: NewAssetServiceRecord): Observable<EntityResponseType> {
    const copy = this.convertDateFromClient(assetServiceRecord);
    return this.http
      .post<RestAssetServiceRecord>(this.resourceUrl, copy, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  update(assetServiceRecord: IAssetServiceRecord): Observable<EntityResponseType> {
    const copy = this.convertDateFromClient(assetServiceRecord);
    return this.http
      .put<RestAssetServiceRecord>(`${this.resourceUrl}/${this.getAssetServiceRecordIdentifier(assetServiceRecord)}`, copy, {
        observe: 'response',
      })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  partialUpdate(assetServiceRecord: PartialUpdateAssetServiceRecord): Observable<EntityResponseType> {
    const copy = this.convertDateFromClient(assetServiceRecord);
    return this.http
      .patch<RestAssetServiceRecord>(`${this.resourceUrl}/${this.getAssetServiceRecordIdentifier(assetServiceRecord)}`, copy, {
        observe: 'response',
      })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  find(id: number): Observable<EntityResponseType> {
    return this.http
      .get<RestAssetServiceRecord>(`${this.resourceUrl}/${id}`, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  query(req?: any): Observable<EntityArrayResponseType> {
    const options = createRequestOption(req);
    return this.http
      .get<RestAssetServiceRecord[]>(this.resourceUrl, { params: options, observe: 'response' })
      .pipe(map(res => this.convertResponseArrayFromServer(res)));
  }

  delete(id: number): Observable<HttpResponse<{}>> {
    return this.http.delete(`${this.resourceUrl}/${id}`, { observe: 'response' });
  }

  getAssetServiceRecordIdentifier(assetServiceRecord: Pick<IAssetServiceRecord, 'id'>): number {
    return assetServiceRecord.id;
  }

  compareAssetServiceRecord(o1: Pick<IAssetServiceRecord, 'id'> | null, o2: Pick<IAssetServiceRecord, 'id'> | null): boolean {
    return o1 && o2 ? this.getAssetServiceRecordIdentifier(o1) === this.getAssetServiceRecordIdentifier(o2) : o1 === o2;
  }

  addAssetServiceRecordToCollectionIfMissing<Type extends Pick<IAssetServiceRecord, 'id'>>(
    assetServiceRecordCollection: Type[],
    ...assetServiceRecordsToCheck: (Type | null | undefined)[]
  ): Type[] {
    const assetServiceRecords: Type[] = assetServiceRecordsToCheck.filter(isPresent);
    if (assetServiceRecords.length > 0) {
      const assetServiceRecordCollectionIdentifiers = assetServiceRecordCollection.map(assetServiceRecordItem =>
        this.getAssetServiceRecordIdentifier(assetServiceRecordItem),
      );
      const assetServiceRecordsToAdd = assetServiceRecords.filter(assetServiceRecordItem => {
        const assetServiceRecordIdentifier = this.getAssetServiceRecordIdentifier(assetServiceRecordItem);
        if (assetServiceRecordCollectionIdentifiers.includes(assetServiceRecordIdentifier)) {
          return false;
        }
        assetServiceRecordCollectionIdentifiers.push(assetServiceRecordIdentifier);
        return true;
      });
      return [...assetServiceRecordsToAdd, ...assetServiceRecordCollection];
    }
    return assetServiceRecordCollection;
  }

  protected convertDateFromClient<T extends IAssetServiceRecord | NewAssetServiceRecord | PartialUpdateAssetServiceRecord>(
    assetServiceRecord: T,
  ): RestOf<T> {
    return {
      ...assetServiceRecord,
      serviceDate: assetServiceRecord.serviceDate?.format(DATE_FORMAT) ?? null,
      nextServiceDate: assetServiceRecord.nextServiceDate?.format(DATE_FORMAT) ?? null,
    };
  }

  protected convertDateFromServer(restAssetServiceRecord: RestAssetServiceRecord): IAssetServiceRecord {
    return {
      ...restAssetServiceRecord,
      serviceDate: restAssetServiceRecord.serviceDate ? dayjs(restAssetServiceRecord.serviceDate) : undefined,
      nextServiceDate: restAssetServiceRecord.nextServiceDate ? dayjs(restAssetServiceRecord.nextServiceDate) : undefined,
    };
  }

  protected convertResponseFromServer(res: HttpResponse<RestAssetServiceRecord>): HttpResponse<IAssetServiceRecord> {
    return res.clone({
      body: res.body ? this.convertDateFromServer(res.body) : null,
    });
  }

  protected convertResponseArrayFromServer(res: HttpResponse<RestAssetServiceRecord[]>): HttpResponse<IAssetServiceRecord[]> {
    return res.clone({
      body: res.body ? res.body.map(item => this.convertDateFromServer(item)) : null,
    });
  }
}
