import {Component, inject} from '@angular/core';
import {HttpClient} from '@angular/common/http';
import {AsyncPipe} from '@angular/common';
import {AccountListState, AccountModel, RequestStatus} from './model/account.model';
import {catchError, map, Observable, of} from 'rxjs';
import {LoadingService} from '../services/loading.service';

@Component({
  selector: 'app-accounts',
  imports: [
    AsyncPipe
  ],
  templateUrl: './accounts.component.html',
  styleUrl: './accounts.component.css'
})
export class AccountsComponent {
  private http = inject(HttpClient);
  public loadService = inject(LoadingService)
  accounts$: Observable<AccountListState>  = this.http.get<AccountModel[]>
  ("http://localhost:9999/EBANKSERVICE/accounts")
    .pipe(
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
    if (balance === null || balance === undefined) return '0,00 €';
    return new Intl.NumberFormat('fr-FR', {
      style: 'currency',
      currency: 'EUR'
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
