import { IPosition, NewPosition } from './position.model';

export const sampleWithRequiredData: IPosition = {
  id: 22893,
  code: 'yippee',
  name: 'gadzooks optimal',
};

export const sampleWithPartialData: IPosition = {
  id: 930,
  code: 'gee',
  name: 'courageously',
  description: '../fake-data/blob/hipster.txt',
};

export const sampleWithFullData: IPosition = {
  id: 24706,
  code: 'silt',
  name: 'gadzooks',
  description: '../fake-data/blob/hipster.txt',
};

export const sampleWithNewData: NewPosition = {
  code: 'apud',
  name: 'criminal apud amongst',
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
