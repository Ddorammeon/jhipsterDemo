import { IEmployee } from 'app/entities/employee/employee.model';

export interface IDepartment {
  id: number;
  code?: string | null;
  name?: string | null;
  location?: string | null;
  description?: string | null;
  accessibleByEmployees?: Pick<IEmployee, 'id'>[] | null;
}

export type NewDepartment = Omit<IDepartment, 'id'> & { id: null };
