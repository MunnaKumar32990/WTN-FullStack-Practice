import { Component, input } from '@angular/core';
@Component({ selector: 'app-header', templateUrl: './header.html', styleUrl: './header.css' })
export class Header { title = input('Student Management System'); subtitle = input(''); }
