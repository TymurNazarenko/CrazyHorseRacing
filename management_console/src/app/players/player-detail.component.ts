import { DatePipe } from '@angular/common';
import { Component, inject, signal } from '@angular/core';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { VipBadgeComponent } from '../shared/vip-badge.component';
import { Player } from './player.model';
import { PlayerService } from './player.service';

@Component({
  selector: 'app-player-detail',
  imports: [DatePipe, RouterLink, VipBadgeComponent],
  template: `
    <a routerLink="/players" class="back">‹ All players</a>

    @if (error()) {
      <p class="error" role="alert">Couldn't load this player. They may not exist, or the server is unreachable.</p>
    } @else if (player(); as p) {
      <h1>{{ p.nickname }} <app-vip-badge [player]="p" /></h1>
      <dl class="details">
        <dt>UUID</dt><dd class="mono">{{ p.UUID }}</dd>
        <dt>Login</dt><dd>{{ p.login ?? '—' }}</dd>
        <dt>Games played</dt><dd>{{ p.playedGames }}</dd>
        <dt>Wins</dt><dd>{{ p.wins }}</dd>
        <dt>Permanent VIP</dt><dd>{{ p.isPermanentVIP ? 'Yes' : 'No' }}</dd>
        <dt>Temporary VIP ends</dt>
        <dd>{{ p.temporaryVIPEndingTime ? (p.temporaryVIPEndingTime | date: 'medium') : '—' }}</dd>
      </dl>
    } @else {
      <p class="muted">Loading player…</p>
    }
  `,
})
export class PlayerDetailComponent {
  readonly player = signal<Player | null>(null);
  readonly error = signal(false);

  constructor() {
    const UUID = inject(ActivatedRoute).snapshot.paramMap.get('UUID')!;
    inject(PlayerService)
      .get(UUID)
      .subscribe({ next: (p) => this.player.set(p), error: () => this.error.set(true) });
  }
}
