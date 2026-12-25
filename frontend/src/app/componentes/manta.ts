import { Component, input } from '@angular/core';

import { IconeCavalo } from './icone-cavalo';

@Component({
  selector: 'app-manta',
  imports: [IconeCavalo],
  template: `<strong>{{ numero() }}</strong
    ><app-icone-cavalo [numero]="numero()" />`,
  styleUrl: './manta.scss',
})
export class Manta {
  readonly numero = input.required<number>();
}
