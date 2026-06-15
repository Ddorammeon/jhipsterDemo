import { Component, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { NgbActiveModal } from '@ng-bootstrap/ng-bootstrap';

import SharedModule from 'app/shared/shared.module';
import { ITEM_DELETED_EVENT } from 'app/config/navigation.constants';
import { IInventoryCheck } from '../inventory-check.model';
import { InventoryCheckService } from '../service/inventory-check.service';

@Component({
  templateUrl: './inventory-check-delete-dialog.component.html',
  imports: [SharedModule, FormsModule],
})
export class InventoryCheckDeleteDialogComponent {
  inventoryCheck?: IInventoryCheck;

  protected inventoryCheckService = inject(InventoryCheckService);
  protected activeModal = inject(NgbActiveModal);

  cancel(): void {
    this.activeModal.dismiss();
  }

  confirmDelete(id: number): void {
    this.inventoryCheckService.delete(id).subscribe(() => {
      this.activeModal.close(ITEM_DELETED_EVENT);
    });
  }
}
