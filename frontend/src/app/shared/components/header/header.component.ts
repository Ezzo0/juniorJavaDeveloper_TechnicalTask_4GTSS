import { Component } from '@angular/core';
import { TitleCasePipe } from '@angular/common';
import { RouterLink, RouterLinkActive } from '@angular/router';

import { OperatorService, OperatorCode } from '../../../core/services/operator.service';

@Component({
  selector: 'app-header',
  standalone: true,
  imports: [RouterLink, RouterLinkActive, TitleCasePipe],
  styleUrl: './header.component.scss',
  templateUrl: './header.component.html'
})
export class HeaderComponent {
  constructor(readonly operators: OperatorService) {}

  changeOperator(event: Event): void {
    const value = (event.target as HTMLSelectElement).value as OperatorCode;
    this.operators.select(value);
  }
}