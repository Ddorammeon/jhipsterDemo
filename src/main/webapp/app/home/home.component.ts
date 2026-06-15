import { Component, OnDestroy, OnInit, inject, signal } from '@angular/core';
import { Router, RouterModule } from '@angular/router';
import { HttpHeaders, HttpResponse } from '@angular/common/http';
import { Subject, forkJoin, of, Observable } from 'rxjs';
import { catchError, map, takeUntil } from 'rxjs/operators';

import SharedModule from 'app/shared/shared.module';
import { AccountService } from 'app/core/auth/account.service';
import { Account } from 'app/core/auth/account.model';
import { TOTAL_COUNT_RESPONSE_HEADER } from 'app/config/pagination.constants';
import { AssetService } from 'app/entities/asset/service/asset.service';
import { AssetServiceRecordService } from 'app/entities/asset-service-record/service/asset-service-record.service';
import { InventoryCheckService } from 'app/entities/inventory-check/service/inventory-check.service';
import { TransferRecordService } from 'app/entities/transfer-record/service/transfer-record.service';
import { EmployeeService } from 'app/entities/employee/service/employee.service';
import { IAsset } from 'app/entities/asset/asset.model';
import { IAssetServiceRecord } from 'app/entities/asset-service-record/asset-service-record.model';
import { IInventoryCheck } from 'app/entities/inventory-check/inventory-check.model';
import { IEmployee } from 'app/entities/employee/employee.model';
import { FormatMediumDatePipe } from 'app/shared/date';

type DashboardStats = {
  totalAssets: number;
  inUse: number;
  maintenance: number;
  broken: number;
  available: number;
};

@Component({
  selector: 'jhi-home',
  templateUrl: './home.component.html',
  styleUrl: './home.component.scss',
  imports: [SharedModule, RouterModule, FormatMediumDatePipe],
})
export default class HomeComponent implements OnInit, OnDestroy {
  account = signal<Account | null>(null);
  loading = signal(true);
  stats = signal<DashboardStats>({ totalAssets: 0, inUse: 0, maintenance: 0, broken: 0, available: 0 });
  maintenanceAssets = signal<IAsset[]>([]);
  brokenAssets = signal<IAsset[]>([]);
  recentServices = signal<IAssetServiceRecord[]>([]);
  pendingInventory = signal<IInventoryCheck[]>([]);
  currentEmployee = signal<IEmployee | null>(null);

  private readonly destroy$ = new Subject<void>();
  private readonly accountService = inject(AccountService);
  private readonly router = inject(Router);
  private readonly assetService = inject(AssetService);
  private readonly assetServiceRecordService = inject(AssetServiceRecordService);
  private readonly inventoryCheckService = inject(InventoryCheckService);
  private readonly transferRecordService = inject(TransferRecordService);
  private readonly employeeService = inject(EmployeeService);

  ngOnInit(): void {
    this.accountService
      .getAuthenticationState()
      .pipe(takeUntil(this.destroy$))
      .subscribe(account => {
        this.account.set(account);
        if (account) {
          this.loadDashboard(account);
        } else {
          this.loading.set(false);
        }
      });
  }

  login(): void {
    this.router.navigate(['/login']);
  }

  statusClass(status: string | null | undefined): string {
    if (!status) return 'status-badge';
    return `status-badge status-${status.toLowerCase()}`;
  }

  ngOnDestroy(): void {
    this.destroy$.next();
    this.destroy$.complete();
  }

  private loadDashboard(account: Account): void {
    this.loading.set(true);

    forkJoin({
      total: this.countAssets(),
      inUse: this.countAssets({ 'status.equals': 'IN_USE' }),
      maintenance: this.countAssets({ 'status.equals': 'MAINTENANCE' }),
      broken: this.countAssets({ 'status.equals': 'BROKEN' }),
      available: this.countAssets({ 'status.equals': 'AVAILABLE' }),
      maintenanceList: this.assetService.query({ page: 0, size: 5, sort: ['id,desc'], 'status.equals': 'MAINTENANCE' }),
      brokenList: this.assetService.query({ page: 0, size: 5, sort: ['id,desc'], 'status.equals': 'BROKEN' }),
      services: this.assetServiceRecordService.query({ page: 0, size: 5, sort: ['serviceDate,desc'] }),
      inventory: this.inventoryCheckService.query({ page: 0, size: 20, sort: ['checkDate,desc'] }),
      transfers: this.transferRecordService.query({ page: 0, size: 1, sort: ['transferDate,desc'] }),
      employees: this.employeeService.query({ page: 0, size: 50, sort: ['id,asc'] }),
    })
      .pipe(takeUntil(this.destroy$))
      .subscribe({
        next: result => {
          this.stats.set({
            totalAssets: result.total,
            inUse: result.inUse,
            maintenance: result.maintenance,
            broken: result.broken,
            available: result.available,
          });
          this.maintenanceAssets.set(result.maintenanceList.body ?? []);
          this.brokenAssets.set(result.brokenList.body ?? []);
          this.recentServices.set(result.services.body ?? []);
          this.pendingInventory.set((result.inventory.body ?? []).filter(c => c.result && c.result !== 'MATCHED').slice(0, 5));
          this.currentEmployee.set((result.employees.body ?? []).find(e => e.user?.login === account.login) ?? null);
          this.loading.set(false);
        },
        error: () => this.loading.set(false),
      });
  }

  private countAssets(filters: Record<string, string> = {}): Observable<number> {
    return this.assetService.query({ page: 0, size: 1, ...filters }).pipe(
      map((res: HttpResponse<IAsset[]>) => this.extractTotal(res.headers)),
      catchError(() => of(0)),
    );
  }

  private extractTotal(headers: HttpHeaders): number {
    return Number(headers.get(TOTAL_COUNT_RESPONSE_HEADER) ?? 0);
  }
}
