import { Injectable, signal } from '@angular/core';

// Shared logging service: one instance for the whole application.
@Injectable({ providedIn: 'root' })
export class Logger {
  readonly entries = signal<string[]>([]);
  log(message: string): void {
    const entry = `${new Date().toLocaleTimeString()} - ${message}`;
    console.log(entry);
    this.entries.update(list => [...list.slice(-9), entry]);
  }
  clear(): void { this.entries.set([]); }
}
