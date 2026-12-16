export interface LabelResponse {
  id: number;
  name: string;
  countryCode: string | null;
  website: string | null;
  description: string | null;
}

export interface LabelRequest {
  name: string;
  countryCode?: string | null;
  website?: string | null;
  description?: string | null;
}

export interface PageResponse<T> {
  content: T[];
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
}
