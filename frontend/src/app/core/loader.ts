import { DestroyRef, inject, signal } from '@angular/core';
import { Observable, Subscription } from 'rxjs';
import { errorMessage } from './errors';

/**
 * Loads data for a page and keeps track of the loading and error state.
 * Call it in a field initializer: readonly events = createLoader(() => this.api.events.list());
 */
export function createLoader<T>(source: () => Observable<T>) {
  const data = signal<T | null>(null);
  const loading = signal(true);
  const error = signal('');
  let current: Subscription | undefined;

  const reload = () => {
    current?.unsubscribe();
    loading.set(true);
    error.set('');
    current = source().subscribe({
      next: (value) => {
        data.set(value);
        loading.set(false);
      },
      error: (problem) => {
        error.set(errorMessage(problem));
        loading.set(false);
      },
    });
  };
  inject(DestroyRef).onDestroy(() => current?.unsubscribe());
  reload();
  return { data: data.asReadonly(), loading: loading.asReadonly(), error: error.asReadonly(), reload };
}
