import { Directive, ElementRef, HostListener, input } from '@angular/core';

// Highlights the host element while the mouse is over it: <article appHighlight>
@Directive({ selector: '[appHighlight]' })
export class Highlight {
  appHighlight = input('#fef9c3');
  constructor(private el: ElementRef<HTMLElement>) {}
  @HostListener('mouseenter') onEnter(): void { this.el.nativeElement.style.backgroundColor = this.appHighlight(); }
  @HostListener('mouseleave') onLeave(): void { this.el.nativeElement.style.backgroundColor = ''; }
}
