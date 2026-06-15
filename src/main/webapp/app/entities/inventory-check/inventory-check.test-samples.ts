import dayjs from 'dayjs/esm';

import { IInventoryCheck, NewInventoryCheck } from './inventory-check.model';

export const sampleWithRequiredData: IInventoryCheck = {
  id: 4833,
  checkDate: dayjs('2026-06-14'),
  result: 'MISSING',
};

export const sampleWithPartialData: IInventoryCheck = {
  id: 30604,
  checkDate: dayjs('2026-06-14'),
  result: 'EXTRA',
};

export const sampleWithFullData: IInventoryCheck = {
  id: 3713,
  checkDate: dayjs('2026-06-14'),
  result: 'MATCHED',
  note: '../fake-data/blob/hipster.txt',
};

export const sampleWithNewData: NewInventoryCheck = {
  checkDate: dayjs('2026-06-13'),
  result: 'MATCHED',
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
