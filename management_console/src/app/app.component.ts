import { Component } from '@angular/core';
import { RouterLink, RouterOutlet } from '@angular/router';

@Component({
  selector: 'app-root',
  imports: [RouterOutlet, RouterLink],
  template: `
    <header class="topbar">
      <a routerLink="/players" class="brand">Player management</a>
    </header>
    <main class="page"><router-outlet /></main>
  `,
})
export class AppComponent {}
