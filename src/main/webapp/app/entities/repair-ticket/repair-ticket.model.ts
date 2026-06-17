import dayjs from 'dayjs/esm';
import { IAsset } from 'app/entities/asset/asset.model';
import { IDepartment } from 'app/entities/department/department.model';
import { IEmployee } from 'app/entities/employee/employee.model';
import { RepairTicketStatus } from 'app/entities/enumerations/repair-ticket-status.model';
import { RepairType } from 'app/entities/enumerations/repair-type.model';

export interface IRepairTicketWorkflowPermissions {
  allowedActions?: string[] | null;
  canAct?: boolean | null;
  waitingForApproval?: boolean | null;
  responsibleDepartmentCode?: string | null;
  responsibleDepartmentName?: string | null;
  currentUserRole?: string | null;
}

export interface IRepairTicketWorkflowContext {
  role?: string | null;
  canCreate?: boolean | null;
  departmentCode?: string | null;
  departmentName?: string | null;
}

export interface IRepairTicket {
  id: number;
  ticketCode?: string | null;
  reportDate?: dayjs.Dayjs | null;
  description?: string | null;
  status?: keyof typeof RepairTicketStatus | null;
  repairType?: keyof typeof RepairType | null;
  needsReplacement?: boolean | null;
  financeApproved?: boolean | null;
  financeNote?: string | null;
  acceptanceNote?: string | null;
  completedDate?: dayjs.Dayjs | null;
  asset?: Pick<IAsset, 'id' | 'code' | 'name'> | null;
  usingDepartment?: Pick<IDepartment, 'id' | 'name'> | null;
  managingDepartment?: Pick<IDepartment, 'id' | 'name'> | null;
  reportedBy?: Pick<IEmployee, 'id' | 'fullName'> | null;
  handledBy?: Pick<IEmployee, 'id' | 'fullName'> | null;
  workflowPermissions?: IRepairTicketWorkflowPermissions | null;
}

export type NewRepairTicket = Omit<IRepairTicket, 'id'> & { id: null };

export interface IRepairTicketAction {
  needsReplacement?: boolean | null;
  repairType?: string | null;
  financeNote?: string | null;
  acceptanceNote?: string | null;
  handledById?: number | null;
}
