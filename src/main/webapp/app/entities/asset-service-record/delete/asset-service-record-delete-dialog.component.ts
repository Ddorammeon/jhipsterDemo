import { Component, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { NgbActiveModal } from '@ng-bootstrap/ng-bootstrap';

import SharedModule from 'app/shared/shared.module';
import { ITEM_DELETED_EVENT } from 'app/config/navigation.constants';
import { IAssetServiceRecord } from '../asset-service-record.model';
import { AssetServiceRecordService } from '../service/asset-service-record.service';

@Component({
  templateUrl: './asset-service-record-delete-dialog.component.html',
  imports: [SharedModule, FormsModule],
})
export class AssetServiceRecordDeleteDialogComponent {
  assetServiceRecord?: IAssetServiceRecord;

  protected assetServiceRecordService = inject(AssetServiceRecordService);
  protected activeModal = inject(NgbActiveModal);

  cancel(): void {
    this.activeModal.dismiss();
  }

  confirmDelete(id: number): void {
    this.assetServiceRecordService.delete(id).subscribe(() => {
      this.activeModal.close(ITEM_DELETED_EVENT);
    });
  }
}
