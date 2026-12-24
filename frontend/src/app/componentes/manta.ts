import { Component, input } from '@angular/core';

@Component({
  selector: 'app-manta',
  template: `<span [attr.data-numero]="numero()">{{ numero() }}</span>`,
  styleUrl: './manta.scss',
})
export class Manta {
  readonly numero = input.required<number>();
}
