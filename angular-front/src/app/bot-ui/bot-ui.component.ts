import { Component, ElementRef, effect, inject, viewChild } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { MarkdownComponent } from 'ngx-markdown';
import { ChatService } from '../services/chat.service';

@Component({
  selector: 'app-bot-ui',
  imports: [FormsModule, MarkdownComponent],
  templateUrl: './bot-ui.component.html',
  styleUrl: './bot-ui.component.css'
})
export class BotUiComponent {
  chat = inject(ChatService);
  query = '';
  private zone = viewChild<ElementRef<HTMLElement>>('zone');

  constructor() {
    // Descend automatiquement au dernier message
    effect(() => {
      this.chat.messages();
      const el = this.zone()?.nativeElement;
      if (el) setTimeout(() => el.scrollTop = el.scrollHeight);
    });
  }

  envoyer() {
    const question = this.query.trim();
    if (!question || this.chat.enCours()) return;
    this.query = '';
    this.chat.envoyer(question);
  }
}
