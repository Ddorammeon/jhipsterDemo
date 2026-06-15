import { Component, OnInit, inject } from '@angular/core';
import { HttpResponse } from '@angular/common/http';
import { ActivatedRoute } from '@angular/router';
import { Observable } from 'rxjs';
import { finalize, map } from 'rxjs/operators';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { DestroyRef } from '@angular/core';

import SharedModule from 'app/shared/shared.module';
import { FormsModule, ReactiveFormsModule } from '@angular/forms';

import { AlertError } from 'app/shared/alert/alert-error.model';
import { EventManager, EventWithContent } from 'app/core/util/event-manager.service';
import { DataUtils, FileLoadError } from 'app/core/util/data-util.service';
import { IAsset } from 'app/entities/asset/asset.model';
import { AssetService } from 'app/entities/asset/service/asset.service';
import { IDepartment } from 'app/entities/department/department.model';
import { DepartmentService } from 'app/entities/department/service/department.service';
import { IEmployee } from 'app/entities/employee/employee.model';
import { EmployeeService } from 'app/entities/employee/service/employee.service';
import { TransferRecordService } from '../service/transfer-record.service';
import { ITransferRecord } from '../transfer-record.model';
import { TransferRecordFormGroup, TransferRecordFormService } from './transfer-record-form.service';

@Component({
  selector: 'jhi-transfer-record-update',
  templateUrl: './transfer-record-update.component.html',
  imports: [SharedModule, FormsModule, ReactiveFormsModule],
})
export class TransferRecordUpdateComponent implements OnInit {
  isSaving = false;
  transferRecord: ITransferRecord | null = null;

  assetsSharedCollection: IAsset[] = [];
  departmentsSharedCollection: IDepartment[] = [];
  employeesSharedCollection: IEmployee[] = [];

  protected dataUtils = inject(DataUtils);
  protected eventManager = inject(EventManager);
  protected transferRecordService = inject(TransferRecordService);
  protected transferRecordFormService = inject(TransferRecordFormService);
  protected assetService = inject(AssetService);
  protected departmentService = inject(DepartmentService);
  protected employeeService = inject(EmployeeService);
  protected activatedRoute = inject(ActivatedRoute);
  private destroyRef = inject(DestroyRef);

  // eslint-disable-next-line @typescript-eslint/member-ordering
  editForm: TransferRecordFormGroup = this.transferRecordFormService.createTransferRecordFormGroup();

  compareAsset = (o1: IAsset | null, o2: IAsset | null): boolean => this.assetService.compareAsset(o1, o2);

  compareDepartment = (o1: IDepartment | null, o2: IDepartment | null): boolean => this.departmentService.compareDepartment(o1, o2);

  compareEmployee = (o1: IEmployee | null, o2: IEmployee | null): boolean => this.employeeService.compareEmployee(o1, o2);

  ngOnInit(): void {
    this.activatedRoute.data.subscribe(({ transferRecord }) => {
      this.transferRecord = transferRecord;
      if (transferRecord) {
        this.updateForm(transferRecord);
      }

      this.loadRelationshipsOptions();
    });

    this.editForm
      .get('asset')
      ?.valueChanges.pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe(asset => this.onAssetSelected(asset ?? null));
  }

  onAssetSelected(asset: Pick<IAsset, 'id' | 'code'> | null): void {
    if (!asset?.id) {
      return;
    }
    this.assetService.find(asset.id).subscribe({
      next: (res: HttpResponse<IAsset>) => {
        const fullAsset = res.body;
        if (fullAsset?.department) {
          this.editForm.patchValue({ fromDepartment: fullAsset.department });
          this.editForm.get('fromDepartment')?.disable();
          this.departmentsSharedCollection = this.departmentService.addDepartmentToCollectionIfMissing<IDepartment>(
            this.departmentsSharedCollection,
            fullAsset.department,
          );
        }
      },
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
    const transferRecord = this.transferRecordFormService.getTransferRecord(this.editForm);
    if (transferRecord.id !== null) {
      this.subscribeToSaveResponse(this.transferRecordService.update(transferRecord));
    } else {
      this.subscribeToSaveResponse(this.transferRecordService.create(transferRecord));
    }
  }

  protected subscribeToSaveResponse(result: Observable<HttpResponse<ITransferRecord>>): void {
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

  protected updateForm(transferRecord: ITransferRecord): void {
    this.transferRecord = transferRecord;
    this.transferRecordFormService.resetForm(this.editForm, transferRecord);

    this.assetsSharedCollection = this.assetService.addAssetToCollectionIfMissing<IAsset>(
      this.assetsSharedCollection,
      transferRecord.asset,
    );
    this.departmentsSharedCollection = this.departmentService.addDepartmentToCollectionIfMissing<IDepartment>(
      this.departmentsSharedCollection,
      transferRecord.fromDepartment,
      transferRecord.toDepartment,
    );
    this.employeesSharedCollection = this.employeeService.addEmployeeToCollectionIfMissing<IEmployee>(
      this.employeesSharedCollection,
      transferRecord.handledBy,
    );
  }

  protected loadRelationshipsOptions(): void {
    this.assetService
      .query({ size: 1000, eagerload: true })
      .pipe(map((res: HttpResponse<IAsset[]>) => res.body ?? []))
      .pipe(map((assets: IAsset[]) => this.assetService.addAssetToCollectionIfMissing<IAsset>(assets, this.transferRecord?.asset)))
      .subscribe((assets: IAsset[]) => (this.assetsSharedCollection = assets));

    this.departmentService
      .query()
      .pipe(map((res: HttpResponse<IDepartment[]>) => res.body ?? []))
      .pipe(
        map((departments: IDepartment[]) =>
          this.departmentService.addDepartmentToCollectionIfMissing<IDepartment>(
            departments,
            this.transferRecord?.fromDepartment,
            this.transferRecord?.toDepartment,
          ),
        ),
      )
      .subscribe((departments: IDepartment[]) => (this.departmentsSharedCollection = departments));

    this.employeeService
      .query()
      .pipe(map((res: HttpResponse<IEmployee[]>) => res.body ?? []))
      .pipe(
        map((employees: IEmployee[]) =>
          this.employeeService.addEmployeeToCollectionIfMissing<IEmployee>(employees, this.transferRecord?.handledBy),
        ),
      )
      .subscribe((employees: IEmployee[]) => (this.employeesSharedCollection = employees));
  }
}
