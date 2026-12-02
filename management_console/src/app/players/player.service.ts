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
    return this.http.get<Player>(this.url(UUID));
  }

  /** Sends the full player representation */
  update(player: Player): Observable<Player | null> {
    return this.http.put<Player | null>(this.url(player.UUID), player);
  }

  delete(UUID: string): Observable<void> {
    return this.http.delete<void>(this.url(UUID));
  }

  private url(UUID: string): string {
    return `${this.baseUrl}/${encodeURIComponent(UUID)}`;
  }
}
