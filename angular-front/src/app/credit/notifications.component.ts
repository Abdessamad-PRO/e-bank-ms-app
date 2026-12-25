import { Component, OnInit, inject, signal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { HttpClient } from '@angular/common/http';

interface Notification {
  id: number;
  message: string;
  date: string;
}

@Component({
  selector: 'app-notifications',
  imports: [DatePipe],
  template: `
    <div class="container mt-4">
      <div class="d-flex justify-content-between mb-2">
        <h3>Mes notifications</h3>
        <button class="btn btn-outline-secondary btn-sm" (click)="charger()">Actualiser</button>
      </div>
      @if (erreur()) {
        <div class="alert alert-danger">Service de notifications indisponible.</div>
      }
      <ul class="list-group">
        @for (n of notifications(); track n.id) {
          <li class="list-group-item">
            {{ n.message }} <small class="text-muted">({{ n.date | date:'dd/MM/yyyy HH:mm' }})</small>
          </li>
        } @empty {
          <li class="list-group-item">Aucune notification.</li>
        }
      </ul>
    </div>
  `
})
export class NotificationsComponent implements OnInit {
  private readonly http = inject(HttpClient);
  readonly notifications = signal<Notification[]>([]);
  readonly erreur = signal(false);

  ngOnInit() {
    this.charger();
  }

  charger() {
    this.erreur.set(false);
    this.http.get<Notification[]>('http://localhost:9999/NOTIFICATIONSERVICE/notifications').subscribe({
      next: n => this.notifications.set(n),
      error: () => this.erreur.set(true)
    });
  }
}
