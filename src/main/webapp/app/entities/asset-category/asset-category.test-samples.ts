import { IAssetCategory, NewAssetCategory } from './asset-category.model';

export const sampleWithRequiredData: IAssetCategory = {
  id: 22266,
  code: 'upside-down after unibody',
  name: 'gratefully',
};

export const sampleWithPartialData: IAssetCategory = {
  id: 6158,
  code: 'uncommon basic boring',
  name: 'until utterly recklessly',
};

export const sampleWithFullData: IAssetCategory = {
  id: 6412,
  code: 'via',
  name: 'monster',
  description: '../fake-data/blob/hipster.txt',
};

export const sampleWithNewData: NewAssetCategory = {
  code: 'painfully closely',
  name: 'entire usually',
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
