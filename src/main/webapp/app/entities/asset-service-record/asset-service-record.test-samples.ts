import dayjs from 'dayjs/esm';

import { IAssetServiceRecord, NewAssetServiceRecord } from './asset-service-record.model';

export const sampleWithRequiredData: IAssetServiceRecord = {
  id: 32731,
  serviceDate: dayjs('2026-06-13'),
  type: 'REPAIR',
};

export const sampleWithPartialData: IAssetServiceRecord = {
  id: 16919,
  serviceDate: dayjs('2026-06-13'),
  type: 'MAINTENANCE',
};

export const sampleWithFullData: IAssetServiceRecord = {
  id: 13642,
  serviceDate: dayjs('2026-06-14'),
  type: 'REPAIR',
  description: '../fake-data/blob/hipster.txt',
  cost: 14119.72,
  nextServiceDate: dayjs('2026-06-14'),
  warrantyClaim: true,
};

export const sampleWithNewData: NewAssetServiceRecord = {
  serviceDate: dayjs('2026-06-13'),
  type: 'REPAIR',
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
