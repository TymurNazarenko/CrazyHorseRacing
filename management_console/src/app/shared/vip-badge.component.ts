import { DatePipe } from '@angular/common';
import { Component, input } from '@angular/core';
import { Player } from '../players/player.model';

@Component({
  selector: 'app-vip-badge',
  imports: [DatePipe],
  template: `
    @let p = player();
    <span class="badge" [class.vip]="p.vip">
      @if (p.isPermanentVIP) {
        Permanent VIP
      } @else if (p.vip) {
        VIP until {{ p.temporaryVIPEndingTime | date: 'mediumDate' }}
      } @else if (p.temporaryVIPEndingTime) {
        VIP expired {{ p.temporaryVIPEndingTime | date: 'mediumDate' }}
      } @else {
        Not VIP
      }
    </span>
  `,
})
export class VipBadgeComponent {
  player = input.required<Player>();
}
