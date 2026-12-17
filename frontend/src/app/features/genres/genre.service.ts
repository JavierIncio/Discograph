import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { GenreRequest, GenreResponse, PageResponse } from './genre.model';

@Injectable({ providedIn: 'root' })
export class GenreService {
  private readonly http = inject(HttpClient);

  list(
    params: { search?: string; page?: number; size?: number; sort?: string } = {},
  ): Observable<PageResponse<GenreResponse>> {
    let httpParams = new HttpParams();
    if (params.search) httpParams = httpParams.set('search', params.search);
    if (params.page !== undefined) httpParams = httpParams.set('page', params.page);
    if (params.size !== undefined) httpParams = httpParams.set('size', params.size);
    if (params.sort) httpParams = httpParams.set('sort', params.sort);
    return this.http.get<PageResponse<GenreResponse>>('/api/genres', { params: httpParams });
  }

  getById(id: number): Observable<GenreResponse> {
    return this.http.get<GenreResponse>(`/api/genres/${id}`);
  }

  create(request: GenreRequest): Observable<GenreResponse> {
    return this.http.post<GenreResponse>('/api/genres', request);
  }

  update(id: number, request: GenreRequest): Observable<GenreResponse> {
    return this.http.put<GenreResponse>(`/api/genres/${id}`, request);
  }

  delete(id: number): Observable<void> {
    return this.http.delete<void>(`/api/genres/${id}`);
  }
}
