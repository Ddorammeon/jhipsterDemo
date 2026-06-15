import { TestBed } from '@angular/core/testing';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { provideHttpClient } from '@angular/common/http';

import { DATE_FORMAT } from 'app/config/input.constants';
import { IInventoryCheck } from '../inventory-check.model';
import { sampleWithFullData, sampleWithNewData, sampleWithPartialData, sampleWithRequiredData } from '../inventory-check.test-samples';

import { InventoryCheckService, RestInventoryCheck } from './inventory-check.service';

const requireRestSample: RestInventoryCheck = {
  ...sampleWithRequiredData,
  checkDate: sampleWithRequiredData.checkDate?.format(DATE_FORMAT),
};

describe('InventoryCheck Service', () => {
  let service: InventoryCheckService;
  let httpMock: HttpTestingController;
  let expectedResult: IInventoryCheck | IInventoryCheck[] | boolean | null;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    expectedResult = null;
    service = TestBed.inject(InventoryCheckService);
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

    it('should create a InventoryCheck', () => {
      const inventoryCheck = { ...sampleWithNewData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.create(inventoryCheck).subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'POST' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should update a InventoryCheck', () => {
      const inventoryCheck = { ...sampleWithRequiredData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.update(inventoryCheck).subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'PUT' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should partial update a InventoryCheck', () => {
      const patchObject = { ...sampleWithPartialData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.partialUpdate(patchObject).subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'PATCH' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should return a list of InventoryCheck', () => {
      const returnedFromService = { ...requireRestSample };

      const expected = { ...sampleWithRequiredData };

      service.query().subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'GET' });
      req.flush([returnedFromService]);
      httpMock.verify();
      expect(expectedResult).toMatchObject([expected]);
    });

    it('should delete a InventoryCheck', () => {
      const expected = true;

      service.delete(123).subscribe(resp => (expectedResult = resp.ok));

      const req = httpMock.expectOne({ method: 'DELETE' });
      req.flush({ status: 200 });
      expect(expectedResult).toBe(expected);
    });

    describe('addInventoryCheckToCollectionIfMissing', () => {
      it('should add a InventoryCheck to an empty array', () => {
        const inventoryCheck: IInventoryCheck = sampleWithRequiredData;
        expectedResult = service.addInventoryCheckToCollectionIfMissing([], inventoryCheck);
        expect(expectedResult).toHaveLength(1);
        expect(expectedResult).toContain(inventoryCheck);
      });

      it('should not add a InventoryCheck to an array that contains it', () => {
        const inventoryCheck: IInventoryCheck = sampleWithRequiredData;
        const inventoryCheckCollection: IInventoryCheck[] = [
          {
            ...inventoryCheck,
          },
          sampleWithPartialData,
        ];
        expectedResult = service.addInventoryCheckToCollectionIfMissing(inventoryCheckCollection, inventoryCheck);
        expect(expectedResult).toHaveLength(2);
      });

      it("should add a InventoryCheck to an array that doesn't contain it", () => {
        const inventoryCheck: IInventoryCheck = sampleWithRequiredData;
        const inventoryCheckCollection: IInventoryCheck[] = [sampleWithPartialData];
        expectedResult = service.addInventoryCheckToCollectionIfMissing(inventoryCheckCollection, inventoryCheck);
        expect(expectedResult).toHaveLength(2);
        expect(expectedResult).toContain(inventoryCheck);
      });

      it('should add only unique InventoryCheck to an array', () => {
        const inventoryCheckArray: IInventoryCheck[] = [sampleWithRequiredData, sampleWithPartialData, sampleWithFullData];
        const inventoryCheckCollection: IInventoryCheck[] = [sampleWithRequiredData];
        expectedResult = service.addInventoryCheckToCollectionIfMissing(inventoryCheckCollection, ...inventoryCheckArray);
        expect(expectedResult).toHaveLength(3);
      });

      it('should accept varargs', () => {
        const inventoryCheck: IInventoryCheck = sampleWithRequiredData;
        const inventoryCheck2: IInventoryCheck = sampleWithPartialData;
        expectedResult = service.addInventoryCheckToCollectionIfMissing([], inventoryCheck, inventoryCheck2);
        expect(expectedResult).toHaveLength(2);
        expect(expectedResult).toContain(inventoryCheck);
        expect(expectedResult).toContain(inventoryCheck2);
      });

      it('should accept null and undefined values', () => {
        const inventoryCheck: IInventoryCheck = sampleWithRequiredData;
        expectedResult = service.addInventoryCheckToCollectionIfMissing([], null, inventoryCheck, undefined);
        expect(expectedResult).toHaveLength(1);
        expect(expectedResult).toContain(inventoryCheck);
      });

      it('should return initial array if no InventoryCheck is added', () => {
        const inventoryCheckCollection: IInventoryCheck[] = [sampleWithRequiredData];
        expectedResult = service.addInventoryCheckToCollectionIfMissing(inventoryCheckCollection, undefined, null);
        expect(expectedResult).toEqual(inventoryCheckCollection);
      });
    });

    describe('compareInventoryCheck', () => {
      it('should return true if both entities are null', () => {
        const entity1 = null;
        const entity2 = null;

        const compareResult = service.compareInventoryCheck(entity1, entity2);

        expect(compareResult).toEqual(true);
      });

      it('should return false if one entity is null', () => {
        const entity1 = { id: 25286 };
        const entity2 = null;

        const compareResult1 = service.compareInventoryCheck(entity1, entity2);
        const compareResult2 = service.compareInventoryCheck(entity2, entity1);

        expect(compareResult1).toEqual(false);
        expect(compareResult2).toEqual(false);
      });

      it('should return false if primaryKey differs', () => {
        const entity1 = { id: 25286 };
        const entity2 = { id: 14894 };

        const compareResult1 = service.compareInventoryCheck(entity1, entity2);
        const compareResult2 = service.compareInventoryCheck(entity2, entity1);

        expect(compareResult1).toEqual(false);
        expect(compareResult2).toEqual(false);
      });

      it('should return false if primaryKey matches', () => {
        const entity1 = { id: 25286 };
        const entity2 = { id: 25286 };

        const compareResult1 = service.compareInventoryCheck(entity1, entity2);
        const compareResult2 = service.compareInventoryCheck(entity2, entity1);

        expect(compareResult1).toEqual(true);
        expect(compareResult2).toEqual(true);
      });
    });
  });

  afterEach(() => {
    httpMock.verify();
  });
});
