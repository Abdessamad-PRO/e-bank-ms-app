import { Injectable, computed, inject, signal } from '@angular/core';
import { HttpClient, HttpContext } from '@angular/common/http';
import { Observable, Subscription, catchError, map, of, switchMap, timer } from 'rxjs';
import { AuthService } from '../core/auth/auth.service';
import { SILENCIEUX } from '../interceptors/loading-interceptor.interceptor';

export interface Alerte { id: string; message: string; date: string; }

@Injectable({ providedIn: 'root' })
export class NotificationService {
  private http = inject(HttpClient);
  private auth = inject(AuthService);
  private vues = signal<string[]>([]);
  readonly liste = signal<Alerte[]>([]);
  readonly nonLues = computed(() => this.liste().filter(n => !this.vues().includes(n.id)).length);

  private get cle() { return 'vues-' + this.auth.getUsername(); }

  // Client : decisions recues. Conseiller : demandes en attente.
  demarrer(): Subscription {
    this.vues.set(JSON.parse(localStorage.getItem(this.cle) ?? '[]'));
    this.liste.set([]);
    const context = new HttpContext().set(SILENCIEUX, true);
    const api = 'http://localhost:9999/';
    const source: Observable<Alerte[]> = this.auth.isClient()
      ? this.http.get<any[]>(api + 'NOTIFICATIONSERVICE/notifications', { context }).pipe(
          map(l => l.map(n => ({ id: String(n.id), message: n.message, date: n.date }))))
      : this.http.get<any[]>(api + 'CREDITSERVICE/credits', { context }).pipe(
          map(l => l.filter(d => d.statut === 'EN_ATTENTE').map(d => ({
            id: d.reference, date: d.dateDepot,
            message: `Nouvelle demande ${d.reference} de ${d.clientNom} : ${d.montant} DH` }))));
    return timer(0, 8000)
      .pipe(switchMap(() => source.pipe(catchError(() => of(null)))))
      .subscribe(l => { if (l) this.liste.set(l); });
  }

  marquerLues() {
    this.vues.set(this.liste().map(n => n.id));
    localStorage.setItem(this.cle, JSON.stringify(this.vues()));
  }
}
