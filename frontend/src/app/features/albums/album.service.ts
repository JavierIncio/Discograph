import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import {
  AlbumDetail,
  AlbumRequest,
  AlbumSummary,
  PageResponse,
  ReleaseRequest,
  ReleaseResponse,
} from './album.model';

@Injectable({ providedIn: 'root' })
export class AlbumService {
  private readonly http = inject(HttpClient);

  list(
    params: {
      search?: string;
      page?: number;
      size?: number;
      sort?: string;
      genreId?: number;
      format?: string;
      labelId?: number;
      collectionId?: number;
    } = {},
  ): Observable<PageResponse<AlbumSummary>> {
    let httpParams = new HttpParams();
    if (params.search) httpParams = httpParams.set('search', params.search);
    if (params.page !== undefined) httpParams = httpParams.set('page', params.page);
    if (params.size !== undefined) httpParams = httpParams.set('size', params.size);
    if (params.sort) httpParams = httpParams.set('sort', params.sort);
    if (params.genreId !== undefined) httpParams = httpParams.set('genreId', params.genreId);
    if (params.format) httpParams = httpParams.set('format', params.format);
    if (params.labelId !== undefined) httpParams = httpParams.set('labelId', params.labelId);
    if (params.collectionId !== undefined)
      httpParams = httpParams.set('collectionId', params.collectionId);
    return this.http.get<PageResponse<AlbumSummary>>('/api/albums', { params: httpParams });
  }

  getById(id: number): Observable<AlbumDetail> {
    return this.http.get<AlbumDetail>(`/api/albums/${id}`);
  }

  create(request: AlbumRequest): Observable<AlbumDetail> {
    return this.http.post<AlbumDetail>('/api/albums', request);
  }

  update(id: number, request: AlbumRequest): Observable<AlbumDetail> {
    return this.http.put<AlbumDetail>(`/api/albums/${id}`, request);
  }

  delete(id: number): Observable<void> {
    return this.http.delete<void>(`/api/albums/${id}`);
  }

  listReleases(albumId: number): Observable<ReleaseResponse[]> {
    return this.http.get<ReleaseResponse[]>(`/api/albums/${albumId}/releases`);
  }

  createRelease(albumId: number, request: ReleaseRequest): Observable<ReleaseResponse> {
    return this.http.post<ReleaseResponse>(`/api/albums/${albumId}/releases`, request);
  }

  updateRelease(releaseId: number, request: ReleaseRequest): Observable<ReleaseResponse> {
    return this.http.put<ReleaseResponse>(`/api/releases/${releaseId}`, request);
  }

  deleteRelease(releaseId: number): Observable<void> {
    return this.http.delete<void>(`/api/releases/${releaseId}`);
  }
}
