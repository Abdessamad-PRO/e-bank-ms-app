import { Component, inject } from '@angular/core';
import { RouterLink } from '@angular/router';
import { AuthService } from './auth.service';

@Component({
  selector: 'app-login',
  imports: [RouterLink],
  template: `
    <section class="accueil">
      <img src="logo.svg" alt="Logo E-Bank">
      @if (auth.isAuthenticated()) {
        <h1>Bonjour {{ auth.getUsername() }}</h1>
        @if (auth.isClient()) {
          <p>Déposez une demande de crédit et suivez sa décision.</p>
          <a class="btn btn-primary btn-lg" routerLink="/client">Voir mes crédits</a>
        }
        @if (auth.isConseiller()) {
          <p>Des clients attendent peut-être votre décision.</p>
          <a class="btn btn-primary btn-lg" routerLink="/conseiller">Traiter les demandes</a>
        }
      } @else {
        <h1>Votre projet commence ici</h1>
        <p>Demandez un crédit en ligne ou depuis Telegram, et suivez la réponse de votre conseiller.</p>
        <button class="btn btn-primary btn-lg" (click)="auth.login()">Se connecter</button>
      }
    </section>
  `,
  styles: `
    .accueil{min-height:calc(100vh - 70px);display:flex;flex-direction:column;justify-content:center;align-items:flex-start;
      padding:2rem 8vw;color:#fff;background:radial-gradient(circle at 85% 20%,#11805F 0,transparent 45%),#0E2A47}
    img{width:110px;margin-bottom:2rem;border:2px solid #D9A441;border-radius:28px;animation:pose .8s ease-out}
    h1{font-weight:800;font-size:clamp(2rem,5vw,3.6rem);max-width:14ch}
    p{font-size:1.2rem;max-width:45ch;color:#c5d3e3;margin-bottom:2rem}
    @keyframes pose{from{opacity:0;transform:rotate(-12deg) scale(.7)}}
  `
})
export class LoginComponent {
  auth = inject(AuthService);
}
