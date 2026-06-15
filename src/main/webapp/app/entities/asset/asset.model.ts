import dayjs from 'dayjs/esm';
import { IAssetCategory } from 'app/entities/asset-category/asset-category.model';
import { IDepartment } from 'app/entities/department/department.model';
import { ILocation } from 'app/entities/location/location.model';
import { ISupplier } from 'app/entities/supplier/supplier.model';
import { IManufacturer } from 'app/entities/manufacturer/manufacturer.model';
import { ICountryOfOrigin } from 'app/entities/country-of-origin/country-of-origin.model';
import { AssetStatus } from 'app/entities/enumerations/asset-status.model';

export interface IAsset {
  id: number;
  code?: string | null;
  name?: string | null;
  serialNumber?: string | null;
  model?: string | null;
  purchaseDate?: dayjs.Dayjs | null;
  warrantyUntil?: dayjs.Dayjs | null;
  originalCost?: number | null;
  currentValue?: number | null;
  status?: keyof typeof AssetStatus | null;
  note?: string | null;
  category?: Pick<IAssetCategory, 'id' | 'name'> | null;
  department?: Pick<IDepartment, 'id' | 'name'> | null;
  managingDepartment?: Pick<IDepartment, 'id' | 'name'> | null;
  location?: Pick<ILocation, 'id' | 'name'> | null;
  supplier?: Pick<ISupplier, 'id' | 'name'> | null;
  manufacturer?: Pick<IManufacturer, 'id' | 'name'> | null;
  countryOfOrigin?: Pick<ICountryOfOrigin, 'id' | 'name'> | null;
}

export type NewAsset = Omit<IAsset, 'id'> & { id: null };
