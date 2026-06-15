import { IDepartment, NewDepartment } from './department.model';

export const sampleWithRequiredData: IDepartment = {
  id: 32001,
  code: 'phew',
  name: 'heavenly fledgling bin',
};

export const sampleWithPartialData: IDepartment = {
  id: 8345,
  code: 'phew amidst what',
  name: 'eyebrow buttery',
};

export const sampleWithFullData: IDepartment = {
  id: 13276,
  code: 'endow',
  name: 'headline save',
  location: 'until',
  description: '../fake-data/blob/hipster.txt',
};

export const sampleWithNewData: NewDepartment = {
  code: 'peaceful if',
  name: 'stock peony',
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
