import { Component, computed, inject, input } from '@angular/core';
import { AuthService } from '../../core/auth.service';
import { MyResignation } from './my-resignation';
import { ReviewResignations } from './review-resignations';

/** Everyone submits and follows their own request here. Managers and HR also review requests. */
@Component({
  imports: [MyResignation, ReviewResignations],
  template: `@if (isEmployee()) { <app-my-resignation /> } @else { <app-review-resignations [startWithOwn]="view() === 'own'" /> }`,
})
export class ResignationPage {
  /** Filled from the address: /resignation?view=own */
  readonly view = input<string>();
  private readonly auth = inject(AuthService);
  protected readonly isEmployee = computed(() => this.auth.role() === 'EMPLOYEE');
}
