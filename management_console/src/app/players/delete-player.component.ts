import { Component, inject, input, output, signal } from '@angular/core';
import { ConfirmDialogComponent } from '../shared/confirm-dialog.component';
import { Player } from './player.model';
import { PlayerService } from './player.service';

/**
 * Delete button with a two-screen confirmation flow.
 * The DELETE request is only sent after the second screen is confirmed.
 */
@Component({
  selector: 'app-delete-player',
  imports: [ConfirmDialogComponent],
  template: `
    <button type="button" class="danger-link" (click)="step.set(1)">Delete</button>

    @if (step() === 1) {
      <app-confirm-dialog
        title="Delete player?"
        confirmLabel="Continue"
        [danger]="true"
        (confirmed)="step.set(2)"
        (cancelled)="close()">
        <p>You are about to delete <strong>{{ player().nickname }}</strong>.</p>
      </app-confirm-dialog>
    } @else if (step() === 2) {
      <app-confirm-dialog
        title="This cannot be undone"
        confirmLabel="Yes, delete permanently"
        [danger]="true"
        [busy]="busy()"
        [error]="error()"
        (confirmed)="delete()"
        (cancelled)="close()">
        <p>
          <strong>{{ player().nickname }}</strong> and all their data will be permanently
          removed. This is the final confirmation.
        </p>
        <p class="mono">{{ player().UUID }}</p>
      </app-confirm-dialog>
    }
  `,
})
export class DeletePlayerComponent {
  private readonly service = inject(PlayerService);

  player = input.required<Player>();
  deleted = output<Player>();

  readonly step = signal<0 | 1 | 2>(0);
  readonly busy = signal(false);
  readonly error = signal<string | null>(null);

  close(): void {
    if (this.busy()) return;
    this.step.set(0);
    this.error.set(null);
  }

  delete(): void {
    const player = this.player();
    this.busy.set(true);
    this.error.set(null);
    this.service.delete(player.UUID).subscribe({
      next: () => {
        this.busy.set(false);
        this.step.set(0);
        this.deleted.emit(player);
      },
      error: () => {
        this.busy.set(false);
        this.error.set("Couldn't delete the player. Please try again.");
      },
    });
  }
}
