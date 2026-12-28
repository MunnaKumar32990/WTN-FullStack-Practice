import { Component, input } from '@angular/core';
@Component({ selector: 'app-footer', template: '<footer class="footer">{{ text() }}</footer>', styles: ['.footer{text-align:center;color:#9ca3af;margin-top:2rem;font-size:.875rem}'] })
export class Footer { text = input(''); }
