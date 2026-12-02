import { Component, HostListener, input, output } from '@angular/core';

/** Modal confirmation screen. Body content is projected. */
@Component({
  selector: 'app-confirm-dialog',
  template: `
    <div class="backdrop" (click)="cancelled.emit()"></div>
    <div class="dialog" role="alertdialog" aria-modal="true" [attr.aria-label]="title()">
      <h2>{{ title() }}</h2>
      <div class="body"><ng-content /></div>
      @if (error()) {
        <p class="dialog-error" role="alert">{{ error() }}</p>
      }
      <div class="actions">
        <button type="button" (click)="cancelled.emit()" [disabled]="busy()">
          {{ cancelLabel() }}
        </button>
        <button type="button" class="confirm" [class.danger]="danger()"
                (click)="confirmed.emit()" [disabled]="busy()">
          {{ busy() ? 'Working…' : confirmLabel() }}
        </button>
      </div>
    </div>
  `,
  styles: `
    :host { position: fixed; inset: 0; z-index: 1000; display: grid; place-items: center; }
    .backdrop { position: absolute; inset: 0; background: rgba(0, 0, 0, 0.5); }
    .dialog {
      position: relative; background: #fff; color: #111; border-radius: 8px;
      padding: 1.25rem 1.5rem; width: min(50rem, calc(100vw - 2rem));
      max-height: calc(100vh - 2rem); overflow: auto;
      box-shadow: 0 10px 30px rgba(0, 0, 0, 0.3);
    }
    h2 { margin: 0 0 0.75rem; font-size: 1.15rem; }
    .body { margin-bottom: 1rem; }
    .dialog-error { color: #b00020; margin: 0 0 1rem; }
    .actions { display: flex; justify-content: flex-end; gap: 0.5rem; }
    .confirm.danger { background: #c62828; border-color: #c62828; color: #fff; }
  `,
})
export class ConfirmDialogComponent {
  title = input.required<string>();
  confirmLabel = input('Confirm');
  cancelLabel = input('Cancel');
  danger = input(false);
  busy = input(false);
  error = input<string | null>(null);

  confirmed = output<void>();
  cancelled = output<void>();

  @HostListener('document:keydown.escape')
  onEscape(): void {
    if (!this.busy()) this.cancelled.emit();
  }
}
