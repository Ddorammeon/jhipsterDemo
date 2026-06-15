import { IManufacturer, NewManufacturer } from './manufacturer.model';

export const sampleWithRequiredData: IManufacturer = {
  id: 14753,
  code: 'lest vary',
  name: 'uh-huh',
};

export const sampleWithPartialData: IManufacturer = {
  id: 7535,
  code: 'wonderfully so noon',
  name: 'plump bah middle',
  phone: '028 4525 5584',
  email: 'NhuHong.Ha71@yahoo.com',
  address: 'major ah',
  website: 'correctly gleefully ick',
};

export const sampleWithFullData: IManufacturer = {
  id: 3071,
  code: 'however till blah',
  name: 'unnaturally from',
  phone: '026 8165 6649',
  email: 'Tuan7kuc25@gmail.com',
  address: 'service harvest',
  website: 'jaywalk',
};

export const sampleWithNewData: NewManufacturer = {
  code: 'incidentally',
  name: 'boo',
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
