export interface IAssetCategory {
  id: number;
  code?: string | null;
  name?: string | null;
  description?: string | null;
}

export type NewAssetCategory = Omit<IAssetCategory, 'id'> & { id: null };
