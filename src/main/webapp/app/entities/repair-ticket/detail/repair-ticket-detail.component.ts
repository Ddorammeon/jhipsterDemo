import { Component, OnInit, inject, input, signal } from '@angular/core';
import { RouterModule } from '@angular/router';
import { FormsModule } from '@angular/forms';

import SharedModule from 'app/shared/shared.module';
import { FormatMediumDatePipe } from 'app/shared/date';
import { AlertService } from 'app/core/util/alert.service';
import { RepairTicketService } from '../service/repair-ticket.service';
import { IRepairTicket, IRepairTicketAction } from '../repair-ticket.model';

@Component({
  selector: 'jhi-repair-ticket-detail',
  templateUrl: './repair-ticket-detail.component.html',
  imports: [SharedModule, RouterModule, FormatMediumDatePipe, FormsModule],
})
export class RepairTicketDetailComponent implements OnInit {
  repairTicket = input<IRepairTicket | null>(null);
  ticket = signal<IRepairTicket | null>(null);
  actionNote = '';
  needsReplacement = false;

  protected repairTicketService = inject(RepairTicketService);
  protected alertService = inject(AlertService);

  ngOnInit(): void {
    this.ticket.set(this.repairTicket());
  }

  previousState(): void {
    window.history.back();
  }

  reload(updated: IRepairTicket | null): void {
    if (updated) {
      this.ticket.set(updated);
    }
  }

  showWaitingMessage(): boolean {
    return this.ticket()?.workflowPermissions?.waitingForApproval === true;
  }

  canEdit(): boolean {
    return this.hasAction('update');
  }

  canReceive(): boolean {
    return this.hasAction('receive');
  }

  canAssess(): boolean {
    return this.hasAction('assess');
  }

  canApproveFinance(): boolean {
    return this.hasAction('approveFinance');
  }

  canCompleteRepair(): boolean {
    return this.hasAction('completeRepair');
  }

  canSendForAcceptance(): boolean {
    return this.hasAction('sendForAcceptance');
  }

  canAccept(): boolean {
    return this.hasAction('accept');
  }

  canCancel(): boolean {
    return this.hasAction('cancel');
  }

  receive(): void {
    const id = this.ticket()?.id;
    if (id) {
      this.repairTicketService.receive(id).subscribe({
        next: res => this.reload(res.body),
        error: () => this.showAccessError(),
      });
    }
  }

  assess(): void {
    const id = this.ticket()?.id;
    if (id) {
      const action: IRepairTicketAction = { needsReplacement: this.needsReplacement };
      this.repairTicketService.assess(id, action).subscribe({
        next: res => this.reload(res.body),
        error: () => this.showAccessError(),
      });
    }
  }

  approveFinance(): void {
    const id = this.ticket()?.id;
    if (id) {
      this.repairTicketService.approveFinance(id, { financeNote: this.actionNote }).subscribe({
        next: res => this.reload(res.body),
        error: () => this.showAccessError(),
      });
    }
  }

  rejectFinance(): void {
    const id = this.ticket()?.id;
    if (id) {
      this.repairTicketService.rejectFinance(id, { financeNote: this.actionNote }).subscribe({
        next: res => this.reload(res.body),
        error: () => this.showAccessError(),
      });
    }
  }

  completeRepair(): void {
    const id = this.ticket()?.id;
    if (id) {
      this.repairTicketService.completeRepair(id).subscribe({
        next: res => this.reload(res.body),
        error: () => this.showAccessError(),
      });
    }
  }

  sendForAcceptance(): void {
    const id = this.ticket()?.id;
    if (id) {
      this.repairTicketService.sendForAcceptance(id).subscribe({
        next: res => this.reload(res.body),
        error: () => this.showAccessError(),
      });
    }
  }

  accept(): void {
    const id = this.ticket()?.id;
    if (id) {
      this.repairTicketService.accept(id, { acceptanceNote: this.actionNote }).subscribe({
        next: res => this.reload(res.body),
        error: () => this.showAccessError(),
      });
    }
  }

  rejectAcceptance(): void {
    const id = this.ticket()?.id;
    if (id) {
      this.repairTicketService.rejectAcceptance(id, { acceptanceNote: this.actionNote }).subscribe({
        next: res => this.reload(res.body),
        error: () => this.showAccessError(),
      });
    }
  }

  cancel(): void {
    const id = this.ticket()?.id;
    if (id) {
      this.repairTicketService.cancel(id, { acceptanceNote: this.actionNote }).subscribe({
        next: res => this.reload(res.body),
        error: () => this.showAccessError(),
      });
    }
  }

  protected hasAction(action: string): boolean {
    const allowed = this.ticket()?.workflowPermissions?.allowedActions;
    return allowed?.includes(action) ?? false;
  }

  protected showAccessError(): void {
    this.alertService.addAlert({
      type: 'danger',
      translationKey: 'hospitalAssetApp.repairTicket.workflow.accessDenied',
      toast: true,
    });
  }
}
