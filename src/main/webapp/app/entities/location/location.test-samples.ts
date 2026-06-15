import { ILocation, NewLocation } from './location.model';

export const sampleWithRequiredData: ILocation = {
  id: 12482,
  code: 'and',
  name: 'drowse unto considering',
};

export const sampleWithPartialData: ILocation = {
  id: 30179,
  code: 'wallaby',
  name: 'like blah',
  floor: 'deflect deserted among',
  room: 'after',
};

export const sampleWithFullData: ILocation = {
  id: 22007,
  code: 'abseil given',
  name: 'underneath emerge excluding',
  building: 'fatal',
  floor: 'duh against because',
  room: 'per consequently far-flung',
  description: '../fake-data/blob/hipster.txt',
};

export const sampleWithNewData: NewLocation = {
  code: 'cake',
  name: 'plus train ornate',
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
