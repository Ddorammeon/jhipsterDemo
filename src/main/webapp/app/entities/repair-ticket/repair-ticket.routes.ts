import { Routes } from '@angular/router';
import { UserRouteAccessService } from 'app/core/auth/user-route-access.service';
import { ASC } from 'app/config/navigation.constants';
import RepairTicketResolve from './route/repair-ticket-routing-resolve.service';

const repairTicketRoute: Routes = [
  {
    path: '',
    loadComponent: () => import('./list/repair-ticket.component').then(m => m.RepairTicketComponent),
    data: { defaultSort: `id,${ASC}` },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/view',
    loadComponent: () => import('./detail/repair-ticket-detail.component').then(m => m.RepairTicketDetailComponent),
    resolve: { repairTicket: RepairTicketResolve },
    canActivate: [UserRouteAccessService],
  },
  {
    path: 'new',
    loadComponent: () => import('./update/repair-ticket-update.component').then(m => m.RepairTicketUpdateComponent),
    resolve: { repairTicket: RepairTicketResolve },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/edit',
    loadComponent: () => import('./update/repair-ticket-update.component').then(m => m.RepairTicketUpdateComponent),
    resolve: { repairTicket: RepairTicketResolve },
    canActivate: [UserRouteAccessService],
  },
];

export default repairTicketRoute;
