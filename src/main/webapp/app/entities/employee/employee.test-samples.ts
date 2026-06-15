import { IEmployee, NewEmployee } from './employee.model';

export const sampleWithRequiredData: IEmployee = {
  id: 8899,
  code: 'blushing institute',
  fullName: 'requirement catalyst glossy',
  employeeCode: 'ack satirise athwart',
  status: 'ON_LEAVE',
};

export const sampleWithPartialData: IEmployee = {
  id: 8249,
  code: 'distinct silently',
  fullName: 'um',
  phone: '0273 4648 0027',
  email: 'KhanhGiao_7kinh58@hotmail.com',
  employeeCode: 'pace',
  status: 'INACTIVE',
  note: '../fake-data/blob/hipster.txt',
};

export const sampleWithFullData: IEmployee = {
  id: 19019,
  code: 'sharply questionably softly',
  fullName: 'yak near',
  phone: '027 2614 1497',
  email: 'KimAnh30@yahoo.com',
  employeeCode: 'glum',
  status: 'ACTIVE',
  note: '../fake-data/blob/hipster.txt',
};

export const sampleWithNewData: NewEmployee = {
  code: 'unless',
  fullName: 'annually whenever boo',
  employeeCode: 'when yum',
  status: 'ACTIVE',
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
