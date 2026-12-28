import { Component, Input } from '@angular/core';

// Reusable shell: the parent projects its own content inside with <ng-content>.
@Component({ selector: 'app-panel', templateUrl: './panel.html', styleUrl: './panel.css' })
export class Panel { @Input() title = ''; }
