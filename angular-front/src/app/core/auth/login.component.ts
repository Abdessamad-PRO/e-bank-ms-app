import { Component, OnInit, inject } from '@angular/core';
import { Router } from '@angular/router';
import { AuthService } from './auth.service';

@Component({
  selector: 'app-login',
  template: `
    <div class="page"><div class="carte">
      <section>
        <img src="logo.svg" alt="Logo E-Bank">
        <h1>E-Bank</h1>
        <p>Connectez-vous pour suivre vos demandes de crédit.</p>
        <button (click)="auth.login()">Se connecter</button>
      </section>
      <aside>
        <h2>Votre crédit, de la demande à la décision</h2>
        <p><i class="bi bi-send"></i> Dépôt en ligne ou depuis Telegram</p>
        <p><i class="bi bi-bell"></i> Notification dès la réponse</p>
        <p><i class="bi bi-shield-lock"></i> Connexion sécurisée</p>
      </aside>
    </div></div>`,
  styles: `
    .page{min-height:100vh;display:grid;place-items:center;padding:1rem;background:#eaf0fb}
    .carte{display:flex;flex-wrap:wrap;width:min(900px,100%);background:#fff;border-radius:24px;overflow:hidden;box-shadow:0 30px 60px rgba(10,42,94,.18)}
    section,aside{flex:1 1 300px;padding:3rem 2.5rem}
    aside{color:#fff;background:linear-gradient(150deg,#0A2A5E,#1F5EFF 70%,#7C3AED)}
    img{width:76px;margin-bottom:1rem} h1,h2{font-weight:800} h2{margin-bottom:2rem}
    button{width:100%;margin-top:1.5rem;padding:.9rem;border:0;border-radius:12px;background:#1F5EFF;color:#fff;font-weight:700;transition:.2s}
    button:hover{background:#0A2A5E;transform:translateY(-3px);box-shadow:0 10px 20px rgba(31,94,255,.3)}
    aside p{display:flex;gap:.8rem}`
})
export class LoginComponent implements OnInit {
  auth = inject(AuthService);
  private router = inject(Router);

  ngOnInit() {
    if (this.auth.isAuthenticated()) {
      void this.router.navigateByUrl(this.auth.isConseiller() ? '/conseiller' : '/client');
    }
  }
}
