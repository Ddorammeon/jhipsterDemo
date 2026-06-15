import { ICountryOfOrigin, NewCountryOfOrigin } from './country-of-origin.model';

export const sampleWithRequiredData: ICountryOfOrigin = {
  id: 8065,
  code: 'ah young',
  name: 'humble',
};

export const sampleWithPartialData: ICountryOfOrigin = {
  id: 30430,
  code: 'out',
  name: 'before',
};

export const sampleWithFullData: ICountryOfOrigin = {
  id: 19619,
  code: 'who mouser',
  name: 'frightfully prime unruly',
};

export const sampleWithNewData: NewCountryOfOrigin = {
  code: 'unknown stall',
  name: 'whispered',
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
