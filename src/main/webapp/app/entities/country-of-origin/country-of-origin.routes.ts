import { Routes } from '@angular/router';

import { UserRouteAccessService } from 'app/core/auth/user-route-access.service';
import { ASC } from 'app/config/navigation.constants';
import CountryOfOriginResolve from './route/country-of-origin-routing-resolve.service';

const countryOfOriginRoute: Routes = [
  {
    path: '',
    loadComponent: () => import('./list/country-of-origin.component').then(m => m.CountryOfOriginComponent),
    data: {
      defaultSort: `id,${ASC}`,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/view',
    loadComponent: () => import('./detail/country-of-origin-detail.component').then(m => m.CountryOfOriginDetailComponent),
    resolve: {
      countryOfOrigin: CountryOfOriginResolve,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: 'new',
    loadComponent: () => import('./update/country-of-origin-update.component').then(m => m.CountryOfOriginUpdateComponent),
    resolve: {
      countryOfOrigin: CountryOfOriginResolve,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/edit',
    loadComponent: () => import('./update/country-of-origin-update.component').then(m => m.CountryOfOriginUpdateComponent),
    resolve: {
      countryOfOrigin: CountryOfOriginResolve,
    },
    canActivate: [UserRouteAccessService],
  },
];

export default countryOfOriginRoute;
