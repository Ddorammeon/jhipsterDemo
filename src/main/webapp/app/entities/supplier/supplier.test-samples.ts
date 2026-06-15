import { ISupplier, NewSupplier } from './supplier.model';

export const sampleWithRequiredData: ISupplier = {
  id: 22717,
  code: 'menacing',
  name: 'alongside below',
};

export const sampleWithPartialData: ISupplier = {
  id: 2357,
  code: 'midst digit',
  name: 'aha phew artistic',
  email: 'MyAnh_Ngo@hotmail.com',
  website: 'airline',
};

export const sampleWithFullData: ISupplier = {
  id: 3840,
  code: 'cheerfully near',
  name: 'providence ick scholarship',
  taxCode: 'lowball',
  phone: '025 5799 3213',
  email: 'HuongThao65@gmail.com',
  address: 'pfft',
  website: 'injunction institutionalize or',
};

export const sampleWithNewData: NewSupplier = {
  code: 'snack',
  name: 'buck about',
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
