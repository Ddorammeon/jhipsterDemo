export interface IManufacturer {
  id: number;
  code?: string | null;
  name?: string | null;
  phone?: string | null;
  email?: string | null;
  address?: string | null;
  website?: string | null;
}

export type NewManufacturer = Omit<IManufacturer, 'id'> & { id: null };
