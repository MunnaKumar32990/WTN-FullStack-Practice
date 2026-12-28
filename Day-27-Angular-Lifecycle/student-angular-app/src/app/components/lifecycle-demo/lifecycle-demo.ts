import {
  AfterContentChecked, AfterContentInit, AfterViewChecked, AfterViewInit,
  Component, DoCheck, EventEmitter, Input, OnChanges, OnDestroy, OnInit,
  Output, SimpleChanges, signal,
} from '@angular/core';

// Demonstrates every component lifecycle hook with an on-screen log.
@Component({ selector: 'app-lifecycle-demo', templateUrl: './lifecycle-demo.html', styleUrl: './lifecycle-demo.css' })
export class LifecycleDemo implements OnChanges, OnInit, DoCheck,
  AfterContentInit, AfterContentChecked, AfterViewInit, AfterViewChecked, OnDestroy {
  @Input() message = '';
  @Input() count = 0;
  @Output() destroyed = new EventEmitter<string>();

  protected readonly log = signal<string[]>([]);
  protected readonly seconds = signal(0);
  protected doCheckCount = 0;
  private timer?: ReturnType<typeof setInterval>;
  private loggedChecked = new Set<string>();

  constructor() { this.add('constructor - component created, inputs not set yet'); }

  ngOnChanges(changes: SimpleChanges): void {
    const parts = Object.entries(changes).map(([key, change]) =>
      `${key}: ${JSON.stringify(change.previousValue)} -> ${JSON.stringify(change.currentValue)}`);
    this.add(`ngOnChanges - ${parts.join(', ')}`);
  }
  ngOnInit(): void {
    this.add('ngOnInit - inputs ready, starting the 1s timer');
    this.timer = setInterval(() => this.seconds.update(s => s + 1), 1000);
  }
  ngDoCheck(): void {
    // Runs on every change detection cycle, so only count it here
    // instead of flooding the log.
    this.doCheckCount++;
  }
  ngAfterContentInit(): void { this.add('ngAfterContentInit - projected content ready'); }
  ngAfterContentChecked(): void { this.addOnce('ngAfterContentChecked - projected content checked'); }
  ngAfterViewInit(): void { this.add('ngAfterViewInit - own view and children ready'); }
  ngAfterViewChecked(): void { this.addOnce('ngAfterViewChecked - own view checked'); }
  ngOnDestroy(): void {
    // Clean up so the timer does not keep running after removal.
    if (this.timer) clearInterval(this.timer);
    this.destroyed.emit(`Lifecycle demo destroyed after ${this.seconds()} second(s); timer cleared in ngOnDestroy.`);
  }
  private add(entry: string): void { this.log.update(list => [...list.slice(-29), entry]); }
  private addOnce(entry: string): void {
    if (this.loggedChecked.has(entry)) return;
    this.loggedChecked.add(entry);
    this.add(entry + ' (further calls counted, not logged)');
  }
}
