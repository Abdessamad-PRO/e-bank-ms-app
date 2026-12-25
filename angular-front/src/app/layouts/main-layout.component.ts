import { Component, OnDestroy, inject, signal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { Subscription } from 'rxjs';
import { AuthService } from '../core/auth/auth.service';
import { NotificationService } from '../services/notification.service';

@Component({
  selector: 'app-main-layout',
  imports: [DatePipe, RouterLink, RouterLinkActive, RouterOutlet],
  template: `
    <aside>
      <div class="marque"><img src="logo.svg" alt=""><span>E-Bank</span></div>
      @for (l of liens; track l.url) {
        <a [routerLink]="l.url" routerLinkActive="actif" [title]="l.nom"><i class="bi" [class]="l.icone"></i><span>{{ l.nom }}</span></a>
      }
      <button class="sortie" (click)="auth.logout()" title="Déconnexion"><i class="bi bi-box-arrow-left"></i><span>Déconnexion</span></button>
    </aside>
    <div class="zone">
      <header>
        <div>Bonjour <b>{{ auth.getUsername() }}</b></div>
        <button class="cloche" (click)="basculer()" aria-label="Notifications">
          <i class="bi bi-bell"></i>
          @if (notifs.nonLues()) { <em>{{ notifs.nonLues() }}</em> }
        </button>
        @if (ouvert()) {
          <div class="panneau">
            <h6>Notifications</h6>
            @for (n of notifs.liste(); track n.id) {
              <a [routerLink]="auth.isClient() ? '/client' : '/conseiller'" (click)="ouvert.set(false)">
                {{ n.message }}<small>{{ n.date | date:'dd/MM HH:mm' }}</small></a>
            } @empty { <p>Aucune notification.</p> }
          </div>
        }
      </header>
      <main><router-outlet /></main>
    </div>`,
  styleUrl: './main-layout.component.css'
})
export class MainLayoutComponent implements OnDestroy {
  auth = inject(AuthService);
  notifs = inject(NotificationService);
  ouvert = signal(false);
  liens = this.auth.isConseiller()
    ? [{ url: '/conseiller', nom: 'Demandes', icone: 'bi-speedometer2' },
       { url: '/accounts', nom: 'Comptes', icone: 'bi-wallet2' },
       { url: '/bot', nom: 'Assistant IA', icone: 'bi-chat-dots' }]
    : [{ url: '/client', nom: 'Mes crédits', icone: 'bi-cash-coin' },
       { url: '/notifications', nom: 'Notifications', icone: 'bi-bell' }];
  private suivi: Subscription = this.notifs.demarrer();

  basculer() {
    this.ouvert.update(v => !v);
    if (this.ouvert()) this.notifs.marquerLues();
  }

  ngOnDestroy() { this.suivi.unsubscribe(); }
}
