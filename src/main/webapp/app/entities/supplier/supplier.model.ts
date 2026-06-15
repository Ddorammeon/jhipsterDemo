export interface ISupplier {
  id: number;
  code?: string | null;
  name?: string | null;
  taxCode?: string | null;
  phone?: string | null;
  email?: string | null;
  address?: string | null;
  website?: string | null;
}

export type NewSupplier = Omit<ISupplier, 'id'> & { id: null };
