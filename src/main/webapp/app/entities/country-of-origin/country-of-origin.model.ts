export interface ICountryOfOrigin {
  id: number;
  code?: string | null;
  name?: string | null;
}

export type NewCountryOfOrigin = Omit<ICountryOfOrigin, 'id'> & { id: null };
