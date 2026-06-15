import dayjs from 'dayjs/esm';

import { ITransferRecord, NewTransferRecord } from './transfer-record.model';

export const sampleWithRequiredData: ITransferRecord = {
  id: 22483,
  transferDate: dayjs('2026-06-14'),
};

export const sampleWithPartialData: ITransferRecord = {
  id: 12285,
  transferDate: dayjs('2026-06-13'),
};

export const sampleWithFullData: ITransferRecord = {
  id: 7579,
  transferDate: dayjs('2026-06-13'),
  note: '../fake-data/blob/hipster.txt',
};

export const sampleWithNewData: NewTransferRecord = {
  transferDate: dayjs('2026-06-13'),
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
