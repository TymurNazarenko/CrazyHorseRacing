import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { Player } from './player.model';

@Injectable({ providedIn: 'root' })
export class PlayerService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = '/api/admin/players';

  list(): Observable<Player[]> {
    return this.http.get<Player[]>(this.baseUrl);
  }

  get(UUID: string): Observable<Player> {
    return this.http.get<Player>(`${this.baseUrl}/${encodeURIComponent(UUID)}`);
  }
}
