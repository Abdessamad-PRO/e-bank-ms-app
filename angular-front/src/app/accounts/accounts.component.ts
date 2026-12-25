import {Component, inject, signal} from '@angular/core';
import {HttpClient} from '@angular/common/http';
import {AsyncPipe} from '@angular/common';
import {AccountListState, AccountModel, RequestStatus} from './model/account.model';
import {catchError, map, Observable, of, tap} from 'rxjs';
import {LoadingService} from '../services/loading.service';

import {DonutComponent, Part} from '../shared/donut.component';

@Component({
  selector: 'app-accounts',
  imports: [
    AsyncPipe, DonutComponent
  ],
  templateUrl: './accounts.component.html',
  styleUrl: './accounts.component.css'
})
export class AccountsComponent {
  private http = inject(HttpClient);
  public loadService = inject(LoadingService)
  parts = signal<Part[]>([]);
  accounts$: Observable<AccountListState>  = this.http.get<AccountModel[]>
  ("http://localhost:9999/EBANKSERVICE/accounts")
    .pipe(
      tap(resp => this.parts.set([['SAVING-ACCOUNT','Épargne','#7C3AED'], ['CURRENT-ACCOUNT','Courant','#1F5EFF']]
        .map(([type, nom, couleur]) => ({nom, couleur,
          valeur: Math.round(resp.filter(a => a.type === type).reduce((s, a) => s + (a.balance || 0), 0))})))),
      map(resp=>{
        return {accounts:resp, status:RequestStatus.SUCCESS}
      }),
      catchError((err,caught)=>{
        return of({status:RequestStatus.ERROR, errorMessage:err.statusText})
      })
    )

  protected readonly RequestStatus = RequestStatus;

  formatAccountId(id: string): string {
    if (!id) return '';
    // Format account ID with spaces for better readability
    return id.match(/.{1,4}/g)?.join(' ') || id;
  }

  formatBalance(balance: number): string {
    if (balance === null || balance === undefined) return '0,00 MAD';
    return new Intl.NumberFormat('fr-FR', {
      style: 'currency',
      currency: 'MAD'
    }).format(balance);
  }

  formatDate(date: string): string {
    if (!date) return '';
    const d = new Date(date);
    return new Intl.DateTimeFormat('fr-FR', {
      day: '2-digit',
      month: 'long',
      year: 'numeric'
    }).format(d);
  }
}
