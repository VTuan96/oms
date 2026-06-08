import { Injectable } from '@angular/core';

export interface AppConfig {
  apiUrl: string;
}

@Injectable({ providedIn: 'root' })
export class AppConfigService {
  private config: AppConfig = { apiUrl: '' };

  get apiUrl(): string {
    return this.config.apiUrl;
  }

  load(): Promise<void> {
    return fetch('/assets/config/config.json')
      .then(response => {
        if (!response.ok) {
          throw new Error(`Failed to load config: ${response.status}`);
        }
        return response.json();
      })
      .then((config: AppConfig) => {
        this.config = config;
      });
  }
}
