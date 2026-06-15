import { ComponentFixture, TestBed } from '@angular/core/testing';
import { HttpResponse, provideHttpClient } from '@angular/common/http';
import { FormBuilder } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';
import { Subject, from, of } from 'rxjs';

import { IAsset } from 'app/entities/asset/asset.model';
import { AssetService } from 'app/entities/asset/service/asset.service';
import { IEmployee } from 'app/entities/employee/employee.model';
import { EmployeeService } from 'app/entities/employee/service/employee.service';
import { IAssetServiceRecord } from '../asset-service-record.model';
import { AssetServiceRecordService } from '../service/asset-service-record.service';
import { AssetServiceRecordFormService } from './asset-service-record-form.service';

import { AssetServiceRecordUpdateComponent } from './asset-service-record-update.component';

describe('AssetServiceRecord Management Update Component', () => {
  let comp: AssetServiceRecordUpdateComponent;
  let fixture: ComponentFixture<AssetServiceRecordUpdateComponent>;
  let activatedRoute: ActivatedRoute;
  let assetServiceRecordFormService: AssetServiceRecordFormService;
  let assetServiceRecordService: AssetServiceRecordService;
  let assetService: AssetService;
  let employeeService: EmployeeService;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [AssetServiceRecordUpdateComponent],
      providers: [
        provideHttpClient(),
        FormBuilder,
        {
          provide: ActivatedRoute,
          useValue: {
            params: from([{}]),
          },
        },
      ],
    })
      .overrideTemplate(AssetServiceRecordUpdateComponent, '')
      .compileComponents();

    fixture = TestBed.createComponent(AssetServiceRecordUpdateComponent);
    activatedRoute = TestBed.inject(ActivatedRoute);
    assetServiceRecordFormService = TestBed.inject(AssetServiceRecordFormService);
    assetServiceRecordService = TestBed.inject(AssetServiceRecordService);
    assetService = TestBed.inject(AssetService);
    employeeService = TestBed.inject(EmployeeService);

    comp = fixture.componentInstance;
  });

  describe('ngOnInit', () => {
    it('should call Asset query and add missing value', () => {
      const assetServiceRecord: IAssetServiceRecord = { id: 23314 };
      const asset: IAsset = { id: 11379 };
      assetServiceRecord.asset = asset;

      const assetCollection: IAsset[] = [{ id: 11379 }];
      jest.spyOn(assetService, 'query').mockReturnValue(of(new HttpResponse({ body: assetCollection })));
      const additionalAssets = [asset];
      const expectedCollection: IAsset[] = [...additionalAssets, ...assetCollection];
      jest.spyOn(assetService, 'addAssetToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ assetServiceRecord });
      comp.ngOnInit();

      expect(assetService.query).toHaveBeenCalled();
      expect(assetService.addAssetToCollectionIfMissing).toHaveBeenCalledWith(
        assetCollection,
        ...additionalAssets.map(expect.objectContaining),
      );
      expect(comp.assetsSharedCollection).toEqual(expectedCollection);
    });

    it('should call Employee query and add missing value', () => {
      const assetServiceRecord: IAssetServiceRecord = { id: 23314 };
      const performedBy: IEmployee = { id: 1749 };
      assetServiceRecord.performedBy = performedBy;

      const employeeCollection: IEmployee[] = [{ id: 1749 }];
      jest.spyOn(employeeService, 'query').mockReturnValue(of(new HttpResponse({ body: employeeCollection })));
      const additionalEmployees = [performedBy];
      const expectedCollection: IEmployee[] = [...additionalEmployees, ...employeeCollection];
      jest.spyOn(employeeService, 'addEmployeeToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ assetServiceRecord });
      comp.ngOnInit();

      expect(employeeService.query).toHaveBeenCalled();
      expect(employeeService.addEmployeeToCollectionIfMissing).toHaveBeenCalledWith(
        employeeCollection,
        ...additionalEmployees.map(expect.objectContaining),
      );
      expect(comp.employeesSharedCollection).toEqual(expectedCollection);
    });

    it('should update editForm', () => {
      const assetServiceRecord: IAssetServiceRecord = { id: 23314 };
      const asset: IAsset = { id: 11379 };
      assetServiceRecord.asset = asset;
      const performedBy: IEmployee = { id: 1749 };
      assetServiceRecord.performedBy = performedBy;

      activatedRoute.data = of({ assetServiceRecord });
      comp.ngOnInit();

      expect(comp.assetsSharedCollection).toContainEqual(asset);
      expect(comp.employeesSharedCollection).toContainEqual(performedBy);
      expect(comp.assetServiceRecord).toEqual(assetServiceRecord);
    });
  });

  describe('save', () => {
    it('should call update service on save for existing entity', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<IAssetServiceRecord>>();
      const assetServiceRecord = { id: 16383 };
      jest.spyOn(assetServiceRecordFormService, 'getAssetServiceRecord').mockReturnValue(assetServiceRecord);
      jest.spyOn(assetServiceRecordService, 'update').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ assetServiceRecord });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.next(new HttpResponse({ body: assetServiceRecord }));
      saveSubject.complete();

      // THEN
      expect(assetServiceRecordFormService.getAssetServiceRecord).toHaveBeenCalled();
      expect(comp.previousState).toHaveBeenCalled();
      expect(assetServiceRecordService.update).toHaveBeenCalledWith(expect.objectContaining(assetServiceRecord));
      expect(comp.isSaving).toEqual(false);
    });

    it('should call create service on save for new entity', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<IAssetServiceRecord>>();
      const assetServiceRecord = { id: 16383 };
      jest.spyOn(assetServiceRecordFormService, 'getAssetServiceRecord').mockReturnValue({ id: null });
      jest.spyOn(assetServiceRecordService, 'create').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ assetServiceRecord: null });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.next(new HttpResponse({ body: assetServiceRecord }));
      saveSubject.complete();

      // THEN
      expect(assetServiceRecordFormService.getAssetServiceRecord).toHaveBeenCalled();
      expect(assetServiceRecordService.create).toHaveBeenCalled();
      expect(comp.isSaving).toEqual(false);
      expect(comp.previousState).toHaveBeenCalled();
    });

    it('should set isSaving to false on error', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<IAssetServiceRecord>>();
      const assetServiceRecord = { id: 16383 };
      jest.spyOn(assetServiceRecordService, 'update').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ assetServiceRecord });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.error('This is an error!');

      // THEN
      expect(assetServiceRecordService.update).toHaveBeenCalled();
      expect(comp.isSaving).toEqual(false);
      expect(comp.previousState).not.toHaveBeenCalled();
    });
  });

  describe('Compare relationships', () => {
    describe('compareAsset', () => {
      it('should forward to assetService', () => {
        const entity = { id: 11379 };
        const entity2 = { id: 17131 };
        jest.spyOn(assetService, 'compareAsset');
        comp.compareAsset(entity, entity2);
        expect(assetService.compareAsset).toHaveBeenCalledWith(entity, entity2);
      });
    });

    describe('compareEmployee', () => {
      it('should forward to employeeService', () => {
        const entity = { id: 1749 };
        const entity2 = { id: 1545 };
        jest.spyOn(employeeService, 'compareEmployee');
        comp.compareEmployee(entity, entity2);
        expect(employeeService.compareEmployee).toHaveBeenCalledWith(entity, entity2);
      });
    });
  });
});
