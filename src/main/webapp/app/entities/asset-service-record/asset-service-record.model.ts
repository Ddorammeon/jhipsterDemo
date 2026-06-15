import dayjs from 'dayjs/esm';
import { IAsset } from 'app/entities/asset/asset.model';
import { IEmployee } from 'app/entities/employee/employee.model';
import { ServiceRecordType } from 'app/entities/enumerations/service-record-type.model';

export interface IAssetServiceRecord {
  id: number;
  serviceDate?: dayjs.Dayjs | null;
  type?: keyof typeof ServiceRecordType | null;
  description?: string | null;
  cost?: number | null;
  nextServiceDate?: dayjs.Dayjs | null;
  warrantyClaim?: boolean | null;
  asset?: Pick<IAsset, 'id' | 'code'> | null;
  performedBy?: Pick<IEmployee, 'id' | 'fullName'> | null;
}

export type NewAssetServiceRecord = Omit<IAssetServiceRecord, 'id'> & { id: null };
