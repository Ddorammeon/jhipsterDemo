import { TestBed } from '@angular/core/testing';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { provideHttpClient } from '@angular/common/http';

import { ICountryOfOrigin } from '../country-of-origin.model';
import { sampleWithFullData, sampleWithNewData, sampleWithPartialData, sampleWithRequiredData } from '../country-of-origin.test-samples';

import { CountryOfOriginService } from './country-of-origin.service';

const requireRestSample: ICountryOfOrigin = {
  ...sampleWithRequiredData,
};

describe('CountryOfOrigin Service', () => {
  let service: CountryOfOriginService;
  let httpMock: HttpTestingController;
  let expectedResult: ICountryOfOrigin | ICountryOfOrigin[] | boolean | null;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    expectedResult = null;
    service = TestBed.inject(CountryOfOriginService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  describe('Service methods', () => {
    it('should find an element', () => {
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.find(123).subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'GET' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should create a CountryOfOrigin', () => {
      const countryOfOrigin = { ...sampleWithNewData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.create(countryOfOrigin).subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'POST' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should update a CountryOfOrigin', () => {
      const countryOfOrigin = { ...sampleWithRequiredData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.update(countryOfOrigin).subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'PUT' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should partial update a CountryOfOrigin', () => {
      const patchObject = { ...sampleWithPartialData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.partialUpdate(patchObject).subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'PATCH' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should return a list of CountryOfOrigin', () => {
      const returnedFromService = { ...requireRestSample };

      const expected = { ...sampleWithRequiredData };

      service.query().subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'GET' });
      req.flush([returnedFromService]);
      httpMock.verify();
      expect(expectedResult).toMatchObject([expected]);
    });

    it('should delete a CountryOfOrigin', () => {
      const expected = true;

      service.delete(123).subscribe(resp => (expectedResult = resp.ok));

      const req = httpMock.expectOne({ method: 'DELETE' });
      req.flush({ status: 200 });
      expect(expectedResult).toBe(expected);
    });

    describe('addCountryOfOriginToCollectionIfMissing', () => {
      it('should add a CountryOfOrigin to an empty array', () => {
        const countryOfOrigin: ICountryOfOrigin = sampleWithRequiredData;
        expectedResult = service.addCountryOfOriginToCollectionIfMissing([], countryOfOrigin);
        expect(expectedResult).toHaveLength(1);
        expect(expectedResult).toContain(countryOfOrigin);
      });

      it('should not add a CountryOfOrigin to an array that contains it', () => {
        const countryOfOrigin: ICountryOfOrigin = sampleWithRequiredData;
        const countryOfOriginCollection: ICountryOfOrigin[] = [
          {
            ...countryOfOrigin,
          },
          sampleWithPartialData,
        ];
        expectedResult = service.addCountryOfOriginToCollectionIfMissing(countryOfOriginCollection, countryOfOrigin);
        expect(expectedResult).toHaveLength(2);
      });

      it("should add a CountryOfOrigin to an array that doesn't contain it", () => {
        const countryOfOrigin: ICountryOfOrigin = sampleWithRequiredData;
        const countryOfOriginCollection: ICountryOfOrigin[] = [sampleWithPartialData];
        expectedResult = service.addCountryOfOriginToCollectionIfMissing(countryOfOriginCollection, countryOfOrigin);
        expect(expectedResult).toHaveLength(2);
        expect(expectedResult).toContain(countryOfOrigin);
      });

      it('should add only unique CountryOfOrigin to an array', () => {
        const countryOfOriginArray: ICountryOfOrigin[] = [sampleWithRequiredData, sampleWithPartialData, sampleWithFullData];
        const countryOfOriginCollection: ICountryOfOrigin[] = [sampleWithRequiredData];
        expectedResult = service.addCountryOfOriginToCollectionIfMissing(countryOfOriginCollection, ...countryOfOriginArray);
        expect(expectedResult).toHaveLength(3);
      });

      it('should accept varargs', () => {
        const countryOfOrigin: ICountryOfOrigin = sampleWithRequiredData;
        const countryOfOrigin2: ICountryOfOrigin = sampleWithPartialData;
        expectedResult = service.addCountryOfOriginToCollectionIfMissing([], countryOfOrigin, countryOfOrigin2);
        expect(expectedResult).toHaveLength(2);
        expect(expectedResult).toContain(countryOfOrigin);
        expect(expectedResult).toContain(countryOfOrigin2);
      });

      it('should accept null and undefined values', () => {
        const countryOfOrigin: ICountryOfOrigin = sampleWithRequiredData;
        expectedResult = service.addCountryOfOriginToCollectionIfMissing([], null, countryOfOrigin, undefined);
        expect(expectedResult).toHaveLength(1);
        expect(expectedResult).toContain(countryOfOrigin);
      });

      it('should return initial array if no CountryOfOrigin is added', () => {
        const countryOfOriginCollection: ICountryOfOrigin[] = [sampleWithRequiredData];
        expectedResult = service.addCountryOfOriginToCollectionIfMissing(countryOfOriginCollection, undefined, null);
        expect(expectedResult).toEqual(countryOfOriginCollection);
      });
    });

    describe('compareCountryOfOrigin', () => {
      it('should return true if both entities are null', () => {
        const entity1 = null;
        const entity2 = null;

        const compareResult = service.compareCountryOfOrigin(entity1, entity2);

        expect(compareResult).toEqual(true);
      });

      it('should return false if one entity is null', () => {
        const entity1 = { id: 6884 };
        const entity2 = null;

        const compareResult1 = service.compareCountryOfOrigin(entity1, entity2);
        const compareResult2 = service.compareCountryOfOrigin(entity2, entity1);

        expect(compareResult1).toEqual(false);
        expect(compareResult2).toEqual(false);
      });

      it('should return false if primaryKey differs', () => {
        const entity1 = { id: 6884 };
        const entity2 = { id: 23533 };

        const compareResult1 = service.compareCountryOfOrigin(entity1, entity2);
        const compareResult2 = service.compareCountryOfOrigin(entity2, entity1);

        expect(compareResult1).toEqual(false);
        expect(compareResult2).toEqual(false);
      });

      it('should return false if primaryKey matches', () => {
        const entity1 = { id: 6884 };
        const entity2 = { id: 6884 };

        const compareResult1 = service.compareCountryOfOrigin(entity1, entity2);
        const compareResult2 = service.compareCountryOfOrigin(entity2, entity1);

        expect(compareResult1).toEqual(true);
        expect(compareResult2).toEqual(true);
      });
    });
  });

  afterEach(() => {
    httpMock.verify();
  });
});
