export interface ILocation {
  id: number;
  code?: string | null;
  name?: string | null;
  building?: string | null;
  floor?: string | null;
  room?: string | null;
  description?: string | null;
}

export type NewLocation = Omit<ILocation, 'id'> & { id: null };
