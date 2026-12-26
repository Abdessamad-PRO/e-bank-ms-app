import { Component, ElementRef, HostListener, OnDestroy, ViewChild, inject, signal } from '@angular/core';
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
      <header [class.defile]="defile()">
        <div>Bonjour <b>{{ auth.getUsername() }}</b></div>
        <div class="notif" #notifRef>
          <button class="cloche" (click)="basculer($event)" aria-label="Notifications">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"
                 stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
              <path d="M18 8a6 6 0 0 0-12 0c0 7-3 9-3 9h18s-3-2-3-9"/>
              <path d="M13.7 21a2 2 0 0 1-3.4 0"/>
            </svg>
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
        </div>
      </header>
      <main><router-outlet /></main>
    </div>`,
  styleUrl: './main-layout.component.css'
})
export class MainLayoutComponent implements OnDestroy {
  @ViewChild('notifRef') notifRef!: ElementRef<HTMLElement>;
  auth = inject(AuthService);
  notifs = inject(NotificationService);
  ouvert = signal(false);
  defile = signal(false);
  liens = this.auth.isConseiller()
    ? [{ url: '/conseiller', nom: 'Demandes', icone: 'bi-speedometer2' },
       { url: '/accounts', nom: 'Comptes', icone: 'bi-wallet2' },
       { url: '/bot', nom: 'Assistant IA', icone: 'bi-chat-dots' }]
    : [{ url: '/client', nom: 'Mes crédits', icone: 'bi-cash-coin' },
       { url: '/notifications', nom: 'Notifications', icone: 'bi-bell' }];
  private suivi: Subscription = this.notifs.demarrer();

  basculer(event: MouseEvent) {
    event.stopPropagation();
    this.ouvert.update(v => !v);
    if (this.ouvert()) this.notifs.marquerLues();
  }

  /** Ferme le panneau quand on clique n'importe où ailleurs sur la page. */
  @HostListener('document:click', ['$event'])
  onClicDocument(event: MouseEvent) {
    if (this.ouvert() && this.notifRef && !this.notifRef.nativeElement.contains(event.target as Node)) {
      this.ouvert.set(false);
    }
  }

  /** Ajoute un flou à la barre du haut dès qu'on défile. */
  @HostListener('window:scroll')
  onDefile() {
    this.defile.set(window.scrollY > 8);
  }

  ngOnDestroy() { this.suivi.unsubscribe(); }
}
