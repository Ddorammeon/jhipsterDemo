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
import { IInventoryCheck } from '../inventory-check.model';
import { InventoryCheckService } from '../service/inventory-check.service';
import { InventoryCheckFormService } from './inventory-check-form.service';

import { InventoryCheckUpdateComponent } from './inventory-check-update.component';

describe('InventoryCheck Management Update Component', () => {
  let comp: InventoryCheckUpdateComponent;
  let fixture: ComponentFixture<InventoryCheckUpdateComponent>;
  let activatedRoute: ActivatedRoute;
  let inventoryCheckFormService: InventoryCheckFormService;
  let inventoryCheckService: InventoryCheckService;
  let assetService: AssetService;
  let departmentService: DepartmentService;
  let employeeService: EmployeeService;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [InventoryCheckUpdateComponent],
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
      .overrideTemplate(InventoryCheckUpdateComponent, '')
      .compileComponents();

    fixture = TestBed.createComponent(InventoryCheckUpdateComponent);
    activatedRoute = TestBed.inject(ActivatedRoute);
    inventoryCheckFormService = TestBed.inject(InventoryCheckFormService);
    inventoryCheckService = TestBed.inject(InventoryCheckService);
    assetService = TestBed.inject(AssetService);
    departmentService = TestBed.inject(DepartmentService);
    employeeService = TestBed.inject(EmployeeService);

    comp = fixture.componentInstance;
  });

  describe('ngOnInit', () => {
    it('should call Asset query and add missing value', () => {
      const inventoryCheck: IInventoryCheck = { id: 14894 };
      const asset: IAsset = { id: 11379 };
      inventoryCheck.asset = asset;

      const assetCollection: IAsset[] = [{ id: 11379 }];
      jest.spyOn(assetService, 'query').mockReturnValue(of(new HttpResponse({ body: assetCollection })));
      const additionalAssets = [asset];
      const expectedCollection: IAsset[] = [...additionalAssets, ...assetCollection];
      jest.spyOn(assetService, 'addAssetToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ inventoryCheck });
      comp.ngOnInit();

      expect(assetService.query).toHaveBeenCalled();
      expect(assetService.addAssetToCollectionIfMissing).toHaveBeenCalledWith(
        assetCollection,
        ...additionalAssets.map(expect.objectContaining),
      );
      expect(comp.assetsSharedCollection).toEqual(expectedCollection);
    });

    it('should call Department query and add missing value', () => {
      const inventoryCheck: IInventoryCheck = { id: 14894 };
      const department: IDepartment = { id: 29518 };
      inventoryCheck.department = department;

      const departmentCollection: IDepartment[] = [{ id: 29518 }];
      jest.spyOn(departmentService, 'query').mockReturnValue(of(new HttpResponse({ body: departmentCollection })));
      const additionalDepartments = [department];
      const expectedCollection: IDepartment[] = [...additionalDepartments, ...departmentCollection];
      jest.spyOn(departmentService, 'addDepartmentToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ inventoryCheck });
      comp.ngOnInit();

      expect(departmentService.query).toHaveBeenCalled();
      expect(departmentService.addDepartmentToCollectionIfMissing).toHaveBeenCalledWith(
        departmentCollection,
        ...additionalDepartments.map(expect.objectContaining),
      );
      expect(comp.departmentsSharedCollection).toEqual(expectedCollection);
    });

    it('should call Employee query and add missing value', () => {
      const inventoryCheck: IInventoryCheck = { id: 14894 };
      const checkedBy: IEmployee = { id: 1749 };
      inventoryCheck.checkedBy = checkedBy;

      const employeeCollection: IEmployee[] = [{ id: 1749 }];
      jest.spyOn(employeeService, 'query').mockReturnValue(of(new HttpResponse({ body: employeeCollection })));
      const additionalEmployees = [checkedBy];
      const expectedCollection: IEmployee[] = [...additionalEmployees, ...employeeCollection];
      jest.spyOn(employeeService, 'addEmployeeToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ inventoryCheck });
      comp.ngOnInit();

      expect(employeeService.query).toHaveBeenCalled();
      expect(employeeService.addEmployeeToCollectionIfMissing).toHaveBeenCalledWith(
        employeeCollection,
        ...additionalEmployees.map(expect.objectContaining),
      );
      expect(comp.employeesSharedCollection).toEqual(expectedCollection);
    });

    it('should update editForm', () => {
      const inventoryCheck: IInventoryCheck = { id: 14894 };
      const asset: IAsset = { id: 11379 };
      inventoryCheck.asset = asset;
      const department: IDepartment = { id: 29518 };
      inventoryCheck.department = department;
      const checkedBy: IEmployee = { id: 1749 };
      inventoryCheck.checkedBy = checkedBy;

      activatedRoute.data = of({ inventoryCheck });
      comp.ngOnInit();

      expect(comp.assetsSharedCollection).toContainEqual(asset);
      expect(comp.departmentsSharedCollection).toContainEqual(department);
      expect(comp.employeesSharedCollection).toContainEqual(checkedBy);
      expect(comp.inventoryCheck).toEqual(inventoryCheck);
    });
  });

  describe('save', () => {
    it('should call update service on save for existing entity', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<IInventoryCheck>>();
      const inventoryCheck = { id: 25286 };
      jest.spyOn(inventoryCheckFormService, 'getInventoryCheck').mockReturnValue(inventoryCheck);
      jest.spyOn(inventoryCheckService, 'update').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ inventoryCheck });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.next(new HttpResponse({ body: inventoryCheck }));
      saveSubject.complete();

      // THEN
      expect(inventoryCheckFormService.getInventoryCheck).toHaveBeenCalled();
      expect(comp.previousState).toHaveBeenCalled();
      expect(inventoryCheckService.update).toHaveBeenCalledWith(expect.objectContaining(inventoryCheck));
      expect(comp.isSaving).toEqual(false);
    });

    it('should call create service on save for new entity', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<IInventoryCheck>>();
      const inventoryCheck = { id: 25286 };
      jest.spyOn(inventoryCheckFormService, 'getInventoryCheck').mockReturnValue({ id: null });
      jest.spyOn(inventoryCheckService, 'create').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ inventoryCheck: null });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.next(new HttpResponse({ body: inventoryCheck }));
      saveSubject.complete();

      // THEN
      expect(inventoryCheckFormService.getInventoryCheck).toHaveBeenCalled();
      expect(inventoryCheckService.create).toHaveBeenCalled();
      expect(comp.isSaving).toEqual(false);
      expect(comp.previousState).toHaveBeenCalled();
    });

    it('should set isSaving to false on error', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<IInventoryCheck>>();
      const inventoryCheck = { id: 25286 };
      jest.spyOn(inventoryCheckService, 'update').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ inventoryCheck });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.error('This is an error!');

      // THEN
      expect(inventoryCheckService.update).toHaveBeenCalled();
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
