import { Component, OnInit, inject } from '@angular/core';
import { HttpResponse } from '@angular/common/http';
import { ActivatedRoute } from '@angular/router';
import { Observable } from 'rxjs';
import { finalize, map } from 'rxjs/operators';

import SharedModule from 'app/shared/shared.module';
import { FormsModule, ReactiveFormsModule } from '@angular/forms';

import { AlertError } from 'app/shared/alert/alert-error.model';
import { EventManager, EventWithContent } from 'app/core/util/event-manager.service';
import { DataUtils, FileLoadError } from 'app/core/util/data-util.service';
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
import { AssetStatus } from 'app/entities/enumerations/asset-status.model';
import { AssetService } from '../service/asset.service';
import { IAsset } from '../asset.model';
import { AssetFormGroup, AssetFormService } from './asset-form.service';

@Component({
  selector: 'jhi-asset-update',
  templateUrl: './asset-update.component.html',
  imports: [SharedModule, FormsModule, ReactiveFormsModule],
})
export class AssetUpdateComponent implements OnInit {
  isSaving = false;
  asset: IAsset | null = null;
  assetStatusValues = Object.keys(AssetStatus);

  assetCategoriesSharedCollection: IAssetCategory[] = [];
  departmentsSharedCollection: IDepartment[] = [];
  locationsSharedCollection: ILocation[] = [];
  suppliersSharedCollection: ISupplier[] = [];
  manufacturersSharedCollection: IManufacturer[] = [];
  countryOfOriginsSharedCollection: ICountryOfOrigin[] = [];

  protected dataUtils = inject(DataUtils);
  protected eventManager = inject(EventManager);
  protected assetService = inject(AssetService);
  protected assetFormService = inject(AssetFormService);
  protected assetCategoryService = inject(AssetCategoryService);
  protected departmentService = inject(DepartmentService);
  protected locationService = inject(LocationService);
  protected supplierService = inject(SupplierService);
  protected manufacturerService = inject(ManufacturerService);
  protected countryOfOriginService = inject(CountryOfOriginService);
  protected activatedRoute = inject(ActivatedRoute);

  // eslint-disable-next-line @typescript-eslint/member-ordering
  editForm: AssetFormGroup = this.assetFormService.createAssetFormGroup();

  compareAssetCategory = (o1: IAssetCategory | null, o2: IAssetCategory | null): boolean =>
    this.assetCategoryService.compareAssetCategory(o1, o2);

  compareDepartment = (o1: IDepartment | null, o2: IDepartment | null): boolean => this.departmentService.compareDepartment(o1, o2);

  compareLocation = (o1: ILocation | null, o2: ILocation | null): boolean => this.locationService.compareLocation(o1, o2);

  compareSupplier = (o1: ISupplier | null, o2: ISupplier | null): boolean => this.supplierService.compareSupplier(o1, o2);

  compareManufacturer = (o1: IManufacturer | null, o2: IManufacturer | null): boolean =>
    this.manufacturerService.compareManufacturer(o1, o2);

  compareCountryOfOrigin = (o1: ICountryOfOrigin | null, o2: ICountryOfOrigin | null): boolean =>
    this.countryOfOriginService.compareCountryOfOrigin(o1, o2);

  ngOnInit(): void {
    this.activatedRoute.data.subscribe(({ asset }) => {
      this.asset = asset;
      if (asset) {
        this.updateForm(asset);
      }

      this.loadRelationshipsOptions();
    });
  }

  byteSize(base64String: string): string {
    return this.dataUtils.byteSize(base64String);
  }

  openFile(base64String: string, contentType: string | null | undefined): void {
    this.dataUtils.openFile(base64String, contentType);
  }

  setFileData(event: Event, field: string, isImage: boolean): void {
    this.dataUtils.loadFileToForm(event, this.editForm, field, isImage).subscribe({
      error: (err: FileLoadError) =>
        this.eventManager.broadcast(new EventWithContent<AlertError>('hospitalAssetApp.error', { ...err, key: `error.file.${err.key}` })),
    });
  }

  previousState(): void {
    window.history.back();
  }

  save(): void {
    this.isSaving = true;
    const asset = this.assetFormService.getAsset(this.editForm);
    if (asset.id !== null) {
      this.subscribeToSaveResponse(this.assetService.update(asset));
    } else {
      this.subscribeToSaveResponse(this.assetService.create(asset));
    }
  }

  protected subscribeToSaveResponse(result: Observable<HttpResponse<IAsset>>): void {
    result.pipe(finalize(() => this.onSaveFinalize())).subscribe({
      next: () => this.onSaveSuccess(),
      error: () => this.onSaveError(),
    });
  }

  protected onSaveSuccess(): void {
    this.previousState();
  }

  protected onSaveError(): void {
    // Api for inheritance.
  }

  protected onSaveFinalize(): void {
    this.isSaving = false;
  }

  protected updateForm(asset: IAsset): void {
    this.asset = asset;
    this.assetFormService.resetForm(this.editForm, asset);

    this.assetCategoriesSharedCollection = this.assetCategoryService.addAssetCategoryToCollectionIfMissing<IAssetCategory>(
      this.assetCategoriesSharedCollection,
      asset.category,
    );
    this.departmentsSharedCollection = this.departmentService.addDepartmentToCollectionIfMissing<IDepartment>(
      this.departmentsSharedCollection,
      asset.department,
      asset.managingDepartment,
    );
    this.locationsSharedCollection = this.locationService.addLocationToCollectionIfMissing<ILocation>(
      this.locationsSharedCollection,
      asset.location,
    );
    this.suppliersSharedCollection = this.supplierService.addSupplierToCollectionIfMissing<ISupplier>(
      this.suppliersSharedCollection,
      asset.supplier,
    );
    this.manufacturersSharedCollection = this.manufacturerService.addManufacturerToCollectionIfMissing<IManufacturer>(
      this.manufacturersSharedCollection,
      asset.manufacturer,
    );
    this.countryOfOriginsSharedCollection = this.countryOfOriginService.addCountryOfOriginToCollectionIfMissing<ICountryOfOrigin>(
      this.countryOfOriginsSharedCollection,
      asset.countryOfOrigin,
    );
  }

  protected loadRelationshipsOptions(): void {
    this.assetCategoryService
      .query()
      .pipe(map((res: HttpResponse<IAssetCategory[]>) => res.body ?? []))
      .pipe(
        map((assetCategories: IAssetCategory[]) =>
          this.assetCategoryService.addAssetCategoryToCollectionIfMissing<IAssetCategory>(assetCategories, this.asset?.category),
        ),
      )
      .subscribe((assetCategories: IAssetCategory[]) => (this.assetCategoriesSharedCollection = assetCategories));

    this.departmentService
      .query()
      .pipe(map((res: HttpResponse<IDepartment[]>) => res.body ?? []))
      .pipe(
        map((departments: IDepartment[]) =>
          this.departmentService.addDepartmentToCollectionIfMissing<IDepartment>(
            departments,
            this.asset?.department,
            this.asset?.managingDepartment,
          ),
        ),
      )
      .subscribe((departments: IDepartment[]) => (this.departmentsSharedCollection = departments));

    this.locationService
      .query()
      .pipe(map((res: HttpResponse<ILocation[]>) => res.body ?? []))
      .pipe(
        map((locations: ILocation[]) => this.locationService.addLocationToCollectionIfMissing<ILocation>(locations, this.asset?.location)),
      )
      .subscribe((locations: ILocation[]) => (this.locationsSharedCollection = locations));

    this.supplierService
      .query()
      .pipe(map((res: HttpResponse<ISupplier[]>) => res.body ?? []))
      .pipe(
        map((suppliers: ISupplier[]) => this.supplierService.addSupplierToCollectionIfMissing<ISupplier>(suppliers, this.asset?.supplier)),
      )
      .subscribe((suppliers: ISupplier[]) => (this.suppliersSharedCollection = suppliers));

    this.manufacturerService
      .query()
      .pipe(map((res: HttpResponse<IManufacturer[]>) => res.body ?? []))
      .pipe(
        map((manufacturers: IManufacturer[]) =>
          this.manufacturerService.addManufacturerToCollectionIfMissing<IManufacturer>(manufacturers, this.asset?.manufacturer),
        ),
      )
      .subscribe((manufacturers: IManufacturer[]) => (this.manufacturersSharedCollection = manufacturers));

    this.countryOfOriginService
      .query()
      .pipe(map((res: HttpResponse<ICountryOfOrigin[]>) => res.body ?? []))
      .pipe(
        map((countryOfOrigins: ICountryOfOrigin[]) =>
          this.countryOfOriginService.addCountryOfOriginToCollectionIfMissing<ICountryOfOrigin>(
            countryOfOrigins,
            this.asset?.countryOfOrigin,
          ),
        ),
      )
      .subscribe((countryOfOrigins: ICountryOfOrigin[]) => (this.countryOfOriginsSharedCollection = countryOfOrigins));
  }
}
