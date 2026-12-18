import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import {
  AddCollectionAlbumRequest,
  CollectionAlbum,
  CollectionRequest,
  CollectionResponse,
  CollectionSummary,
  PageResponse,
  ReorderCollectionAlbumsRequest,
} from './collection.model';

@Injectable({ providedIn: 'root' })
export class CollectionService {
  private readonly http = inject(HttpClient);

  list(
    params: { search?: string; page?: number; size?: number; sort?: string } = {},
  ): Observable<PageResponse<CollectionSummary>> {
    let httpParams = new HttpParams();
    if (params.search) httpParams = httpParams.set('search', params.search);
    if (params.page !== undefined) httpParams = httpParams.set('page', params.page);
    if (params.size !== undefined) httpParams = httpParams.set('size', params.size);
    if (params.sort) httpParams = httpParams.set('sort', params.sort);
    return this.http.get<PageResponse<CollectionSummary>>('/api/collections', {
      params: httpParams,
    });
  }

  getById(id: number): Observable<CollectionResponse> {
    return this.http.get<CollectionResponse>(`/api/collections/${id}`);
  }

  create(request: CollectionRequest): Observable<CollectionResponse> {
    return this.http.post<CollectionResponse>('/api/collections', request);
  }

  update(id: number, request: CollectionRequest): Observable<CollectionResponse> {
    return this.http.put<CollectionResponse>(`/api/collections/${id}`, request);
  }

  delete(id: number): Observable<void> {
    return this.http.delete<void>(`/api/collections/${id}`);
  }

  addAlbum(collectionId: number, request: AddCollectionAlbumRequest): Observable<CollectionAlbum> {
    return this.http.post<CollectionAlbum>(`/api/collections/${collectionId}/albums`, request);
  }

  removeAlbum(collectionId: number, albumId: number): Observable<void> {
    return this.http.delete<void>(`/api/collections/${collectionId}/albums/${albumId}`);
  }

  reorderAlbums(collectionId: number, request: ReorderCollectionAlbumsRequest): Observable<void> {
    return this.http.put<void>(`/api/collections/${collectionId}/albums/order`, request);
  }
}
