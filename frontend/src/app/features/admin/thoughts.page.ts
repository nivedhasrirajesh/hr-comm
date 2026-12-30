import { Component, inject } from '@angular/core';
import { MatButton } from '@angular/material/button';
import { MatDialog } from '@angular/material/dialog';
import { MatIcon } from '@angular/material/icon';
import { ApiService } from '../../core/api.service';
import { todayIso } from '../../core/dates';
import { createLoader } from '../../core/loader';
import { Thought } from '../../core/models';
import { ToastService } from '../../core/toast.service';
import { ConfirmService } from '../../shared/confirm.dialog';
import { DateBlock } from '../../shared/date-block';
import { ItemActions } from '../../shared/item-actions';
import { PageHeader } from '../../shared/page-header';
import { StateView } from '../../shared/state-view';
import { StatusChip } from '../../shared/status-chip';
import { ThoughtDialog } from './thought.dialog';

@Component({
  imports: [DateBlock, ItemActions, MatButton, MatIcon, PageHeader, StateView, StatusChip],
  template: `
    <app-page-header heading="Daily thoughts" text="One thought per day on every employee dashboard. A day without one shows the latest earlier thought.">
      <button matButton="filled" type="button" (click)="edit()"><mat-icon>add</mat-icon>Add thought</button>
    </app-page-header>
    <app-state [loading]="loader.loading()" [hasData]="!!loader.data()" [error]="loader.error()" (retry)="loader.reload()"
               [empty]="loader.data()?.length === 0" emptyIcon="format_quote" emptyText="No thoughts yet. Add the first one.">
      <section class="card">
        <ul class="rows">
          @for (thought of loader.data(); track thought.id) {
            <li>
              <app-date-block [date]="thought.date" />
              <div class="wrap">
                @if (thought.date === today) { <app-status [label]="todayLabel" /> }
                <p>{{ thought.content }}</p>
                @if (thought.author) { <p class="muted small">{{ thought.author }}</p> }
              </div>
              <app-item-actions [name]="'the thought for ' + thought.date" [canEdit]="thought.date >= today" (edit)="edit(thought)" (remove)="remove(thought)" />
            </li>
          }
        </ul>
      </section>
    </app-state>
  `,
  styles: 'li { display: flex; align-items: center; gap: 1rem; } li > div { flex: 1; }',
})
export class ThoughtsPage {
  private readonly api = inject(ApiService);
  private readonly dialog = inject(MatDialog);
  private readonly confirm = inject(ConfirmService);
  private readonly toast = inject(ToastService);

  protected readonly today = todayIso();
  protected readonly todayLabel = { text: 'Today', tone: 'good' } as const;
  protected readonly loader = createLoader(() => this.api.thoughts.list());

  protected edit(thought?: Thought): void {
    this.dialog.open(ThoughtDialog, { data: thought, width: '520px' }).afterClosed().subscribe((saved) => {
      if (saved) {
        this.toast.success(thought ? 'Thought updated' : 'Thought added');
        this.loader.reload();
      }
    });
  }

  protected remove(thought: Thought): void {
    this.confirm.delete('thought', thought.content, () => this.api.thoughts.delete(thought.id)).subscribe(() => {
      this.toast.success('Thought deleted');
      this.loader.reload();
    });
  }
}
