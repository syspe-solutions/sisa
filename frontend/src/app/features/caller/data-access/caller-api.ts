import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';

import { environment } from '../../../../environments/environment';
import { CalledPanelEvent, CalledPanelItem } from './caller-api.types';

@Injectable({ providedIn: 'root' })
export class CallerApi {
  private readonly baseUrl = `${environment.apiUrl}/calleds`;

  /**
   * Opens the panel SSE stream: a `snapshot` event with the current panel,
   * then one `called` event per new check-in, most recent first.
   */
  streamPanel(): Observable<CalledPanelEvent> {
    return new Observable<CalledPanelEvent>((subscriber) => {
      const eventSource = new EventSource(`${this.baseUrl}/panel`);

      eventSource.addEventListener('snapshot', (event: MessageEvent<string>) => {
        subscriber.next({ type: 'snapshot', items: JSON.parse(event.data) as CalledPanelItem[] });
      });

      eventSource.addEventListener('called', (event: MessageEvent<string>) => {
        subscriber.next({ type: 'called', item: JSON.parse(event.data) as CalledPanelItem });
      });

      // EventSource retries transient drops on its own; only a closed
      // connection (server gave up, e.g. after a non-2xx response) is fatal.
      eventSource.onerror = () => {
        if (eventSource.readyState === EventSource.CLOSED) {
          subscriber.error(new Error('Called panel stream connection lost'));
        }
      };

      return () => eventSource.close();
    });
  }
}
