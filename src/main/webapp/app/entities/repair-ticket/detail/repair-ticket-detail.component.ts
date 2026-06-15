import { Component, OnInit, inject, input, signal } from '@angular/core';
import { RouterModule } from '@angular/router';
import { FormsModule } from '@angular/forms';

import SharedModule from 'app/shared/shared.module';
import { FormatMediumDatePipe } from 'app/shared/date';
import { RepairTicketStatus } from 'app/entities/enumerations/repair-ticket-status.model';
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

  canReceive(): boolean {
    return this.ticket()?.status === RepairTicketStatus.CREATED;
  }

  canAssess(): boolean {
    return this.ticket()?.status === RepairTicketStatus.RECEIVED;
  }

  canApproveFinance(): boolean {
    return this.ticket()?.status === RepairTicketStatus.PENDING_FINANCE;
  }

  canCompleteRepair(): boolean {
    const status = this.ticket()?.status;
    return (
      status === RepairTicketStatus.IN_REPAIR ||
      status === RepairTicketStatus.ACCEPTANCE_FAILED ||
      status === RepairTicketStatus.FINANCE_REJECTED
    );
  }

  canSendForAcceptance(): boolean {
    return this.ticket()?.status === RepairTicketStatus.REPAIR_COMPLETED;
  }

  canAccept(): boolean {
    return this.ticket()?.status === RepairTicketStatus.PENDING_ACCEPTANCE;
  }

  canCancel(): boolean {
    const status = this.ticket()?.status;
    return status !== RepairTicketStatus.COMPLETED && status !== RepairTicketStatus.CANCELLED;
  }

  receive(): void {
    const id = this.ticket()?.id;
    if (id) {
      this.repairTicketService.receive(id).subscribe({ next: res => this.reload(res.body) });
    }
  }

  assess(): void {
    const id = this.ticket()?.id;
    if (id) {
      const action: IRepairTicketAction = { needsReplacement: this.needsReplacement };
      this.repairTicketService.assess(id, action).subscribe({ next: res => this.reload(res.body) });
    }
  }

  approveFinance(): void {
    const id = this.ticket()?.id;
    if (id) {
      this.repairTicketService.approveFinance(id, { financeNote: this.actionNote }).subscribe({ next: res => this.reload(res.body) });
    }
  }

  rejectFinance(): void {
    const id = this.ticket()?.id;
    if (id) {
      this.repairTicketService.rejectFinance(id, { financeNote: this.actionNote }).subscribe({ next: res => this.reload(res.body) });
    }
  }

  completeRepair(): void {
    const id = this.ticket()?.id;
    if (id) {
      this.repairTicketService.completeRepair(id).subscribe({ next: res => this.reload(res.body) });
    }
  }

  sendForAcceptance(): void {
    const id = this.ticket()?.id;
    if (id) {
      this.repairTicketService.sendForAcceptance(id).subscribe({ next: res => this.reload(res.body) });
    }
  }

  accept(): void {
    const id = this.ticket()?.id;
    if (id) {
      this.repairTicketService.accept(id, { acceptanceNote: this.actionNote }).subscribe({ next: res => this.reload(res.body) });
    }
  }

  rejectAcceptance(): void {
    const id = this.ticket()?.id;
    if (id) {
      this.repairTicketService.rejectAcceptance(id, { acceptanceNote: this.actionNote }).subscribe({ next: res => this.reload(res.body) });
    }
  }

  cancel(): void {
    const id = this.ticket()?.id;
    if (id) {
      this.repairTicketService.cancel(id, { acceptanceNote: this.actionNote }).subscribe({ next: res => this.reload(res.body) });
    }
  }
}
