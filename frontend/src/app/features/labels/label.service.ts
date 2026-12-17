import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { LabelRequest, LabelResponse, PageResponse } from './label.model';

@Injectable({ providedIn: 'root' })
export class LabelService {
  private readonly http = inject(HttpClient);

  list(
    params: { search?: string; page?: number; size?: number; sort?: string } = {},
  ): Observable<PageResponse<LabelResponse>> {
    let httpParams = new HttpParams();
    if (params.search) httpParams = httpParams.set('search', params.search);
    if (params.page !== undefined) httpParams = httpParams.set('page', params.page);
    if (params.size !== undefined) httpParams = httpParams.set('size', params.size);
    if (params.sort) httpParams = httpParams.set('sort', params.sort);
    return this.http.get<PageResponse<LabelResponse>>('/api/labels', { params: httpParams });
  }

  getById(id: number): Observable<LabelResponse> {
    return this.http.get<LabelResponse>(`/api/labels/${id}`);
  }

  create(request: LabelRequest): Observable<LabelResponse> {
    return this.http.post<LabelResponse>('/api/labels', request);
  }

  update(id: number, request: LabelRequest): Observable<LabelResponse> {
    return this.http.put<LabelResponse>(`/api/labels/${id}`, request);
  }

  delete(id: number): Observable<void> {
    return this.http.delete<void>(`/api/labels/${id}`);
  }
}
