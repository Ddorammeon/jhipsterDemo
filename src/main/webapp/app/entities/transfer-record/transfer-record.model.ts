import dayjs from 'dayjs/esm';
import { IAsset } from 'app/entities/asset/asset.model';
import { IDepartment } from 'app/entities/department/department.model';
import { IEmployee } from 'app/entities/employee/employee.model';

export interface ITransferRecord {
  id: number;
  transferDate?: dayjs.Dayjs | null;
  note?: string | null;
  asset?: Pick<IAsset, 'id' | 'code'> | null;
  fromDepartment?: Pick<IDepartment, 'id' | 'name'> | null;
  toDepartment?: Pick<IDepartment, 'id' | 'name'> | null;
  handledBy?: Pick<IEmployee, 'id' | 'fullName'> | null;
}

export type NewTransferRecord = Omit<ITransferRecord, 'id'> & { id: null };
