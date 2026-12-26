import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';

export type Statut = 'EN_ATTENTE' | 'ACCEPTEE' | 'REFUSEE';

export interface Demande {
  reference: string;
  clientNom: string;
  montant: number;
  dureeMois: number;
  statut: Statut;
  canal: 'ANGULAR' | 'TELEGRAM' | 'DISCORD';
  motif?: string;
  dateDepot: string;
  dateDecision?: string;
}

export interface TableauDeBord {
  enAttente: number;
  acceptees: number;
  refusees: number;
  delaiMoyenSecondes: number;
}

export const LIBELLES: Record<Statut, string> = {
  EN_ATTENTE: 'En attente',
  ACCEPTEE: 'Acceptée',
  REFUSEE: 'Refusée'
};

@Injectable({ providedIn: 'root' })
export class CreditService {
  private readonly http = inject(HttpClient);
  private readonly url = 'http://localhost:9999/CREDITSERVICE/credits';

  deposer(montant: number, dureeMois: number) {
    return this.http.post<Demande>(this.url, { montant, dureeMois });
  }

  codeTelegram() {
    return this.http.post<{ code: string }>('http://localhost:9999/CREDITSERVICE/telegram/code', {});
  }

  mesDemandes() {
    return this.http.get<Demande[]>(`${this.url}/mes-demandes`);
  }

  toutes() {
    return this.http.get<Demande[]>(this.url);
  }

  decider(reference: string, acceptee: boolean, motif: string) {
    return this.http.put<Demande>(`${this.url}/${reference}/decision`, { acceptee, motif });
  }

  tableauDeBord(du: string, au: string) {
    let params = new HttpParams();
    if (du) params = params.set('du', du);
    if (au) params = params.set('au', au);
    return this.http.get<TableauDeBord>(`${this.url}/tableau-de-bord`, { params });
  }
}
