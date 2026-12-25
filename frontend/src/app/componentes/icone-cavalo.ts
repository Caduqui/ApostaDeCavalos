import { Component, input } from '@angular/core';

/* Uma cor por número, todas com contraste de pelo menos 3:1 sobre branco e sobre a pista. */
const CORES = [
  '#c8321f',
  '#24101a',
  '#12694a',
  '#9a6200',
  '#6a3fa0',
  '#1f5f94',
  '#c74e0c',
  '#7a4a2b',
  '#0b7078',
  '#c2316c',
];

@Component({
  selector: 'app-icone-cavalo',
  templateUrl: './icone-cavalo.html',
  styleUrl: './icone-cavalo.scss',
  host: { '[style.color]': 'cor()', '[class.correndo]': 'correndo()', '[style.--passo]': 'numero()' },
})
export class IconeCavalo {
  readonly numero = input<number>();
  readonly correndo = input(false);

  protected cor(): string | null {
    const numero = this.numero();
    return numero ? CORES[(numero - 1) % CORES.length] : null;
  }
}
