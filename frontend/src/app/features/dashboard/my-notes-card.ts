import { DatePipe } from '@angular/common';
import { Component, computed, inject } from '@angular/core';
import { RouterLink } from '@angular/router';
import { ApiService } from '../../core/api.service';
import { todayIso } from '../../core/dates';
import { createLoader } from '../../core/loader';
import { StateView } from '../../shared/state-view';

const MAX_NOTES = 4;

/** The next private notes of the user. */
@Component({
  selector: 'app-my-notes-card',
  imports: [DatePipe, RouterLink, StateView],
  template: `
    <section class="card">
      <div class="card-head">
        <h2>My notes</h2>
        <a class="plain-link small" routerLink="/calendar">Open calendar</a>
      </div>
      <app-state [loading]="loader.loading()" [hasData]="!!loader.data()" [error]="loader.error()" (retry)="loader.reload()">
        <ul>
          @for (note of upcoming(); track note.id) {
            <li>
              <a routerLink="/calendar" [queryParams]="{ date: note.date }" [class]="'note-' + note.color">
                <strong class="wrap">{{ note.title }}</strong>
                <span>{{ note.date === today ? 'Today' : (note.date | date: 'd MMM') }}{{ note.time ? ', ' + note.time.slice(0, 5) : '' }}</span>
              </a>
            </li>
          } @empty {
            <li class="muted">No notes coming up. Pick a day in the calendar to add one.</li>
          }
        </ul>
      </app-state>
    </section>
  `,
  styles: `
    ul { display: grid; gap: .5rem; }
    li a { display: flex; justify-content: space-between; gap: 1rem; padding: .55rem .8rem; border-radius: 9px; background: var(--note-tint); color: var(--ink); text-decoration: none; }
    li a:hover strong { text-decoration: underline; text-underline-offset: 3px; }
    strong { font-weight: 600; }
    a span { white-space: nowrap; color: var(--note); font-weight: 600; font-size: .875rem; line-height: 1.7; }
  `,
})
export class MyNotesCard {
  private readonly api = inject(ApiService);
  protected readonly loader = createLoader(() => this.api.notes.list());
  protected readonly today = todayIso();
  protected readonly upcoming = computed(() =>
    (this.loader.data() ?? []).filter((note) => note.date >= this.today).slice(0, MAX_NOTES));
}
