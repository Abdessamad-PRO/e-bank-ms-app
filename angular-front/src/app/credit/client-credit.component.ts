import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { DatePipe, DecimalPipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { DonutComponent } from '../shared/donut.component';
import { CreditService, Demande, LIBELLES } from './credit.service';

@Component({
  selector: 'app-client-credit',
  imports: [DonutComponent, FormsModule, DatePipe, DecimalPipe],
  templateUrl: './client-credit.component.html'
})
export class ClientCreditComponent implements OnInit {
  private readonly api = inject(CreditService);
  readonly libelles = LIBELLES;

  montant: number | null = null;
  duree: number | null = null;

  readonly aConfirmer = signal(false);
  readonly envoi = signal(false);
  readonly reference = signal('');
  readonly erreur = signal('');
  readonly demandes = signal<Demande[]>([]);

  readonly code = signal('');

  lierTelegram() {
    this.api.codeTelegram().subscribe({
      next: r => this.code.set(r.code),
      error: () => this.erreur.set('Impossible de générer le code.')
    });
  }

  private parts(champ: 'statut' | 'canal', valeurs: [string, string, string][]) {
    return valeurs.map(([cle, nom, couleur]) =>
      ({ nom, couleur, valeur: this.demandes().filter(d => d[champ] === cle).length }));
  }
  readonly parStatut = computed(() => this.parts('statut', [
    ['EN_ATTENTE', 'En attente', '#F5A623'], ['ACCEPTEE', 'Acceptées', '#12A97B'], ['REFUSEE', 'Refusées', '#E0364C']]));
  readonly parCanal = computed(() => this.parts('canal', [
    ['ANGULAR', 'Application web', '#1F5EFF'], ['TELEGRAM', 'Telegram', '#7C3AED'], ['DISCORD', 'Discord', '#12A97B']]));

  ngOnInit() {
    this.charger();
  }

  charger() {
    this.api.mesDemandes().subscribe({
      next: d => this.demandes.set(d),
      error: () => this.erreur.set('Impossible de charger vos demandes.')
    });
  }

  // Étape 1 : récapitulatif, rien n'est encore envoyé
  recapituler() {
    this.reference.set('');
    this.erreur.set('');
    this.aConfirmer.set(true);
  }

  // Étape 2 : envoi seulement après confirmation
  confirmer() {
    this.envoi.set(true);
    this.api.deposer(this.montant!, this.duree!).subscribe({
      next: d => {
        this.reference.set(d.reference);
        this.aConfirmer.set(false);
        this.envoi.set(false);
        this.montant = this.duree = null;
        this.charger();
      },
      error: () => {
        this.erreur.set('Le dépôt a échoué. Vérifiez « Mes demandes » avant de réessayer.');
        this.envoi.set(false);
        this.charger();
      }
    });
  }
}
