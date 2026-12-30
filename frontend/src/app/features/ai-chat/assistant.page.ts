import { Component, ElementRef, afterRenderEffect, inject, signal, viewChild } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { MatButton, MatIconButton } from '@angular/material/button';
import { MatIcon } from '@angular/material/icon';
import { ApiService } from '../../core/api.service';
import { errorMessage } from '../../core/errors';
import { PageHeader } from '../../shared/page-header';

interface Message { from: 'user' | 'assistant' | 'error'; text: string; sources?: string[]; }

@Component({
  imports: [FormsModule, MatButton, MatIcon, MatIconButton, PageHeader],
  templateUrl: './assistant.page.html',
  styleUrl: './assistant.page.scss',
})
export class AssistantPage {
  private readonly api = inject(ApiService);
  private readonly log = viewChild.required<ElementRef<HTMLElement>>('log');

  protected readonly suggestions = [
    'How many leave days do I have?', 'What is the notice period?', 'What are the working hours?',
    'When is the next holiday?', 'How do I resign?',
  ];
  protected readonly messages = signal<Message[]>([]);
  protected readonly waiting = signal(true);
  protected question = '';

  constructor() {
    // The dashboard can hand over a question. Clear it so that a reload does not ask again.
    const handedOver = history.state?.question;
    if (typeof handedOver === 'string') {
      history.replaceState({ ...history.state, question: undefined }, '');
    }
    this.api.chatHistory().subscribe({
      next: (entries) => {
        this.messages.set(entries.flatMap((entry): Message[] => [
          { from: 'user', text: entry.question }, { from: 'assistant', text: entry.answer },
        ]));
        this.start(handedOver);
      },
      // Old messages are nice to have. The chat also works without them.
      error: () => this.start(handedOver),
    });
    afterRenderEffect(() => {
      this.messages();
      this.waiting();
      const element = this.log().nativeElement;
      element.scrollTop = element.scrollHeight;
    });
  }

  private start(question: unknown): void {
    this.waiting.set(false);
    if (typeof question === 'string') {
      this.ask(question);
    }
  }

  protected send(): void {
    if (this.ask(this.question)) {
      this.question = '';
    }
  }

  /** Returns false when the question was not sent. */
  protected ask(question: string): boolean {
    const text = question.trim();
    if (!text || this.waiting()) {
      return false;
    }
    this.add({ from: 'user', text });
    this.waiting.set(true);
    this.api.askAssistant(text).subscribe({
      next: (result) => {
        this.waiting.set(false);
        this.add({ from: 'assistant', text: result.answer, sources: result.sources });
      },
      error: (problem) => {
        this.waiting.set(false);
        this.add({ from: 'error', text: errorMessage(problem) });
      },
    });
    return true;
  }

  private add(message: Message): void {
    this.messages.update((messages) => [...messages, message]);
  }
}
