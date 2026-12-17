import { HttpClient, HttpParams } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { ArtistRequest, ArtistResponse, ArtistSummary, PageResponse } from './artist.model';
import { AlbumSummary } from '../albums/album.model';

@Injectable({ providedIn: 'root' })
export class ArtistService {
  private readonly http = inject(HttpClient);

  list(
    params: { search?: string; page?: number; size?: number; sort?: string } = {},
  ): Observable<PageResponse<ArtistSummary>> {
    let httpParams = new HttpParams();
    if (params.search) httpParams = httpParams.set('search', params.search);
    if (params.page !== undefined) httpParams = httpParams.set('page', params.page);
    if (params.size !== undefined) httpParams = httpParams.set('size', params.size);
    if (params.sort) httpParams = httpParams.set('sort', params.sort);
    return this.http.get<PageResponse<ArtistSummary>>('/api/artists', { params: httpParams });
  }

  getById(id: number): Observable<ArtistResponse> {
    return this.http.get<ArtistResponse>(`/api/artists/${id}`);
  }

  listAlbums(
    artistId: number,
    params: { page?: number; size?: number; sort?: string } = {},
  ): Observable<PageResponse<AlbumSummary>> {
    let httpParams = new HttpParams();
    if (params.page !== undefined) httpParams = httpParams.set('page', params.page);
    if (params.size !== undefined) httpParams = httpParams.set('size', params.size);
    if (params.sort) httpParams = httpParams.set('sort', params.sort);
    return this.http.get<PageResponse<AlbumSummary>>(`/api/artists/${artistId}/albums`, {
      params: httpParams,
    });
  }

  create(request: ArtistRequest): Observable<ArtistResponse> {
    return this.http.post<ArtistResponse>('/api/artists', request);
  }

  update(id: number, request: ArtistRequest): Observable<ArtistResponse> {
    return this.http.put<ArtistResponse>(`/api/artists/${id}`, request);
  }

  delete(id: number): Observable<void> {
    return this.http.delete<void>(`/api/artists/${id}`);
  }
}
