import { Component, input } from '@angular/core';
import { MatButton } from '@angular/material/button';
import { RouterLink } from '@angular/router';

/** Used for "page not found" and "no access". The texts come from the route data. */
@Component({
  imports: [MatButton, RouterLink],
  template: `
    <section class="card">
      <h1>{{ heading() }}</h1>
      <p class="muted">{{ text() }}</p>
      <a matButton="filled" routerLink="/dashboard">Go to the dashboard</a>
    </section>
  `,
  styles: `
    section { display: grid; gap: .75rem; justify-items: start; max-width: 34rem; padding: 2rem; }
    a { margin-top: .5rem; }
  `,
})
export class MessagePage {
  readonly heading = input('');
  readonly text = input('');
}
