import { Component, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { AuthService } from './auth.service';

@Component({
  selector: 'app-login',
  standalone: true,
  imports: [CommonModule],
  template: `
    <div class="container mt-5">

      <h2>E-Bank</h2>

      <div *ngIf="!auth.isAuthenticated()">
        <p>Connectez-vous à votre espace bancaire.</p>

        <button class="btn btn-primary"
                (click)="auth.login()">
          Se connecter
        </button>
      </div>

      <div *ngIf="auth.isAuthenticated()">

        <h4>Bienvenue {{ auth.getUsername() }}</h4>

        <p>Email : {{ auth.getEmail() }}</p>

        <p>Rôles : {{ auth.getRoles().join(', ') }}</p>

        <div *ngIf="auth.isClient()">
          <p>Vous êtes connecté comme client.</p>
        </div>

        <div *ngIf="auth.isConseiller()">
          <p>Vous êtes connecté comme conseiller.</p>
        </div>

        <button class="btn btn-danger"
                (click)="auth.logout()">
          Déconnexion
        </button>

      </div>

    </div>
  `
})
export class LoginComponent {
  auth = inject(AuthService);
}
