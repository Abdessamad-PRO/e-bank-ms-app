 import {Component, inject} from '@angular/core';
 import {FormsModule} from '@angular/forms';
 import {HttpClient} from '@angular/common/http';
 import {Observable} from 'rxjs';
 import {AsyncPipe} from '@angular/common';
 import {MarkdownComponent} from 'ngx-markdown';
 import {LoadingService} from '../services/loading.service';

@Component({
  selector: 'app-bot-ui',
  imports: [
    FormsModule,
    AsyncPipe,
    MarkdownComponent
  ],
  templateUrl: './bot-ui.component.html',
  styleUrl: './bot-ui.component.css'
})
export class BotUiComponent {
 query:any;
 http=inject(HttpClient);
 response$! : Observable<any>
  public loadingService = inject(LoadingService)
  protected askAgent() {
    this.response$ = this.http
      .get("http://localhost:9999/EBANKBOT/chat?query="+this.query, {responseType:"text"})
  }
}
