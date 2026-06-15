import { Routes } from '@angular/router';

const routes: Routes = [
  {
    path: 'authority',
    data: { pageTitle: 'hospitalAssetApp.adminAuthority.home.title' },
    loadChildren: () => import('./admin/authority/authority.routes'),
  },
  {
    path: 'department',
    data: { pageTitle: 'hospitalAssetApp.department.home.title' },
    loadChildren: () => import('./department/department.routes'),
  },
  {
    path: 'asset-category',
    data: { pageTitle: 'hospitalAssetApp.assetCategory.home.title' },
    loadChildren: () => import('./asset-category/asset-category.routes'),
  },
  {
    path: 'country-of-origin',
    data: { pageTitle: 'hospitalAssetApp.countryOfOrigin.home.title' },
    loadChildren: () => import('./country-of-origin/country-of-origin.routes'),
  },
  {
    path: 'manufacturer',
    data: { pageTitle: 'hospitalAssetApp.manufacturer.home.title' },
    loadChildren: () => import('./manufacturer/manufacturer.routes'),
  },
  {
    path: 'supplier',
    data: { pageTitle: 'hospitalAssetApp.supplier.home.title' },
    loadChildren: () => import('./supplier/supplier.routes'),
  },
  {
    path: 'location',
    data: { pageTitle: 'hospitalAssetApp.location.home.title' },
    loadChildren: () => import('./location/location.routes'),
  },
  {
    path: 'position',
    data: { pageTitle: 'hospitalAssetApp.position.home.title' },
    loadChildren: () => import('./position/position.routes'),
  },
  {
    path: 'employee',
    data: { pageTitle: 'hospitalAssetApp.employee.home.title' },
    loadChildren: () => import('./employee/employee.routes'),
  },
  {
    path: 'asset',
    data: { pageTitle: 'hospitalAssetApp.asset.home.title' },
    loadChildren: () => import('./asset/asset.routes'),
  },
  {
    path: 'asset-service-record',
    data: { pageTitle: 'hospitalAssetApp.assetServiceRecord.home.title' },
    loadChildren: () => import('./asset-service-record/asset-service-record.routes'),
  },
  {
    path: 'transfer-record',
    data: { pageTitle: 'hospitalAssetApp.transferRecord.home.title' },
    loadChildren: () => import('./transfer-record/transfer-record.routes'),
  },
  {
    path: 'inventory-check',
    data: { pageTitle: 'hospitalAssetApp.inventoryCheck.home.title' },
    loadChildren: () => import('./inventory-check/inventory-check.routes'),
  },
  {
    path: 'repair-ticket',
    data: { pageTitle: 'hospitalAssetApp.repairTicket.home.title' },
    loadChildren: () => import('./repair-ticket/repair-ticket.routes'),
  },
  /* jhipster-needle-add-entity-route - JHipster will add entity modules routes here */
];

export default routes;
