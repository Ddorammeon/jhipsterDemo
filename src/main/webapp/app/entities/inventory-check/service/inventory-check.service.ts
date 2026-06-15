import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpResponse } from '@angular/common/http';
import { Observable, map } from 'rxjs';

import dayjs from 'dayjs/esm';

import { isPresent } from 'app/core/util/operators';
import { DATE_FORMAT } from 'app/config/input.constants';
import { ApplicationConfigService } from 'app/core/config/application-config.service';
import { createRequestOption } from 'app/core/request/request-util';
import { IInventoryCheck, NewInventoryCheck } from '../inventory-check.model';

export type PartialUpdateInventoryCheck = Partial<IInventoryCheck> & Pick<IInventoryCheck, 'id'>;

type RestOf<T extends IInventoryCheck | NewInventoryCheck> = Omit<T, 'checkDate'> & {
  checkDate?: string | null;
};

export type RestInventoryCheck = RestOf<IInventoryCheck>;

export type NewRestInventoryCheck = RestOf<NewInventoryCheck>;

export type PartialUpdateRestInventoryCheck = RestOf<PartialUpdateInventoryCheck>;

export type EntityResponseType = HttpResponse<IInventoryCheck>;
export type EntityArrayResponseType = HttpResponse<IInventoryCheck[]>;

@Injectable({ providedIn: 'root' })
export class InventoryCheckService {
  protected readonly http = inject(HttpClient);
  protected readonly applicationConfigService = inject(ApplicationConfigService);

  protected resourceUrl = this.applicationConfigService.getEndpointFor('api/inventory-checks');

  create(inventoryCheck: NewInventoryCheck): Observable<EntityResponseType> {
    const copy = this.convertDateFromClient(inventoryCheck);
    return this.http
      .post<RestInventoryCheck>(this.resourceUrl, copy, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  update(inventoryCheck: IInventoryCheck): Observable<EntityResponseType> {
    const copy = this.convertDateFromClient(inventoryCheck);
    return this.http
      .put<RestInventoryCheck>(`${this.resourceUrl}/${this.getInventoryCheckIdentifier(inventoryCheck)}`, copy, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  partialUpdate(inventoryCheck: PartialUpdateInventoryCheck): Observable<EntityResponseType> {
    const copy = this.convertDateFromClient(inventoryCheck);
    return this.http
      .patch<RestInventoryCheck>(`${this.resourceUrl}/${this.getInventoryCheckIdentifier(inventoryCheck)}`, copy, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  find(id: number): Observable<EntityResponseType> {
    return this.http
      .get<RestInventoryCheck>(`${this.resourceUrl}/${id}`, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  query(req?: any): Observable<EntityArrayResponseType> {
    const options = createRequestOption(req);
    return this.http
      .get<RestInventoryCheck[]>(this.resourceUrl, { params: options, observe: 'response' })
      .pipe(map(res => this.convertResponseArrayFromServer(res)));
  }

  delete(id: number): Observable<HttpResponse<{}>> {
    return this.http.delete(`${this.resourceUrl}/${id}`, { observe: 'response' });
  }

  getInventoryCheckIdentifier(inventoryCheck: Pick<IInventoryCheck, 'id'>): number {
    return inventoryCheck.id;
  }

  compareInventoryCheck(o1: Pick<IInventoryCheck, 'id'> | null, o2: Pick<IInventoryCheck, 'id'> | null): boolean {
    return o1 && o2 ? this.getInventoryCheckIdentifier(o1) === this.getInventoryCheckIdentifier(o2) : o1 === o2;
  }

  addInventoryCheckToCollectionIfMissing<Type extends Pick<IInventoryCheck, 'id'>>(
    inventoryCheckCollection: Type[],
    ...inventoryChecksToCheck: (Type | null | undefined)[]
  ): Type[] {
    const inventoryChecks: Type[] = inventoryChecksToCheck.filter(isPresent);
    if (inventoryChecks.length > 0) {
      const inventoryCheckCollectionIdentifiers = inventoryCheckCollection.map(inventoryCheckItem =>
        this.getInventoryCheckIdentifier(inventoryCheckItem),
      );
      const inventoryChecksToAdd = inventoryChecks.filter(inventoryCheckItem => {
        const inventoryCheckIdentifier = this.getInventoryCheckIdentifier(inventoryCheckItem);
        if (inventoryCheckCollectionIdentifiers.includes(inventoryCheckIdentifier)) {
          return false;
        }
        inventoryCheckCollectionIdentifiers.push(inventoryCheckIdentifier);
        return true;
      });
      return [...inventoryChecksToAdd, ...inventoryCheckCollection];
    }
    return inventoryCheckCollection;
  }

  protected convertDateFromClient<T extends IInventoryCheck | NewInventoryCheck | PartialUpdateInventoryCheck>(
    inventoryCheck: T,
  ): RestOf<T> {
    return {
      ...inventoryCheck,
      checkDate: inventoryCheck.checkDate?.format(DATE_FORMAT) ?? null,
    };
  }

  protected convertDateFromServer(restInventoryCheck: RestInventoryCheck): IInventoryCheck {
    return {
      ...restInventoryCheck,
      checkDate: restInventoryCheck.checkDate ? dayjs(restInventoryCheck.checkDate) : undefined,
    };
  }

  protected convertResponseFromServer(res: HttpResponse<RestInventoryCheck>): HttpResponse<IInventoryCheck> {
    return res.clone({
      body: res.body ? this.convertDateFromServer(res.body) : null,
    });
  }

  protected convertResponseArrayFromServer(res: HttpResponse<RestInventoryCheck[]>): HttpResponse<IInventoryCheck[]> {
    return res.clone({
      body: res.body ? res.body.map(item => this.convertDateFromServer(item)) : null,
    });
  }
}
