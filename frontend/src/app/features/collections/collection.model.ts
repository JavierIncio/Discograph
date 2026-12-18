export interface CollectionSummary {
  id: number;
  name: string;
  description: string | null;
  coverImageUrl: string | null;
  createdAt: string;
  updatedAt: string;
}

export interface CollectionAlbum {
  albumId: number;
  title: string;
  coverImageUrl: string | null;
  position: number;
  addedAt: string;
  notes: string | null;
}

export interface CollectionResponse extends CollectionSummary {
  albums: CollectionAlbum[];
}

export interface CollectionRequest {
  name: string;
  description?: string | null;
  coverImageUrl?: string | null;
}

export interface AddCollectionAlbumRequest {
  albumId: number;
  notes?: string | null;
}

export interface ReorderCollectionAlbumsRequest {
  albumIds: number[];
}

export interface PageResponse<T> {
  content: T[];
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
}
