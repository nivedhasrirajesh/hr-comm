import { Component } from '@angular/core';
import { Logo } from '../../shared/logo';

/** The two-column frame of the sign-in and forgot-password pages. */
@Component({
  selector: 'app-auth-layout',
  imports: [Logo],
  template: `
    <aside>
      <app-logo />
      <p>Company news, holidays and HR requests, all in one place.</p>
      <svg viewBox="0 0 420 210" aria-hidden="true">
        <g transform="rotate(-6 90 120)">
          <rect x="24" y="50" width="120" height="136" rx="16" fill="#fff" />
          <path d="M24 66a16 16 0 0 1 16-16h88a16 16 0 0 1 16 16v18H24z" fill="#f2b84b" />
          <path d="M52 112h64M52 134h64M52 156h36" stroke="#c9d6d3" stroke-width="8" stroke-linecap="round" />
        </g>
        <g transform="rotate(4 220 100)">
          <rect x="160" y="30" width="120" height="136" rx="16" fill="#fff" />
          <path d="M160 46a16 16 0 0 1 16-16h88a16 16 0 0 1 16 16v18H160z" fill="#8cc5bd" />
          <path d="m192 116 20 20 38-40" fill="none" stroke="#0f5b57" stroke-width="10" stroke-linecap="round" stroke-linejoin="round" />
        </g>
        <path d="M312 62h76a16 16 0 0 1 16 16v52a16 16 0 0 1-16 16h-44l-24 20v-20h-8a16 16 0 0 1-16-16V78a16 16 0 0 1 16-16z" fill="#fff" />
        <path d="M322 92h56M322 114h36" stroke="#0f5b57" stroke-width="8" stroke-linecap="round" />
      </svg>
    </aside>
    <main><div class="panel"><ng-content /></div></main>
  `,
  styles: `
    :host { display: grid; grid-template-columns: minmax(0, 5fr) minmax(0, 6fr); min-height: 100dvh; background: var(--surface); }
    aside {
      --logo-back: #fff; --logo-front: var(--brand);
      display: flex; flex-direction: column; justify-content: space-between; gap: 2rem;
      background: var(--brand-dark); color: #fff; padding: 2.5rem;
    }
    p { font-size: clamp(1.5rem, 2.6vw, 2.25rem); font-weight: 650; line-height: 1.2; letter-spacing: -.02em; max-width: 16ch; text-wrap: balance; }
    aside svg { width: 100%; max-width: 440px; }
    main { display: grid; place-items: center; padding: 2rem 1.5rem; }
    .panel { width: 100%; max-width: 400px; }
    @media (max-width: 767px) {
      :host { grid-template-columns: minmax(0, 1fr); grid-template-rows: auto 1fr; }
      aside { padding: 1.25rem 1.5rem; }
      aside p, aside svg { display: none; }
      main { place-items: start center; padding-top: 2.5rem; }
    }
  `,
})
export class AuthLayout {}
