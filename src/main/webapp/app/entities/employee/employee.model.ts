import { IUser } from 'app/entities/user/user.model';
import { IDepartment } from 'app/entities/department/department.model';
import { IPosition } from 'app/entities/position/position.model';
import { EmployeeStatus } from 'app/entities/enumerations/employee-status.model';

export interface IEmployee {
  id: number;
  code?: string | null;
  fullName?: string | null;
  phone?: string | null;
  email?: string | null;
  employeeCode?: string | null;
  status?: keyof typeof EmployeeStatus | null;
  note?: string | null;
  user?: Pick<IUser, 'id' | 'login'> | null;
  department?: Pick<IDepartment, 'id' | 'name'> | null;
  position?: Pick<IPosition, 'id' | 'name'> | null;
  accessibleDepartments?: Pick<IDepartment, 'id' | 'name'>[] | null;
}

export type NewEmployee = Omit<IEmployee, 'id'> & { id: null };
