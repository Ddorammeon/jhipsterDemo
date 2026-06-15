import { Routes } from '@angular/router';

import { UserRouteAccessService } from 'app/core/auth/user-route-access.service';
import { ASC } from 'app/config/navigation.constants';
import AssetResolve from './route/asset-routing-resolve.service';

const assetRoute: Routes = [
  {
    path: '',
    loadComponent: () => import('./list/asset.component').then(m => m.AssetComponent),
    data: {
      defaultSort: `id,${ASC}`,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/view',
    loadComponent: () => import('./detail/asset-detail.component').then(m => m.AssetDetailComponent),
    resolve: {
      asset: AssetResolve,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: 'new',
    loadComponent: () => import('./update/asset-update.component').then(m => m.AssetUpdateComponent),
    resolve: {
      asset: AssetResolve,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/edit',
    loadComponent: () => import('./update/asset-update.component').then(m => m.AssetUpdateComponent),
    resolve: {
      asset: AssetResolve,
    },
    canActivate: [UserRouteAccessService],
  },
];

export default assetRoute;
