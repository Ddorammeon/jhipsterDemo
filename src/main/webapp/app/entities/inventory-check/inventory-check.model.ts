import dayjs from 'dayjs/esm';
import { IAsset } from 'app/entities/asset/asset.model';
import { IDepartment } from 'app/entities/department/department.model';
import { IEmployee } from 'app/entities/employee/employee.model';
import { InventoryResult } from 'app/entities/enumerations/inventory-result.model';

export interface IInventoryCheck {
  id: number;
  checkDate?: dayjs.Dayjs | null;
  result?: keyof typeof InventoryResult | null;
  note?: string | null;
  asset?: Pick<IAsset, 'id' | 'code'> | null;
  department?: Pick<IDepartment, 'id' | 'name'> | null;
  checkedBy?: Pick<IEmployee, 'id' | 'fullName'> | null;
}

export type NewInventoryCheck = Omit<IInventoryCheck, 'id'> & { id: null };
