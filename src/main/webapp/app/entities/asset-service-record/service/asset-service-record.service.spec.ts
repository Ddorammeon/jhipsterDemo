import { TestBed } from '@angular/core/testing';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { provideHttpClient } from '@angular/common/http';

import { DATE_FORMAT } from 'app/config/input.constants';
import { IAssetServiceRecord } from '../asset-service-record.model';
import { sampleWithFullData, sampleWithNewData, sampleWithPartialData, sampleWithRequiredData } from '../asset-service-record.test-samples';

import { AssetServiceRecordService, RestAssetServiceRecord } from './asset-service-record.service';

const requireRestSample: RestAssetServiceRecord = {
  ...sampleWithRequiredData,
  serviceDate: sampleWithRequiredData.serviceDate?.format(DATE_FORMAT),
  nextServiceDate: sampleWithRequiredData.nextServiceDate?.format(DATE_FORMAT),
};

describe('AssetServiceRecord Service', () => {
  let service: AssetServiceRecordService;
  let httpMock: HttpTestingController;
  let expectedResult: IAssetServiceRecord | IAssetServiceRecord[] | boolean | null;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    expectedResult = null;
    service = TestBed.inject(AssetServiceRecordService);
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

    it('should create a AssetServiceRecord', () => {
      const assetServiceRecord = { ...sampleWithNewData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.create(assetServiceRecord).subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'POST' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should update a AssetServiceRecord', () => {
      const assetServiceRecord = { ...sampleWithRequiredData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.update(assetServiceRecord).subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'PUT' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should partial update a AssetServiceRecord', () => {
      const patchObject = { ...sampleWithPartialData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.partialUpdate(patchObject).subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'PATCH' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should return a list of AssetServiceRecord', () => {
      const returnedFromService = { ...requireRestSample };

      const expected = { ...sampleWithRequiredData };

      service.query().subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'GET' });
      req.flush([returnedFromService]);
      httpMock.verify();
      expect(expectedResult).toMatchObject([expected]);
    });

    it('should delete a AssetServiceRecord', () => {
      const expected = true;

      service.delete(123).subscribe(resp => (expectedResult = resp.ok));

      const req = httpMock.expectOne({ method: 'DELETE' });
      req.flush({ status: 200 });
      expect(expectedResult).toBe(expected);
    });

    describe('addAssetServiceRecordToCollectionIfMissing', () => {
      it('should add a AssetServiceRecord to an empty array', () => {
        const assetServiceRecord: IAssetServiceRecord = sampleWithRequiredData;
        expectedResult = service.addAssetServiceRecordToCollectionIfMissing([], assetServiceRecord);
        expect(expectedResult).toHaveLength(1);
        expect(expectedResult).toContain(assetServiceRecord);
      });

      it('should not add a AssetServiceRecord to an array that contains it', () => {
        const assetServiceRecord: IAssetServiceRecord = sampleWithRequiredData;
        const assetServiceRecordCollection: IAssetServiceRecord[] = [
          {
            ...assetServiceRecord,
          },
          sampleWithPartialData,
        ];
        expectedResult = service.addAssetServiceRecordToCollectionIfMissing(assetServiceRecordCollection, assetServiceRecord);
        expect(expectedResult).toHaveLength(2);
      });

      it("should add a AssetServiceRecord to an array that doesn't contain it", () => {
        const assetServiceRecord: IAssetServiceRecord = sampleWithRequiredData;
        const assetServiceRecordCollection: IAssetServiceRecord[] = [sampleWithPartialData];
        expectedResult = service.addAssetServiceRecordToCollectionIfMissing(assetServiceRecordCollection, assetServiceRecord);
        expect(expectedResult).toHaveLength(2);
        expect(expectedResult).toContain(assetServiceRecord);
      });

      it('should add only unique AssetServiceRecord to an array', () => {
        const assetServiceRecordArray: IAssetServiceRecord[] = [sampleWithRequiredData, sampleWithPartialData, sampleWithFullData];
        const assetServiceRecordCollection: IAssetServiceRecord[] = [sampleWithRequiredData];
        expectedResult = service.addAssetServiceRecordToCollectionIfMissing(assetServiceRecordCollection, ...assetServiceRecordArray);
        expect(expectedResult).toHaveLength(3);
      });

      it('should accept varargs', () => {
        const assetServiceRecord: IAssetServiceRecord = sampleWithRequiredData;
        const assetServiceRecord2: IAssetServiceRecord = sampleWithPartialData;
        expectedResult = service.addAssetServiceRecordToCollectionIfMissing([], assetServiceRecord, assetServiceRecord2);
        expect(expectedResult).toHaveLength(2);
        expect(expectedResult).toContain(assetServiceRecord);
        expect(expectedResult).toContain(assetServiceRecord2);
      });

      it('should accept null and undefined values', () => {
        const assetServiceRecord: IAssetServiceRecord = sampleWithRequiredData;
        expectedResult = service.addAssetServiceRecordToCollectionIfMissing([], null, assetServiceRecord, undefined);
        expect(expectedResult).toHaveLength(1);
        expect(expectedResult).toContain(assetServiceRecord);
      });

      it('should return initial array if no AssetServiceRecord is added', () => {
        const assetServiceRecordCollection: IAssetServiceRecord[] = [sampleWithRequiredData];
        expectedResult = service.addAssetServiceRecordToCollectionIfMissing(assetServiceRecordCollection, undefined, null);
        expect(expectedResult).toEqual(assetServiceRecordCollection);
      });
    });

    describe('compareAssetServiceRecord', () => {
      it('should return true if both entities are null', () => {
        const entity1 = null;
        const entity2 = null;

        const compareResult = service.compareAssetServiceRecord(entity1, entity2);

        expect(compareResult).toEqual(true);
      });

      it('should return false if one entity is null', () => {
        const entity1 = { id: 16383 };
        const entity2 = null;

        const compareResult1 = service.compareAssetServiceRecord(entity1, entity2);
        const compareResult2 = service.compareAssetServiceRecord(entity2, entity1);

        expect(compareResult1).toEqual(false);
        expect(compareResult2).toEqual(false);
      });

      it('should return false if primaryKey differs', () => {
        const entity1 = { id: 16383 };
        const entity2 = { id: 23314 };

        const compareResult1 = service.compareAssetServiceRecord(entity1, entity2);
        const compareResult2 = service.compareAssetServiceRecord(entity2, entity1);

        expect(compareResult1).toEqual(false);
        expect(compareResult2).toEqual(false);
      });

      it('should return false if primaryKey matches', () => {
        const entity1 = { id: 16383 };
        const entity2 = { id: 16383 };

        const compareResult1 = service.compareAssetServiceRecord(entity1, entity2);
        const compareResult2 = service.compareAssetServiceRecord(entity2, entity1);

        expect(compareResult1).toEqual(true);
        expect(compareResult2).toEqual(true);
      });
    });
  });

  afterEach(() => {
    httpMock.verify();
  });
});
