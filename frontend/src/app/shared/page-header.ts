import { Component, input } from '@angular/core';

/** Page title with an optional line of text. Buttons go between the tags. */
@Component({
  selector: 'app-page-header',
  template: `
    <div>
      <h1>{{ heading() }}</h1>
      @if (text()) { <p class="muted">{{ text() }}</p> }
    </div>
    <div class="actions"><ng-content /></div>
  `,
  styles: `
    :host { display: flex; flex-wrap: wrap; align-items: center; justify-content: space-between; gap: 1rem; margin-bottom: 1.5rem; }
    p { margin-top: .3rem; }
    .actions:empty { display: none; }
  `,
})
export class PageHeader {
  readonly heading = input.required<string>();
  readonly text = input('');
}
