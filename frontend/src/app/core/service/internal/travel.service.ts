import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';

import { TravelRequest, TravelResponse } from '../../model/travel.model';
import { Page } from '../../model/page.model';
import { API } from '@/core/config/api.config';

@Injectable({
  providedIn: 'root',
})
export class TravelService {
  private readonly http = inject(HttpClient);

  create(request: TravelRequest): Observable<TravelResponse> {
    return this.http.post<TravelResponse>(API.travels.root, request);
  }

  getById(id: string): Observable<TravelResponse> {
    return this.http.get<TravelResponse>(`${API.travels.root}/${id}`);
  }

  getMyTravels(
    page = 0,
    size = 10,
    sort = 'createdAt,desc',
  ): Observable<Page<TravelResponse>> {
    const params = new HttpParams()
      .set('page', page)
      .set('size', size)
      .set('sort', sort);

    return this.http.get<Page<TravelResponse>>(
      `${API.travels.root}${API.travels.me}`,
      { params },
    );
  }

  update(id: string, request: TravelRequest): Observable<TravelResponse> {
    return this.http.put<TravelResponse>(`${API.travels.root}/${id}`, request);
  }

  delete(id: string): Observable<void> {
    return this.http.delete<void>(`${API.travels.root}/${id}`);
  }
}