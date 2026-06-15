import { Routes } from '@angular/router';

import { UserRouteAccessService } from 'app/core/auth/user-route-access.service';
import { ASC } from 'app/config/navigation.constants';
import TransferRecordResolve from './route/transfer-record-routing-resolve.service';

const transferRecordRoute: Routes = [
  {
    path: '',
    loadComponent: () => import('./list/transfer-record.component').then(m => m.TransferRecordComponent),
    data: {
      defaultSort: `id,${ASC}`,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/view',
    loadComponent: () => import('./detail/transfer-record-detail.component').then(m => m.TransferRecordDetailComponent),
    resolve: {
      transferRecord: TransferRecordResolve,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: 'new',
    loadComponent: () => import('./update/transfer-record-update.component').then(m => m.TransferRecordUpdateComponent),
    resolve: {
      transferRecord: TransferRecordResolve,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/edit',
    loadComponent: () => import('./update/transfer-record-update.component').then(m => m.TransferRecordUpdateComponent),
    resolve: {
      transferRecord: TransferRecordResolve,
    },
    canActivate: [UserRouteAccessService],
  },
];

export default transferRecordRoute;
