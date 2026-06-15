import dayjs from 'dayjs/esm';

import { IAsset, NewAsset } from './asset.model';

export const sampleWithRequiredData: IAsset = {
  id: 23742,
  code: 'whenever voluminous',
  name: 'on',
  originalCost: 18543.65,
  status: 'MAINTENANCE',
};

export const sampleWithPartialData: IAsset = {
  id: 29280,
  code: 'apud how',
  name: 'if',
  serialNumber: 'issue',
  originalCost: 19764.03,
  status: 'AVAILABLE',
  note: '../fake-data/blob/hipster.txt',
};

export const sampleWithFullData: IAsset = {
  id: 28327,
  code: 'mostly smug out',
  name: 'discourse frightened morbidity',
  serialNumber: 'readily yuck',
  model: 'trustworthy longboat',
  purchaseDate: dayjs('2026-06-14'),
  warrantyUntil: dayjs('2026-06-14'),
  originalCost: 21450.55,
  currentValue: 31237.17,
  status: 'IN_USE',
  note: '../fake-data/blob/hipster.txt',
};

export const sampleWithNewData: NewAsset = {
  code: 'below',
  name: 'fiercely',
  originalCost: 1465.7,
  status: 'AVAILABLE',
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
