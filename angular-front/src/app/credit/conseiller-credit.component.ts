import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { DatePipe, DecimalPipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { HttpErrorResponse } from '@angular/common/http';
import { DonutComponent } from '../shared/donut.component';
import { CreditService, Demande, LIBELLES, TableauDeBord } from './credit.service';

@Component({
  selector: 'app-conseiller-credit',
  imports: [DonutComponent, FormsModule, DatePipe, DecimalPipe],
  templateUrl: './conseiller-credit.component.html'
})
export class ConseillerCreditComponent implements OnInit {
  private readonly api = inject(CreditService);
  readonly libelles = LIBELLES;

  du = '';
  au = '';
  motifs: Record<string, string> = {};

  readonly stats = signal<TableauDeBord | null>(null);
  readonly demandes = signal<Demande[]>([]);
  readonly erreur = signal('');

  private parts(champ: 'statut' | 'canal', valeurs: [string, string, string][]) {
    return valeurs.map(([cle, nom, couleur]) =>
      ({ nom, couleur, valeur: this.demandes().filter(d => d[champ] === cle).length }));
  }
  readonly parStatut = computed(() => this.parts('statut', [
    ['EN_ATTENTE', 'En attente', '#F5A623'], ['ACCEPTEE', 'Acceptées', '#12A97B'], ['REFUSEE', 'Refusées', '#E0364C']]));
  readonly parCanal = computed(() => this.parts('canal', [
    ['ANGULAR', 'Application web', '#1F5EFF'], ['TELEGRAM', 'Telegram', '#7C3AED'], ['DISCORD', 'Discord', '#12A97B']]));

  ngOnInit() {
    this.actualiser();
  }

  actualiser() {
    this.erreur.set('');
    this.chargerStats();
    this.api.toutes().subscribe({
      next: d => {
        // Initialise le champ motif de chaque demande : sinon le template
        // plante sur motifs[reference].trim() et le tableau ne s'affiche pas.
        for (const x of d) {
          if (!(x.reference in this.motifs)) this.motifs[x.reference] = '';
        }
        this.demandes.set(d);
      },
      error: () => this.erreur.set('Impossible de charger les demandes.')
    });
  }

  chargerStats() {
    this.api.tableauDeBord(this.du, this.au).subscribe({
      next: s => this.stats.set(s),
      error: () => this.erreur.set('Impossible de charger le tableau de bord.')
    });
  }

  decider(d: Demande, acceptee: boolean) {
    this.api.decider(d.reference, acceptee, (this.motifs[d.reference] ?? '').trim()).subscribe({
      next: () => this.actualiser(),
      error: (e: HttpErrorResponse) => {
        this.actualiser();
        this.erreur.set(e.status === 409 ? 'Cette demande a déjà été traitée.' : 'La décision a échoué.');
      }
    });
  }

  delai(secondes: number): string {
    if (secondes < 60) return `${Math.round(secondes)} s`;
    if (secondes < 3600) return `${Math.round(secondes / 60)} min`;
    return `${(secondes / 3600).toFixed(1)} h`;
  }
}
