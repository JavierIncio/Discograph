export type ReleaseType =
  'ALBUM' | 'EP' | 'SINGLE' | 'COMPILATION' | 'LIVE' | 'SOUNDTRACK' | 'OTHER';
export type ArtistRole =
  'PRIMARY' | 'FEATURED' | 'COMPOSER' | 'CONDUCTOR' | 'ORCHESTRA' | 'REMIXER' | 'OTHER';

export interface AlbumArtistResponse {
  artistId: number;
  name: string;
  role: ArtistRole;
  displayOrder: number;
}

export interface GenreRef {
  id: number;
  name: string;
}

export interface AlbumSummary {
  id: number;
  title: string;
  releaseType: ReleaseType;
  originalReleaseDate: string | null;
  coverImageUrl: string | null;
  artists: AlbumArtistResponse[];
  genres: GenreRef[];
}

export interface TrackArtistResponse {
  artistId: number;
  name: string;
  role: ArtistRole;
  displayOrder: number;
}

export interface TrackResponse {
  id: number;
  title: string;
  trackNumber: number;
  discNumber: number;
  durationSeconds: number | null;
  isrc: string | null;
  artists: TrackArtistResponse[];
}

export interface AlbumDetail extends AlbumSummary {
  description: string | null;
  tracks: TrackResponse[];
  createdAt: string;
  updatedAt: string;
}

export interface AlbumArtistRequest {
  artistId: number;
  role: ArtistRole;
  displayOrder: number;
}

export interface TrackArtistRequest {
  artistId: number;
  role: ArtistRole;
  displayOrder: number;
}

export interface TrackRequest {
  id?: number | null;
  title: string;
  trackNumber: number;
  discNumber: number;
  durationSeconds?: number | null;
  isrc?: string | null;
  artists: TrackArtistRequest[];
}

export interface AlbumRequest {
  title: string;
  releaseType: ReleaseType;
  originalReleaseDate?: string | null;
  description?: string | null;
  coverImageUrl?: string | null;
  artists: AlbumArtistRequest[];
  genreIds: number[];
  tracks: TrackRequest[];
}

export interface PageResponse<T> {
  content: T[];
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
}
