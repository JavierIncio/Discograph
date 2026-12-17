export interface GenreResponse {
  id: number;
  name: string;
  description: string | null;
  parentGenreId: number | null;
}

export interface GenreRequest {
  name: string;
  description?: string | null;
  parentGenreId?: number | null;
}

export interface PageResponse<T> {
  content: T[];
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
}
