import { Component, OnInit, inject, signal } from '@angular/core';
import { HttpResponse } from '@angular/common/http';
import { ActivatedRoute } from '@angular/router';
import { Observable } from 'rxjs';
import { finalize, map } from 'rxjs/operators';

import SharedModule from 'app/shared/shared.module';
import { FormsModule, ReactiveFormsModule } from '@angular/forms';
import { IAsset } from 'app/entities/asset/asset.model';
import { AssetService } from 'app/entities/asset/service/asset.service';
import { IEmployee } from 'app/entities/employee/employee.model';
import { EmployeeService } from 'app/entities/employee/service/employee.service';
import { RepairTicketService } from '../service/repair-ticket.service';
import { IRepairTicket } from '../repair-ticket.model';
import { RepairTicketFormGroup, RepairTicketFormService } from './repair-ticket-form.service';

@Component({
  selector: 'jhi-repair-ticket-update',
  templateUrl: './repair-ticket-update.component.html',
  imports: [SharedModule, FormsModule, ReactiveFormsModule],
})
export class RepairTicketUpdateComponent implements OnInit {
  isSaving = false;
  repairTicket: IRepairTicket | null = null;
  assetsSharedCollection: IAsset[] = [];
  employeesSharedCollection: IEmployee[] = [];

  protected repairTicketService = inject(RepairTicketService);
  protected repairTicketFormService = inject(RepairTicketFormService);
  protected assetService = inject(AssetService);
  protected employeeService = inject(EmployeeService);
  protected activatedRoute = inject(ActivatedRoute);

  editForm: RepairTicketFormGroup = this.repairTicketFormService.createRepairTicketFormGroup();

  compareAsset = (o1: IAsset | null, o2: IAsset | null): boolean => this.assetService.compareAsset(o1, o2);
  compareEmployee = (o1: IEmployee | null, o2: IEmployee | null): boolean => this.employeeService.compareEmployee(o1, o2);

  ngOnInit(): void {
    this.activatedRoute.data.subscribe(({ repairTicket }) => {
      this.repairTicket = repairTicket;
      if (repairTicket) {
        this.updateForm(repairTicket);
      }
      this.loadRelationshipsOptions();
    });
  }

  previousState(): void {
    window.history.back();
  }

  save(): void {
    this.isSaving = true;
    const repairTicket = this.repairTicketFormService.getRepairTicket(this.editForm);
    const request: Observable<HttpResponse<IRepairTicket>> =
      repairTicket.id !== null ? this.repairTicketService.update(repairTicket) : this.repairTicketService.create(repairTicket);
    request.pipe(finalize(() => (this.isSaving = false))).subscribe({ next: () => this.previousState() });
  }

  protected updateForm(repairTicket: IRepairTicket): void {
    this.repairTicketFormService.resetForm(this.editForm, repairTicket);
    this.assetsSharedCollection = this.assetService.addAssetToCollectionIfMissing(this.assetsSharedCollection, repairTicket.asset);
    this.employeesSharedCollection = this.employeeService.addEmployeeToCollectionIfMissing(
      this.employeesSharedCollection,
      repairTicket.reportedBy,
    );
  }

  protected loadRelationshipsOptions(): void {
    this.assetService
      .query({ size: 1000, eagerload: true })
      .pipe(map((res: HttpResponse<IAsset[]>) => res.body ?? []))
      .subscribe(assets => (this.assetsSharedCollection = assets));

    this.employeeService
      .query()
      .pipe(map((res: HttpResponse<IEmployee[]>) => res.body ?? []))
      .subscribe(employees => (this.employeesSharedCollection = employees));
  }
}
