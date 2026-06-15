import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpResponse } from '@angular/common/http';
import { Observable } from 'rxjs';

import { isPresent } from 'app/core/util/operators';
import { ApplicationConfigService } from 'app/core/config/application-config.service';
import { createRequestOption } from 'app/core/request/request-util';
import { ICountryOfOrigin, NewCountryOfOrigin } from '../country-of-origin.model';

export type PartialUpdateCountryOfOrigin = Partial<ICountryOfOrigin> & Pick<ICountryOfOrigin, 'id'>;

export type EntityResponseType = HttpResponse<ICountryOfOrigin>;
export type EntityArrayResponseType = HttpResponse<ICountryOfOrigin[]>;

@Injectable({ providedIn: 'root' })
export class CountryOfOriginService {
  protected readonly http = inject(HttpClient);
  protected readonly applicationConfigService = inject(ApplicationConfigService);

  protected resourceUrl = this.applicationConfigService.getEndpointFor('api/country-of-origins');

  create(countryOfOrigin: NewCountryOfOrigin): Observable<EntityResponseType> {
    return this.http.post<ICountryOfOrigin>(this.resourceUrl, countryOfOrigin, { observe: 'response' });
  }

  update(countryOfOrigin: ICountryOfOrigin): Observable<EntityResponseType> {
    return this.http.put<ICountryOfOrigin>(`${this.resourceUrl}/${this.getCountryOfOriginIdentifier(countryOfOrigin)}`, countryOfOrigin, {
      observe: 'response',
    });
  }

  partialUpdate(countryOfOrigin: PartialUpdateCountryOfOrigin): Observable<EntityResponseType> {
    return this.http.patch<ICountryOfOrigin>(`${this.resourceUrl}/${this.getCountryOfOriginIdentifier(countryOfOrigin)}`, countryOfOrigin, {
      observe: 'response',
    });
  }

  find(id: number): Observable<EntityResponseType> {
    return this.http.get<ICountryOfOrigin>(`${this.resourceUrl}/${id}`, { observe: 'response' });
  }

  query(req?: any): Observable<EntityArrayResponseType> {
    const options = createRequestOption(req);
    return this.http.get<ICountryOfOrigin[]>(this.resourceUrl, { params: options, observe: 'response' });
  }

  delete(id: number): Observable<HttpResponse<{}>> {
    return this.http.delete(`${this.resourceUrl}/${id}`, { observe: 'response' });
  }

  getCountryOfOriginIdentifier(countryOfOrigin: Pick<ICountryOfOrigin, 'id'>): number {
    return countryOfOrigin.id;
  }

  compareCountryOfOrigin(o1: Pick<ICountryOfOrigin, 'id'> | null, o2: Pick<ICountryOfOrigin, 'id'> | null): boolean {
    return o1 && o2 ? this.getCountryOfOriginIdentifier(o1) === this.getCountryOfOriginIdentifier(o2) : o1 === o2;
  }

  addCountryOfOriginToCollectionIfMissing<Type extends Pick<ICountryOfOrigin, 'id'>>(
    countryOfOriginCollection: Type[],
    ...countryOfOriginsToCheck: (Type | null | undefined)[]
  ): Type[] {
    const countryOfOrigins: Type[] = countryOfOriginsToCheck.filter(isPresent);
    if (countryOfOrigins.length > 0) {
      const countryOfOriginCollectionIdentifiers = countryOfOriginCollection.map(countryOfOriginItem =>
        this.getCountryOfOriginIdentifier(countryOfOriginItem),
      );
      const countryOfOriginsToAdd = countryOfOrigins.filter(countryOfOriginItem => {
        const countryOfOriginIdentifier = this.getCountryOfOriginIdentifier(countryOfOriginItem);
        if (countryOfOriginCollectionIdentifiers.includes(countryOfOriginIdentifier)) {
          return false;
        }
        countryOfOriginCollectionIdentifiers.push(countryOfOriginIdentifier);
        return true;
      });
      return [...countryOfOriginsToAdd, ...countryOfOriginCollection];
    }
    return countryOfOriginCollection;
  }
}
