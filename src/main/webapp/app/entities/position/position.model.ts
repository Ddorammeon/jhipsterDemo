export interface IPosition {
  id: number;
  code?: string | null;
  name?: string | null;
  description?: string | null;
}

export type NewPosition = Omit<IPosition, 'id'> & { id: null };
