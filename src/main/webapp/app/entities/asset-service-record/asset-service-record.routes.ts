import { Routes } from '@angular/router';

import { UserRouteAccessService } from 'app/core/auth/user-route-access.service';
import { ASC } from 'app/config/navigation.constants';
import AssetServiceRecordResolve from './route/asset-service-record-routing-resolve.service';

const assetServiceRecordRoute: Routes = [
  {
    path: '',
    loadComponent: () => import('./list/asset-service-record.component').then(m => m.AssetServiceRecordComponent),
    data: {
      defaultSort: `id,${ASC}`,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/view',
    loadComponent: () => import('./detail/asset-service-record-detail.component').then(m => m.AssetServiceRecordDetailComponent),
    resolve: {
      assetServiceRecord: AssetServiceRecordResolve,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: 'new',
    loadComponent: () => import('./update/asset-service-record-update.component').then(m => m.AssetServiceRecordUpdateComponent),
    resolve: {
      assetServiceRecord: AssetServiceRecordResolve,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/edit',
    loadComponent: () => import('./update/asset-service-record-update.component').then(m => m.AssetServiceRecordUpdateComponent),
    resolve: {
      assetServiceRecord: AssetServiceRecordResolve,
    },
    canActivate: [UserRouteAccessService],
  },
];

export default assetServiceRecordRoute;
