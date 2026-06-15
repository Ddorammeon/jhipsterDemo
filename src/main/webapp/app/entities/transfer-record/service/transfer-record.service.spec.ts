import { TestBed } from '@angular/core/testing';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { provideHttpClient } from '@angular/common/http';

import { DATE_FORMAT } from 'app/config/input.constants';
import { ITransferRecord } from '../transfer-record.model';
import { sampleWithFullData, sampleWithNewData, sampleWithPartialData, sampleWithRequiredData } from '../transfer-record.test-samples';

import { RestTransferRecord, TransferRecordService } from './transfer-record.service';

const requireRestSample: RestTransferRecord = {
  ...sampleWithRequiredData,
  transferDate: sampleWithRequiredData.transferDate?.format(DATE_FORMAT),
};

describe('TransferRecord Service', () => {
  let service: TransferRecordService;
  let httpMock: HttpTestingController;
  let expectedResult: ITransferRecord | ITransferRecord[] | boolean | null;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    expectedResult = null;
    service = TestBed.inject(TransferRecordService);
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

    it('should create a TransferRecord', () => {
      const transferRecord = { ...sampleWithNewData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.create(transferRecord).subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'POST' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should update a TransferRecord', () => {
      const transferRecord = { ...sampleWithRequiredData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.update(transferRecord).subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'PUT' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should partial update a TransferRecord', () => {
      const patchObject = { ...sampleWithPartialData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.partialUpdate(patchObject).subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'PATCH' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should return a list of TransferRecord', () => {
      const returnedFromService = { ...requireRestSample };

      const expected = { ...sampleWithRequiredData };

      service.query().subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'GET' });
      req.flush([returnedFromService]);
      httpMock.verify();
      expect(expectedResult).toMatchObject([expected]);
    });

    it('should delete a TransferRecord', () => {
      const expected = true;

      service.delete(123).subscribe(resp => (expectedResult = resp.ok));

      const req = httpMock.expectOne({ method: 'DELETE' });
      req.flush({ status: 200 });
      expect(expectedResult).toBe(expected);
    });

    describe('addTransferRecordToCollectionIfMissing', () => {
      it('should add a TransferRecord to an empty array', () => {
        const transferRecord: ITransferRecord = sampleWithRequiredData;
        expectedResult = service.addTransferRecordToCollectionIfMissing([], transferRecord);
        expect(expectedResult).toHaveLength(1);
        expect(expectedResult).toContain(transferRecord);
      });

      it('should not add a TransferRecord to an array that contains it', () => {
        const transferRecord: ITransferRecord = sampleWithRequiredData;
        const transferRecordCollection: ITransferRecord[] = [
          {
            ...transferRecord,
          },
          sampleWithPartialData,
        ];
        expectedResult = service.addTransferRecordToCollectionIfMissing(transferRecordCollection, transferRecord);
        expect(expectedResult).toHaveLength(2);
      });

      it("should add a TransferRecord to an array that doesn't contain it", () => {
        const transferRecord: ITransferRecord = sampleWithRequiredData;
        const transferRecordCollection: ITransferRecord[] = [sampleWithPartialData];
        expectedResult = service.addTransferRecordToCollectionIfMissing(transferRecordCollection, transferRecord);
        expect(expectedResult).toHaveLength(2);
        expect(expectedResult).toContain(transferRecord);
      });

      it('should add only unique TransferRecord to an array', () => {
        const transferRecordArray: ITransferRecord[] = [sampleWithRequiredData, sampleWithPartialData, sampleWithFullData];
        const transferRecordCollection: ITransferRecord[] = [sampleWithRequiredData];
        expectedResult = service.addTransferRecordToCollectionIfMissing(transferRecordCollection, ...transferRecordArray);
        expect(expectedResult).toHaveLength(3);
      });

      it('should accept varargs', () => {
        const transferRecord: ITransferRecord = sampleWithRequiredData;
        const transferRecord2: ITransferRecord = sampleWithPartialData;
        expectedResult = service.addTransferRecordToCollectionIfMissing([], transferRecord, transferRecord2);
        expect(expectedResult).toHaveLength(2);
        expect(expectedResult).toContain(transferRecord);
        expect(expectedResult).toContain(transferRecord2);
      });

      it('should accept null and undefined values', () => {
        const transferRecord: ITransferRecord = sampleWithRequiredData;
        expectedResult = service.addTransferRecordToCollectionIfMissing([], null, transferRecord, undefined);
        expect(expectedResult).toHaveLength(1);
        expect(expectedResult).toContain(transferRecord);
      });

      it('should return initial array if no TransferRecord is added', () => {
        const transferRecordCollection: ITransferRecord[] = [sampleWithRequiredData];
        expectedResult = service.addTransferRecordToCollectionIfMissing(transferRecordCollection, undefined, null);
        expect(expectedResult).toEqual(transferRecordCollection);
      });
    });

    describe('compareTransferRecord', () => {
      it('should return true if both entities are null', () => {
        const entity1 = null;
        const entity2 = null;

        const compareResult = service.compareTransferRecord(entity1, entity2);

        expect(compareResult).toEqual(true);
      });

      it('should return false if one entity is null', () => {
        const entity1 = { id: 15436 };
        const entity2 = null;

        const compareResult1 = service.compareTransferRecord(entity1, entity2);
        const compareResult2 = service.compareTransferRecord(entity2, entity1);

        expect(compareResult1).toEqual(false);
        expect(compareResult2).toEqual(false);
      });

      it('should return false if primaryKey differs', () => {
        const entity1 = { id: 15436 };
        const entity2 = { id: 22883 };

        const compareResult1 = service.compareTransferRecord(entity1, entity2);
        const compareResult2 = service.compareTransferRecord(entity2, entity1);

        expect(compareResult1).toEqual(false);
        expect(compareResult2).toEqual(false);
      });

      it('should return false if primaryKey matches', () => {
        const entity1 = { id: 15436 };
        const entity2 = { id: 15436 };

        const compareResult1 = service.compareTransferRecord(entity1, entity2);
        const compareResult2 = service.compareTransferRecord(entity2, entity1);

        expect(compareResult1).toEqual(true);
        expect(compareResult2).toEqual(true);
      });
    });
  });

  afterEach(() => {
    httpMock.verify();
  });
});
