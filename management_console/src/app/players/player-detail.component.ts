import { DatePipe } from '@angular/common';
import { Component, inject, signal } from '@angular/core';
import {
  AbstractControl,
  FormControl,
  FormGroup,
  ReactiveFormsModule,
  ValidationErrors,
  Validators,
} from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { ConfirmDialogComponent } from '../shared/confirm-dialog.component';
import { VipBadgeComponent } from '../shared/vip-badge.component';
import { DeletePlayerComponent } from './delete-player.component';
import { Player } from './player.model';
import { PlayerService } from './player.service';

interface Change {
  label: string;
  from: string;
  to: string;
}

/** `yyyy-MM-ddTHH:mm` in local time, as required by <input type="datetime-local">. */
function toLocalInput(iso: string | null): string {
  if (!iso) return '';
  const d = new Date(iso);
  if (isNaN(d.getTime())) return '';
  const pad = (n: number) => String(n).padStart(2, '0');
  return `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())}T${pad(d.getHours())}:${pad(d.getMinutes())}`;
}

function winsNotAbovePlayed(group: AbstractControl): ValidationErrors | null {
  const wins = group.get('wins')?.value;
  const played = group.get('playedGames')?.value;
  return typeof wins === 'number' && typeof played === 'number' && wins > played
    ? { winsExceedPlayed: true }
    : null;
}

@Component({
  selector: 'app-player-detail',
  imports: [
    DatePipe,
    ReactiveFormsModule,
    RouterLink,
    VipBadgeComponent,
    ConfirmDialogComponent,
    DeletePlayerComponent,
  ],
  template: `
    <a routerLink="/admin/players" class="back">‹ All players</a>

    @if (error()) {
      <p class="error" role="alert">Couldn't load this player. They may not exist, or the server is unreachable.</p>
    } @else if (player(); as p) {
      <h1>{{ p.nickname }} <app-vip-badge [player]="p" /></h1>

      @if (saved()) {
        <p class="success" role="status">Player updated.</p>
      }

      @if (!editing()) {
        <dl class="details">
          <dt>UUID</dt><dd class="mono">{{ p.UUID }}</dd>
          <dt>Login</dt><dd>{{ p.login ?? '—' }}</dd>
          <dt>Games played</dt><dd>{{ p.playedGames }}</dd>
          <dt>Wins</dt><dd>{{ p.wins }}</dd>
          <dt>Permanent VIP</dt><dd>{{ p.isPermanentVIP ? 'Yes' : 'No' }}</dd>
          <dt>Temporary VIP ends</dt>
          <dd>{{ p.temporaryVIPEndingTime ? (p.temporaryVIPEndingTime | date: 'medium') : '—' }}</dd>
        </dl>
        <div class="actions">
          <button type="button" (click)="startEdit()">Edit</button>
          <app-delete-player [player]="p" (deleted)="onDeleted()" />
        </div>
      } @else {
        <form [formGroup]="form" (ngSubmit)="review()" class="edit-form" novalidate>
          <label>Login
            <input type="text" formControlName="login" />
          </label>

          <label>Nickname
            <input type="text" formControlName="nickname" />
          </label>
          @if (touchedInvalid('nickname')) {
            <p class="field-error">Nickname is required.</p>
          }

          <label>Games played
            <input type="number" min="0" step="1" formControlName="playedGames" />
          </label>
          @if (touchedInvalid('playedGames')) {
            <p class="field-error">Enter a whole number, 0 or more.</p>
          }

          <label>Wins
            <input type="number" min="0" step="1" formControlName="wins" />
          </label>
          @if (touchedInvalid('wins')) {
            <p class="field-error">Enter a whole number, 0 or more.</p>
          }
          @if (form.hasError('winsExceedPlayed')) {
            <p class="field-error">Wins can't exceed games played.</p>
          }

          <label class="check">
            <input type="checkbox" formControlName="isPermanentVIP" />
            Permanent VIP
          </label>

          <label>Temporary VIP ends
            <input type="datetime-local" formControlName="temporaryVIPEndingTime" />
          </label>

          <div class="actions">
            <button type="button" (click)="cancelEdit()">Cancel</button>
            <button type="submit">Save changes</button>
          </div>
        </form>
      }

      @if (pending(); as pend) {
        <app-confirm-dialog
          title="Save these changes?"
          confirmLabel="Save"
          [busy]="saving()"
          [error]="saveError()"
          (confirmed)="save()"
          (cancelled)="dismissConfirm()">
          @if (changes().length) {
            <ul>
              @for (c of changes(); track c.label) {
                <li><strong>{{ c.label }}:</strong> {{ c.from }} → {{ c.to }}</li>
              }
            </ul>
          } @else {
            <p>No fields were changed. The player will be saved as is.</p>
          }
        </app-confirm-dialog>
      }
    } @else {
      <p class="muted">Loading player…</p>
    }
  `,
})
export class PlayerDetailComponent {
  private readonly service = inject(PlayerService);
  private readonly router = inject(Router);

  readonly player = signal<Player | null>(null);
  readonly error = signal(false);
  readonly editing = signal(false);
  readonly saved = signal(false);

  /** The full player that will be sent in the PUT once confirmed. */
  readonly pending = signal<Player | null>(null);
  readonly changes = signal<Change[]>([]);
  readonly saving = signal(false);
  readonly saveError = signal<string | null>(null);

  private readonly integer = [Validators.required, Validators.min(0), Validators.pattern(/^\d+$/)];

  readonly form = new FormGroup(
    {
      login: new FormControl('', { nonNullable: true }),
      nickname: new FormControl('', { nonNullable: true, validators: [Validators.required] }),
      playedGames: new FormControl<number | null>(0, this.integer),
      wins: new FormControl<number | null>(0, this.integer),
      isPermanentVIP: new FormControl(false, { nonNullable: true }),
      temporaryVIPEndingTime: new FormControl('', { nonNullable: true }),
    },
    { validators: winsNotAbovePlayed },
  );

  constructor() {
    const UUID = inject(ActivatedRoute).snapshot.paramMap.get('UUID')!;
    this.service
      .get(UUID)
      .subscribe({ next: (p) => this.player.set(p), error: () => this.error.set(true) });
  }

  touchedInvalid(name: string): boolean {
    const c = this.form.get(name)!;
    return c.invalid && (c.touched || c.dirty);
  }

  startEdit(): void {
    const p = this.player()!;
    this.form.reset({
      login: p.login ?? '',
      nickname: p.nickname,
      playedGames: p.playedGames,
      wins: p.wins,
      isPermanentVIP: p.isPermanentVIP,
      temporaryVIPEndingTime: toLocalInput(p.temporaryVIPEndingTime),
    });
    this.saved.set(false);
    this.editing.set(true);
  }

  cancelEdit(): void {
    this.editing.set(false);
  }

  /** Validates the form and opens the (single) confirmation screen. */
  review(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    const original = this.player()!;
    const v = this.form.getRawValue();

    // Keep the original timestamp untouched if the user didn't edit that field.
    const tempChanged = v.temporaryVIPEndingTime !== toLocalInput(original.temporaryVIPEndingTime);
    const temporaryVIPEndingTime = tempChanged
      ? v.temporaryVIPEndingTime
        ? new Date(v.temporaryVIPEndingTime).toISOString()
        : null
      : original.temporaryVIPEndingTime;

    const updated: Player = {
      ...original,
      login: v.login.trim() === '' ? null : v.login.trim(),
      nickname: v.nickname.trim(),
      playedGames: Number(v.playedGames),
      wins: Number(v.wins),
      isPermanentVIP: v.isPermanentVIP,
      temporaryVIPEndingTime,
    };
    updated.vip =
      updated.isPermanentVIP ||
      (!!updated.temporaryVIPEndingTime && new Date(updated.temporaryVIPEndingTime) > new Date());

    this.changes.set(this.diff(original, updated));
    this.saveError.set(null);
    this.pending.set(updated);
  }

  dismissConfirm(): void {
    if (!this.saving()) this.pending.set(null);
  }

  save(): void {
    const updated = this.pending();
    if (!updated) return;
    this.saving.set(true);
    this.saveError.set(null);
    this.service.update(updated).subscribe({
      next: (res) => {
        // Prefer the server's version; some APIs reply 204 with no body.
        this.player.set(res ?? updated);
        this.saving.set(false);
        this.pending.set(null);
        this.editing.set(false);
        this.saved.set(true);
      },
      error: () => {
        this.saving.set(false);
        this.saveError.set("Couldn't save the changes. Please try again.");
      },
    });
  }

  onDeleted(): void {
    this.router.navigate(['/admin/players']);
  }

  private diff(a: Player, b: Player): Change[] {
    const out: Change[] = [];
    const add = (label: string, from: string, to: string) => {
      if (from !== to) out.push({ label, from, to });
    };
    const dash = (s: string | null) => s ?? '—';
    add('Login', dash(a.login), dash(b.login));
    add('Nickname', a.nickname, b.nickname);
    add('Games played', String(a.playedGames), String(b.playedGames));
    add('Wins', String(a.wins), String(b.wins));
    add('Permanent VIP', a.isPermanentVIP ? 'Yes' : 'No', b.isPermanentVIP ? 'Yes' : 'No');
    const fmt = (s: string | null) => (s ? new Date(s).toLocaleString() : '—');
    if (a.temporaryVIPEndingTime !== b.temporaryVIPEndingTime) {
      add('Temporary VIP ends', fmt(a.temporaryVIPEndingTime), fmt(b.temporaryVIPEndingTime));
    }
    return out;
  }
}
