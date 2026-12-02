import { Component, computed, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { VipBadgeComponent } from '../shared/vip-badge.component';
import { Player } from './player.model';
import { PlayerService } from './player.service';

type SortKey = 'nickname' | 'login' | 'playedGames' | 'wins' | 'winRate' | 'vip';

@Component({
  selector: 'app-player-list',
  imports: [FormsModule, RouterLink, VipBadgeComponent],
  template: `
    <div class="toolbar">
      <h1>Players <small>{{ filtered().length }} of {{ players().length }}</small></h1>
      <input type="search" placeholder="Search nickname, login or UUID"
             [ngModel]="query()" (ngModelChange)="query.set($event)" />
      <label class="check">
        <input type="checkbox" [ngModel]="vipOnly()" (ngModelChange)="vipOnly.set($event)" />
        VIP only
      </label>
      <button type="button" (click)="load()">Refresh</button>
    </div>

    @if (error()) {
      <p class="error" role="alert">
        Couldn't load players. Check that the Spring Boot server is running, then refresh.
      </p>
    } @else if (loading()) {
      <p class="muted">Loading players…</p>
    } @else {
      <div class="table-wrap">
        <table>
          <thead>
            <tr>
              @for (c of columns; track c.key) {
                <th [class.num]="c.num" [attr.aria-sort]="ariaSort(c.key)">
                  <button type="button" class="sort" (click)="sortBy(c.key)">
                    {{ c.label }}{{ arrow(c.key) }}
                  </button>
                </th>
              }
            </tr>
          </thead>
          <tbody>
            @for (p of filtered(); track p.UUID) {
              <tr>
                <td><a [routerLink]="['/admin/players', p.UUID]">{{ p.nickname }}</a></td>
                <td>{{ p.login ?? '—' }}</td>
                <td class="num">{{ p.playedGames }}</td>
                <td class="num">{{ p.wins }}</td>
                <td class="num">{{ winRateLabel(p) }}</td>
                <td><app-vip-badge [player]="p" /></td>
              </tr>
            } @empty {
              <tr><td colspan="6" class="muted">No players match your search.</td></tr>
            }
          </tbody>
        </table>
      </div>
    }
  `,
})
export class PlayerListComponent {
  private readonly service = inject(PlayerService);

  readonly columns: { key: SortKey; label: string; num?: boolean }[] = [
    { key: 'nickname', label: 'Nickname' },
    { key: 'login', label: 'Login' },
    { key: 'playedGames', label: 'Games', num: true },
    { key: 'wins', label: 'Wins', num: true },
    { key: 'winRate', label: 'Win rate', num: true },
    { key: 'vip', label: 'VIP status' },
  ];

  readonly players = signal<Player[]>([]);
  readonly loading = signal(true);
  readonly error = signal(false);
  readonly query = signal('');
  readonly vipOnly = signal(false);
  readonly sortKey = signal<SortKey>('nickname');
  readonly sortDir = signal<1 | -1>(1);

  readonly filtered = computed(() => {
    const q = this.query().trim().toLowerCase();
    const key = this.sortKey();
    const dir = this.sortDir();
    return this.players()
      .filter((p) => !this.vipOnly() || p.vip)
      .filter(
        (p) =>
          !q ||
          p.nickname.toLowerCase().includes(q) ||
          (p.login ?? '').toLowerCase().includes(q) ||
          p.UUID.toLowerCase().includes(q),
      )
      .sort((a, b) => {
        const x = this.sortValue(a, key);
        const y = this.sortValue(b, key);
        return (x < y ? -1 : x > y ? 1 : 0) * dir;
      });
  });

  constructor() {
    this.load();
  }

  load(): void {
    this.loading.set(true);
    this.error.set(false);
    this.service.list().subscribe({
      next: (players) => {
        this.players.set(players);
        this.loading.set(false);
      },
      error: () => {
        this.error.set(true);
        this.loading.set(false);
      },
    });
  }

  sortBy(key: SortKey): void {
    if (this.sortKey() === key) {
      this.sortDir.update((d) => (d === 1 ? -1 : 1));
    } else {
      this.sortKey.set(key);
      this.sortDir.set(1);
    }
  }

  arrow(key: SortKey): string {
    return this.sortKey() === key ? (this.sortDir() === 1 ? ' ▲' : ' ▼') : '';
  }

  ariaSort(key: SortKey): string | null {
    return this.sortKey() === key ? (this.sortDir() === 1 ? 'ascending' : 'descending') : null;
  }

  winRateLabel(p: Player): string {
    return p.playedGames ? `${Math.round((p.wins / p.playedGames) * 100)}%` : '—';
  }

  private sortValue(p: Player, key: SortKey): string | number {
    switch (key) {
      case 'nickname': return p.nickname.toLowerCase();
      case 'login': return (p.login ?? '').toLowerCase();
      case 'winRate': return p.playedGames ? p.wins / p.playedGames : -1;
      case 'vip': return p.isPermanentVIP ? 2 : p.vip ? 1 : 0;
      default: return p[key];
    }
  }
}
