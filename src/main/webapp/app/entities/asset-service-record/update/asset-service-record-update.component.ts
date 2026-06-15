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
import { IAsset } from 'app/entities/asset/asset.model';
import { AssetService } from 'app/entities/asset/service/asset.service';
import { IEmployee } from 'app/entities/employee/employee.model';
import { EmployeeService } from 'app/entities/employee/service/employee.service';
import { ServiceRecordType } from 'app/entities/enumerations/service-record-type.model';
import { AssetServiceRecordService } from '../service/asset-service-record.service';
import { IAssetServiceRecord } from '../asset-service-record.model';
import { AssetServiceRecordFormGroup, AssetServiceRecordFormService } from './asset-service-record-form.service';

@Component({
  selector: 'jhi-asset-service-record-update',
  templateUrl: './asset-service-record-update.component.html',
  imports: [SharedModule, FormsModule, ReactiveFormsModule],
})
export class AssetServiceRecordUpdateComponent implements OnInit {
  isSaving = false;
  assetServiceRecord: IAssetServiceRecord | null = null;
  serviceRecordTypeValues = Object.keys(ServiceRecordType);

  assetsSharedCollection: IAsset[] = [];
  employeesSharedCollection: IEmployee[] = [];

  protected dataUtils = inject(DataUtils);
  protected eventManager = inject(EventManager);
  protected assetServiceRecordService = inject(AssetServiceRecordService);
  protected assetServiceRecordFormService = inject(AssetServiceRecordFormService);
  protected assetService = inject(AssetService);
  protected employeeService = inject(EmployeeService);
  protected activatedRoute = inject(ActivatedRoute);

  // eslint-disable-next-line @typescript-eslint/member-ordering
  editForm: AssetServiceRecordFormGroup = this.assetServiceRecordFormService.createAssetServiceRecordFormGroup();

  compareAsset = (o1: IAsset | null, o2: IAsset | null): boolean => this.assetService.compareAsset(o1, o2);

  compareEmployee = (o1: IEmployee | null, o2: IEmployee | null): boolean => this.employeeService.compareEmployee(o1, o2);

  ngOnInit(): void {
    this.activatedRoute.data.subscribe(({ assetServiceRecord }) => {
      this.assetServiceRecord = assetServiceRecord;
      if (assetServiceRecord) {
        this.updateForm(assetServiceRecord);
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
    const assetServiceRecord = this.assetServiceRecordFormService.getAssetServiceRecord(this.editForm);
    if (assetServiceRecord.id !== null) {
      this.subscribeToSaveResponse(this.assetServiceRecordService.update(assetServiceRecord));
    } else {
      this.subscribeToSaveResponse(this.assetServiceRecordService.create(assetServiceRecord));
    }
  }

  protected subscribeToSaveResponse(result: Observable<HttpResponse<IAssetServiceRecord>>): void {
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

  protected updateForm(assetServiceRecord: IAssetServiceRecord): void {
    this.assetServiceRecord = assetServiceRecord;
    this.assetServiceRecordFormService.resetForm(this.editForm, assetServiceRecord);

    this.assetsSharedCollection = this.assetService.addAssetToCollectionIfMissing<IAsset>(
      this.assetsSharedCollection,
      assetServiceRecord.asset,
    );
    this.employeesSharedCollection = this.employeeService.addEmployeeToCollectionIfMissing<IEmployee>(
      this.employeesSharedCollection,
      assetServiceRecord.performedBy,
    );
  }

  protected loadRelationshipsOptions(): void {
    this.assetService
      .query()
      .pipe(map((res: HttpResponse<IAsset[]>) => res.body ?? []))
      .pipe(map((assets: IAsset[]) => this.assetService.addAssetToCollectionIfMissing<IAsset>(assets, this.assetServiceRecord?.asset)))
      .subscribe((assets: IAsset[]) => (this.assetsSharedCollection = assets));

    this.employeeService
      .query()
      .pipe(map((res: HttpResponse<IEmployee[]>) => res.body ?? []))
      .pipe(
        map((employees: IEmployee[]) =>
          this.employeeService.addEmployeeToCollectionIfMissing<IEmployee>(employees, this.assetServiceRecord?.performedBy),
        ),
      )
      .subscribe((employees: IEmployee[]) => (this.employeesSharedCollection = employees));
  }
}
