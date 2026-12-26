import { Injectable, inject, signal } from '@angular/core';
import { HttpClient, HttpContext, HttpDownloadProgressEvent, HttpEventType } from '@angular/common/http';
import { AuthService } from '../core/auth/auth.service';
import { SILENCIEUX } from '../interceptors/loading-interceptor.interceptor';

export interface Message { moi: boolean; texte: string; }

// Service unique : la discussion survit aux changements de page et au rechargement
@Injectable({ providedIn: 'root' })
export class ChatService {
  private http = inject(HttpClient);
  private cle = 'chat-' + inject(AuthService).getUsername();
  readonly messages = signal<Message[]>(JSON.parse(sessionStorage.getItem(this.cle) ?? '[]'));
  readonly enCours = signal(false);

  envoyer(question: string) {
    this.messages.update(m => [...m, { moi: true, texte: question }, { moi: false, texte: '' }]);
    this.enCours.set(true);
    this.http.get('http://localhost:9999/EBANKBOT/chatStream', {
      params: { query: question }, responseType: 'text', observe: 'events', reportProgress: true,
      context: new HttpContext().set(SILENCIEUX, true)
    }).subscribe({
      next: e => {
        if (e.type === HttpEventType.DownloadProgress) this.repondre((e as HttpDownloadProgressEvent).partialText ?? '');
        if (e.type === HttpEventType.Response) { this.repondre(e.body ?? ''); this.terminer(); }
      },
      error: () => { this.repondre('Assistant indisponible. Réessayez.'); this.terminer(); }
    });
  }

  effacer() {
    this.messages.set([]);
    sessionStorage.removeItem(this.cle);
  }

  private repondre(texte: string) {
    this.messages.update(m => [...m.slice(0, -1), { moi: false, texte }]);
  }

  private terminer() {
    this.enCours.set(false);
    sessionStorage.setItem(this.cle, JSON.stringify(this.messages()));
  }
}
