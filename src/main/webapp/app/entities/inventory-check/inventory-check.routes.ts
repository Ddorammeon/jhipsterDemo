import { Routes } from '@angular/router';

import { UserRouteAccessService } from 'app/core/auth/user-route-access.service';
import { ASC } from 'app/config/navigation.constants';
import InventoryCheckResolve from './route/inventory-check-routing-resolve.service';

const inventoryCheckRoute: Routes = [
  {
    path: '',
    loadComponent: () => import('./list/inventory-check.component').then(m => m.InventoryCheckComponent),
    data: {
      defaultSort: `id,${ASC}`,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/view',
    loadComponent: () => import('./detail/inventory-check-detail.component').then(m => m.InventoryCheckDetailComponent),
    resolve: {
      inventoryCheck: InventoryCheckResolve,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: 'new',
    loadComponent: () => import('./update/inventory-check-update.component').then(m => m.InventoryCheckUpdateComponent),
    resolve: {
      inventoryCheck: InventoryCheckResolve,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/edit',
    loadComponent: () => import('./update/inventory-check-update.component').then(m => m.InventoryCheckUpdateComponent),
    resolve: {
      inventoryCheck: InventoryCheckResolve,
    },
    canActivate: [UserRouteAccessService],
  },
];

export default inventoryCheckRoute;
