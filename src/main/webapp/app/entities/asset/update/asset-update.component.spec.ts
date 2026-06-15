import { ComponentFixture, TestBed } from '@angular/core/testing';
import { HttpResponse, provideHttpClient } from '@angular/common/http';
import { FormBuilder } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';
import { Subject, from, of } from 'rxjs';

import { IAssetCategory } from 'app/entities/asset-category/asset-category.model';
import { AssetCategoryService } from 'app/entities/asset-category/service/asset-category.service';
import { IDepartment } from 'app/entities/department/department.model';
import { DepartmentService } from 'app/entities/department/service/department.service';
import { ILocation } from 'app/entities/location/location.model';
import { LocationService } from 'app/entities/location/service/location.service';
import { ISupplier } from 'app/entities/supplier/supplier.model';
import { SupplierService } from 'app/entities/supplier/service/supplier.service';
import { IManufacturer } from 'app/entities/manufacturer/manufacturer.model';
import { ManufacturerService } from 'app/entities/manufacturer/service/manufacturer.service';
import { ICountryOfOrigin } from 'app/entities/country-of-origin/country-of-origin.model';
import { CountryOfOriginService } from 'app/entities/country-of-origin/service/country-of-origin.service';
import { IAsset } from '../asset.model';
import { AssetService } from '../service/asset.service';
import { AssetFormService } from './asset-form.service';

import { AssetUpdateComponent } from './asset-update.component';

describe('Asset Management Update Component', () => {
  let comp: AssetUpdateComponent;
  let fixture: ComponentFixture<AssetUpdateComponent>;
  let activatedRoute: ActivatedRoute;
  let assetFormService: AssetFormService;
  let assetService: AssetService;
  let assetCategoryService: AssetCategoryService;
  let departmentService: DepartmentService;
  let locationService: LocationService;
  let supplierService: SupplierService;
  let manufacturerService: ManufacturerService;
  let countryOfOriginService: CountryOfOriginService;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [AssetUpdateComponent],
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
      .overrideTemplate(AssetUpdateComponent, '')
      .compileComponents();

    fixture = TestBed.createComponent(AssetUpdateComponent);
    activatedRoute = TestBed.inject(ActivatedRoute);
    assetFormService = TestBed.inject(AssetFormService);
    assetService = TestBed.inject(AssetService);
    assetCategoryService = TestBed.inject(AssetCategoryService);
    departmentService = TestBed.inject(DepartmentService);
    locationService = TestBed.inject(LocationService);
    supplierService = TestBed.inject(SupplierService);
    manufacturerService = TestBed.inject(ManufacturerService);
    countryOfOriginService = TestBed.inject(CountryOfOriginService);

    comp = fixture.componentInstance;
  });

  describe('ngOnInit', () => {
    it('should call AssetCategory query and add missing value', () => {
      const asset: IAsset = { id: 17131 };
      const category: IAssetCategory = { id: 8038 };
      asset.category = category;

      const assetCategoryCollection: IAssetCategory[] = [{ id: 8038 }];
      jest.spyOn(assetCategoryService, 'query').mockReturnValue(of(new HttpResponse({ body: assetCategoryCollection })));
      const additionalAssetCategories = [category];
      const expectedCollection: IAssetCategory[] = [...additionalAssetCategories, ...assetCategoryCollection];
      jest.spyOn(assetCategoryService, 'addAssetCategoryToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ asset });
      comp.ngOnInit();

      expect(assetCategoryService.query).toHaveBeenCalled();
      expect(assetCategoryService.addAssetCategoryToCollectionIfMissing).toHaveBeenCalledWith(
        assetCategoryCollection,
        ...additionalAssetCategories.map(expect.objectContaining),
      );
      expect(comp.assetCategoriesSharedCollection).toEqual(expectedCollection);
    });

    it('should call Department query and add missing value', () => {
      const asset: IAsset = { id: 17131 };
      const department: IDepartment = { id: 29518 };
      asset.department = department;

      const departmentCollection: IDepartment[] = [{ id: 29518 }];
      jest.spyOn(departmentService, 'query').mockReturnValue(of(new HttpResponse({ body: departmentCollection })));
      const additionalDepartments = [department];
      const expectedCollection: IDepartment[] = [...additionalDepartments, ...departmentCollection];
      jest.spyOn(departmentService, 'addDepartmentToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ asset });
      comp.ngOnInit();

      expect(departmentService.query).toHaveBeenCalled();
      expect(departmentService.addDepartmentToCollectionIfMissing).toHaveBeenCalledWith(
        departmentCollection,
        ...additionalDepartments.map(expect.objectContaining),
      );
      expect(comp.departmentsSharedCollection).toEqual(expectedCollection);
    });

    it('should call Location query and add missing value', () => {
      const asset: IAsset = { id: 17131 };
      const location: ILocation = { id: 8454 };
      asset.location = location;

      const locationCollection: ILocation[] = [{ id: 8454 }];
      jest.spyOn(locationService, 'query').mockReturnValue(of(new HttpResponse({ body: locationCollection })));
      const additionalLocations = [location];
      const expectedCollection: ILocation[] = [...additionalLocations, ...locationCollection];
      jest.spyOn(locationService, 'addLocationToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ asset });
      comp.ngOnInit();

      expect(locationService.query).toHaveBeenCalled();
      expect(locationService.addLocationToCollectionIfMissing).toHaveBeenCalledWith(
        locationCollection,
        ...additionalLocations.map(expect.objectContaining),
      );
      expect(comp.locationsSharedCollection).toEqual(expectedCollection);
    });

    it('should call Supplier query and add missing value', () => {
      const asset: IAsset = { id: 17131 };
      const supplier: ISupplier = { id: 28889 };
      asset.supplier = supplier;

      const supplierCollection: ISupplier[] = [{ id: 28889 }];
      jest.spyOn(supplierService, 'query').mockReturnValue(of(new HttpResponse({ body: supplierCollection })));
      const additionalSuppliers = [supplier];
      const expectedCollection: ISupplier[] = [...additionalSuppliers, ...supplierCollection];
      jest.spyOn(supplierService, 'addSupplierToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ asset });
      comp.ngOnInit();

      expect(supplierService.query).toHaveBeenCalled();
      expect(supplierService.addSupplierToCollectionIfMissing).toHaveBeenCalledWith(
        supplierCollection,
        ...additionalSuppliers.map(expect.objectContaining),
      );
      expect(comp.suppliersSharedCollection).toEqual(expectedCollection);
    });

    it('should call Manufacturer query and add missing value', () => {
      const asset: IAsset = { id: 17131 };
      const manufacturer: IManufacturer = { id: 7851 };
      asset.manufacturer = manufacturer;

      const manufacturerCollection: IManufacturer[] = [{ id: 7851 }];
      jest.spyOn(manufacturerService, 'query').mockReturnValue(of(new HttpResponse({ body: manufacturerCollection })));
      const additionalManufacturers = [manufacturer];
      const expectedCollection: IManufacturer[] = [...additionalManufacturers, ...manufacturerCollection];
      jest.spyOn(manufacturerService, 'addManufacturerToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ asset });
      comp.ngOnInit();

      expect(manufacturerService.query).toHaveBeenCalled();
      expect(manufacturerService.addManufacturerToCollectionIfMissing).toHaveBeenCalledWith(
        manufacturerCollection,
        ...additionalManufacturers.map(expect.objectContaining),
      );
      expect(comp.manufacturersSharedCollection).toEqual(expectedCollection);
    });

    it('should call CountryOfOrigin query and add missing value', () => {
      const asset: IAsset = { id: 17131 };
      const countryOfOrigin: ICountryOfOrigin = { id: 6884 };
      asset.countryOfOrigin = countryOfOrigin;

      const countryOfOriginCollection: ICountryOfOrigin[] = [{ id: 6884 }];
      jest.spyOn(countryOfOriginService, 'query').mockReturnValue(of(new HttpResponse({ body: countryOfOriginCollection })));
      const additionalCountryOfOrigins = [countryOfOrigin];
      const expectedCollection: ICountryOfOrigin[] = [...additionalCountryOfOrigins, ...countryOfOriginCollection];
      jest.spyOn(countryOfOriginService, 'addCountryOfOriginToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ asset });
      comp.ngOnInit();

      expect(countryOfOriginService.query).toHaveBeenCalled();
      expect(countryOfOriginService.addCountryOfOriginToCollectionIfMissing).toHaveBeenCalledWith(
        countryOfOriginCollection,
        ...additionalCountryOfOrigins.map(expect.objectContaining),
      );
      expect(comp.countryOfOriginsSharedCollection).toEqual(expectedCollection);
    });

    it('should update editForm', () => {
      const asset: IAsset = { id: 17131 };
      const category: IAssetCategory = { id: 8038 };
      asset.category = category;
      const department: IDepartment = { id: 29518 };
      asset.department = department;
      const location: ILocation = { id: 8454 };
      asset.location = location;
      const supplier: ISupplier = { id: 28889 };
      asset.supplier = supplier;
      const manufacturer: IManufacturer = { id: 7851 };
      asset.manufacturer = manufacturer;
      const countryOfOrigin: ICountryOfOrigin = { id: 6884 };
      asset.countryOfOrigin = countryOfOrigin;

      activatedRoute.data = of({ asset });
      comp.ngOnInit();

      expect(comp.assetCategoriesSharedCollection).toContainEqual(category);
      expect(comp.departmentsSharedCollection).toContainEqual(department);
      expect(comp.locationsSharedCollection).toContainEqual(location);
      expect(comp.suppliersSharedCollection).toContainEqual(supplier);
      expect(comp.manufacturersSharedCollection).toContainEqual(manufacturer);
      expect(comp.countryOfOriginsSharedCollection).toContainEqual(countryOfOrigin);
      expect(comp.asset).toEqual(asset);
    });
  });

  describe('save', () => {
    it('should call update service on save for existing entity', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<IAsset>>();
      const asset = { id: 11379 };
      jest.spyOn(assetFormService, 'getAsset').mockReturnValue(asset);
      jest.spyOn(assetService, 'update').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ asset });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.next(new HttpResponse({ body: asset }));
      saveSubject.complete();

      // THEN
      expect(assetFormService.getAsset).toHaveBeenCalled();
      expect(comp.previousState).toHaveBeenCalled();
      expect(assetService.update).toHaveBeenCalledWith(expect.objectContaining(asset));
      expect(comp.isSaving).toEqual(false);
    });

    it('should call create service on save for new entity', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<IAsset>>();
      const asset = { id: 11379 };
      jest.spyOn(assetFormService, 'getAsset').mockReturnValue({ id: null });
      jest.spyOn(assetService, 'create').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ asset: null });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.next(new HttpResponse({ body: asset }));
      saveSubject.complete();

      // THEN
      expect(assetFormService.getAsset).toHaveBeenCalled();
      expect(assetService.create).toHaveBeenCalled();
      expect(comp.isSaving).toEqual(false);
      expect(comp.previousState).toHaveBeenCalled();
    });

    it('should set isSaving to false on error', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<IAsset>>();
      const asset = { id: 11379 };
      jest.spyOn(assetService, 'update').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ asset });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.error('This is an error!');

      // THEN
      expect(assetService.update).toHaveBeenCalled();
      expect(comp.isSaving).toEqual(false);
      expect(comp.previousState).not.toHaveBeenCalled();
    });
  });

  describe('Compare relationships', () => {
    describe('compareAssetCategory', () => {
      it('should forward to assetCategoryService', () => {
        const entity = { id: 8038 };
        const entity2 = { id: 25378 };
        jest.spyOn(assetCategoryService, 'compareAssetCategory');
        comp.compareAssetCategory(entity, entity2);
        expect(assetCategoryService.compareAssetCategory).toHaveBeenCalledWith(entity, entity2);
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

    describe('compareLocation', () => {
      it('should forward to locationService', () => {
        const entity = { id: 8454 };
        const entity2 = { id: 13013 };
        jest.spyOn(locationService, 'compareLocation');
        comp.compareLocation(entity, entity2);
        expect(locationService.compareLocation).toHaveBeenCalledWith(entity, entity2);
      });
    });

    describe('compareSupplier', () => {
      it('should forward to supplierService', () => {
        const entity = { id: 28889 };
        const entity2 = { id: 5063 };
        jest.spyOn(supplierService, 'compareSupplier');
        comp.compareSupplier(entity, entity2);
        expect(supplierService.compareSupplier).toHaveBeenCalledWith(entity, entity2);
      });
    });

    describe('compareManufacturer', () => {
      it('should forward to manufacturerService', () => {
        const entity = { id: 7851 };
        const entity2 = { id: 13084 };
        jest.spyOn(manufacturerService, 'compareManufacturer');
        comp.compareManufacturer(entity, entity2);
        expect(manufacturerService.compareManufacturer).toHaveBeenCalledWith(entity, entity2);
      });
    });

    describe('compareCountryOfOrigin', () => {
      it('should forward to countryOfOriginService', () => {
        const entity = { id: 6884 };
        const entity2 = { id: 23533 };
        jest.spyOn(countryOfOriginService, 'compareCountryOfOrigin');
        comp.compareCountryOfOrigin(entity, entity2);
        expect(countryOfOriginService.compareCountryOfOrigin).toHaveBeenCalledWith(entity, entity2);
      });
    });
  });
});
