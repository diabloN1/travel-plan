import { Injectable, WritableSignal, inject, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, of, tap, switchMap } from 'rxjs';

import { UserResponse } from '../../model/auth.model';
import { UpdateProfileRequest, MediaResponse } from '../../model/profile.model';
import { API } from '../../config/api.config';

@Injectable({
  providedIn: 'root',
})
export class UserService {
  private readonly http = inject(HttpClient);
  readonly current: WritableSignal<UserResponse | null> = signal(null);

  updateProfile(request: UpdateProfileRequest): Observable<UserResponse> {
    return this.http.patch<UserResponse>(`${API.user.root}${API.user.me}`, request)
      .pipe(tap((user) => this.current.set(user)));
  }

  updateAvatar(file: File): Observable<UserResponse> {
    const data = new FormData();
    data.append('file', file);

    return this.http.post<MediaResponse>('/api/media?category=USER', data).pipe(
      switchMap((media) => this.http.patch<UserResponse>(
        `${API.user.root}${API.user.me}/avatar`, { mediaId: media.id }
      )),
      tap((user) => this.current.set(user)),
    );
  }

  getCurrent(): Observable<UserResponse> {
    const currentUser = this.current();
    if (currentUser) return of(currentUser);

    return this.http
      .get<UserResponse>(`${API.user.root + API.user.me}`)
      .pipe(tap((user) => this.current.set(user)));
  }
}
