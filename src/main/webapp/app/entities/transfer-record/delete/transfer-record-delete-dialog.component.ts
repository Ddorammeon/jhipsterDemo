import { Component, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { NgbActiveModal } from '@ng-bootstrap/ng-bootstrap';

import SharedModule from 'app/shared/shared.module';
import { ITEM_DELETED_EVENT } from 'app/config/navigation.constants';
import { ITransferRecord } from '../transfer-record.model';
import { TransferRecordService } from '../service/transfer-record.service';

@Component({
  templateUrl: './transfer-record-delete-dialog.component.html',
  imports: [SharedModule, FormsModule],
})
export class TransferRecordDeleteDialogComponent {
  transferRecord?: ITransferRecord;

  protected transferRecordService = inject(TransferRecordService);
  protected activeModal = inject(NgbActiveModal);

  cancel(): void {
    this.activeModal.dismiss();
  }

  confirmDelete(id: number): void {
    this.transferRecordService.delete(id).subscribe(() => {
      this.activeModal.close(ITEM_DELETED_EVENT);
    });
  }
}
