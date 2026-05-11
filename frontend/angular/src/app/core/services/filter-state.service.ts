import { Injectable } from '@angular/core';

export interface FilterState {
  filters: Record<string, unknown>;
  page: number;
  sessionId: string;
}

@Injectable({ providedIn: 'root' })
export class FilterStateService {
  private readonly SESSION_KEY = 'oms_session_id';
  private states = new Map<string, FilterState>();
  private readonly sessionId: string;

  constructor() {
    // Get or create a session ID stored in sessionStorage
    let id = sessionStorage.getItem(this.SESSION_KEY);
    if (!id) {
      id = Date.now().toString(36) + Math.random().toString(36).slice(2);
      sessionStorage.setItem(this.SESSION_KEY, id);
    }
    this.sessionId = id;
  }

  save(key: string, state: Omit<FilterState, 'sessionId'>): void {
    this.states.set(key, { ...state, sessionId: this.sessionId });
  }

  load(key: string): FilterState | null {
    const state = this.states.get(key);
    if (!state || state.sessionId !== this.sessionId) {
      this.states.delete(key);
      return null;
    }
    return state;
  }

  clear(key: string): void {
    this.states.delete(key);
  }
}
