export type ArtistType = 'PERSON' | 'GROUP' | 'ORCHESTRA' | 'OTHER';

export interface ArtistSummary {
  id: number;
  name: string;
  sortName: string | null;
  artistType: ArtistType;
  beginDate: string | null;
  endDate: string | null;
  countryCode: string | null;
}

export interface ArtistResponse extends ArtistSummary {
  biography: string | null;
  imageUrl: string | null;
  externalIds: Record<string, string> | null;
}

export interface PageResponse<T> {
  content: T[];
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
}

export interface ArtistRequest {
  name: string;
  sortName?: string | null;
  artistType?: ArtistType | null;
  beginDate?: string | null;
  endDate?: string | null;
  countryCode?: string | null;
  biography?: string | null;
  imageUrl?: string | null;
  externalIds?: Record<string, string> | null;
}
