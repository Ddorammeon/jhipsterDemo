import { ComponentFixture, TestBed } from '@angular/core/testing';
import { HttpResponse, provideHttpClient } from '@angular/common/http';
import { FormBuilder } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';
import { Subject, from, of } from 'rxjs';

import { IAsset } from 'app/entities/asset/asset.model';
import { AssetService } from 'app/entities/asset/service/asset.service';
import { IDepartment } from 'app/entities/department/department.model';
import { DepartmentService } from 'app/entities/department/service/department.service';
import { IEmployee } from 'app/entities/employee/employee.model';
import { EmployeeService } from 'app/entities/employee/service/employee.service';
import { ITransferRecord } from '../transfer-record.model';
import { TransferRecordService } from '../service/transfer-record.service';
import { TransferRecordFormService } from './transfer-record-form.service';

import { TransferRecordUpdateComponent } from './transfer-record-update.component';

describe('TransferRecord Management Update Component', () => {
  let comp: TransferRecordUpdateComponent;
  let fixture: ComponentFixture<TransferRecordUpdateComponent>;
  let activatedRoute: ActivatedRoute;
  let transferRecordFormService: TransferRecordFormService;
  let transferRecordService: TransferRecordService;
  let assetService: AssetService;
  let departmentService: DepartmentService;
  let employeeService: EmployeeService;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [TransferRecordUpdateComponent],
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
      .overrideTemplate(TransferRecordUpdateComponent, '')
      .compileComponents();

    fixture = TestBed.createComponent(TransferRecordUpdateComponent);
    activatedRoute = TestBed.inject(ActivatedRoute);
    transferRecordFormService = TestBed.inject(TransferRecordFormService);
    transferRecordService = TestBed.inject(TransferRecordService);
    assetService = TestBed.inject(AssetService);
    departmentService = TestBed.inject(DepartmentService);
    employeeService = TestBed.inject(EmployeeService);

    comp = fixture.componentInstance;
  });

  describe('ngOnInit', () => {
    it('should call Asset query and add missing value', () => {
      const transferRecord: ITransferRecord = { id: 22883 };
      const asset: IAsset = { id: 11379 };
      transferRecord.asset = asset;

      const assetCollection: IAsset[] = [{ id: 11379 }];
      jest.spyOn(assetService, 'query').mockReturnValue(of(new HttpResponse({ body: assetCollection })));
      const additionalAssets = [asset];
      const expectedCollection: IAsset[] = [...additionalAssets, ...assetCollection];
      jest.spyOn(assetService, 'addAssetToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ transferRecord });
      comp.ngOnInit();

      expect(assetService.query).toHaveBeenCalled();
      expect(assetService.addAssetToCollectionIfMissing).toHaveBeenCalledWith(
        assetCollection,
        ...additionalAssets.map(expect.objectContaining),
      );
      expect(comp.assetsSharedCollection).toEqual(expectedCollection);
    });

    it('should call Department query and add missing value', () => {
      const transferRecord: ITransferRecord = { id: 22883 };
      const fromDepartment: IDepartment = { id: 29518 };
      transferRecord.fromDepartment = fromDepartment;
      const toDepartment: IDepartment = { id: 29518 };
      transferRecord.toDepartment = toDepartment;

      const departmentCollection: IDepartment[] = [{ id: 29518 }];
      jest.spyOn(departmentService, 'query').mockReturnValue(of(new HttpResponse({ body: departmentCollection })));
      const additionalDepartments = [fromDepartment, toDepartment];
      const expectedCollection: IDepartment[] = [...additionalDepartments, ...departmentCollection];
      jest.spyOn(departmentService, 'addDepartmentToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ transferRecord });
      comp.ngOnInit();

      expect(departmentService.query).toHaveBeenCalled();
      expect(departmentService.addDepartmentToCollectionIfMissing).toHaveBeenCalledWith(
        departmentCollection,
        ...additionalDepartments.map(expect.objectContaining),
      );
      expect(comp.departmentsSharedCollection).toEqual(expectedCollection);
    });

    it('should call Employee query and add missing value', () => {
      const transferRecord: ITransferRecord = { id: 22883 };
      const handledBy: IEmployee = { id: 1749 };
      transferRecord.handledBy = handledBy;

      const employeeCollection: IEmployee[] = [{ id: 1749 }];
      jest.spyOn(employeeService, 'query').mockReturnValue(of(new HttpResponse({ body: employeeCollection })));
      const additionalEmployees = [handledBy];
      const expectedCollection: IEmployee[] = [...additionalEmployees, ...employeeCollection];
      jest.spyOn(employeeService, 'addEmployeeToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ transferRecord });
      comp.ngOnInit();

      expect(employeeService.query).toHaveBeenCalled();
      expect(employeeService.addEmployeeToCollectionIfMissing).toHaveBeenCalledWith(
        employeeCollection,
        ...additionalEmployees.map(expect.objectContaining),
      );
      expect(comp.employeesSharedCollection).toEqual(expectedCollection);
    });

    it('should update editForm', () => {
      const transferRecord: ITransferRecord = { id: 22883 };
      const asset: IAsset = { id: 11379 };
      transferRecord.asset = asset;
      const fromDepartment: IDepartment = { id: 29518 };
      transferRecord.fromDepartment = fromDepartment;
      const toDepartment: IDepartment = { id: 29518 };
      transferRecord.toDepartment = toDepartment;
      const handledBy: IEmployee = { id: 1749 };
      transferRecord.handledBy = handledBy;

      activatedRoute.data = of({ transferRecord });
      comp.ngOnInit();

      expect(comp.assetsSharedCollection).toContainEqual(asset);
      expect(comp.departmentsSharedCollection).toContainEqual(fromDepartment);
      expect(comp.departmentsSharedCollection).toContainEqual(toDepartment);
      expect(comp.employeesSharedCollection).toContainEqual(handledBy);
      expect(comp.transferRecord).toEqual(transferRecord);
    });
  });

  describe('save', () => {
    it('should call update service on save for existing entity', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<ITransferRecord>>();
      const transferRecord = { id: 15436 };
      jest.spyOn(transferRecordFormService, 'getTransferRecord').mockReturnValue(transferRecord);
      jest.spyOn(transferRecordService, 'update').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ transferRecord });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.next(new HttpResponse({ body: transferRecord }));
      saveSubject.complete();

      // THEN
      expect(transferRecordFormService.getTransferRecord).toHaveBeenCalled();
      expect(comp.previousState).toHaveBeenCalled();
      expect(transferRecordService.update).toHaveBeenCalledWith(expect.objectContaining(transferRecord));
      expect(comp.isSaving).toEqual(false);
    });

    it('should call create service on save for new entity', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<ITransferRecord>>();
      const transferRecord = { id: 15436 };
      jest.spyOn(transferRecordFormService, 'getTransferRecord').mockReturnValue({ id: null });
      jest.spyOn(transferRecordService, 'create').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ transferRecord: null });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.next(new HttpResponse({ body: transferRecord }));
      saveSubject.complete();

      // THEN
      expect(transferRecordFormService.getTransferRecord).toHaveBeenCalled();
      expect(transferRecordService.create).toHaveBeenCalled();
      expect(comp.isSaving).toEqual(false);
      expect(comp.previousState).toHaveBeenCalled();
    });

    it('should set isSaving to false on error', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<ITransferRecord>>();
      const transferRecord = { id: 15436 };
      jest.spyOn(transferRecordService, 'update').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ transferRecord });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.error('This is an error!');

      // THEN
      expect(transferRecordService.update).toHaveBeenCalled();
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

    describe('compareDepartment', () => {
      it('should forward to departmentService', () => {
        const entity = { id: 29518 };
        const entity2 = { id: 15970 };
        jest.spyOn(departmentService, 'compareDepartment');
        comp.compareDepartment(entity, entity2);
        expect(departmentService.compareDepartment).toHaveBeenCalledWith(entity, entity2);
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
