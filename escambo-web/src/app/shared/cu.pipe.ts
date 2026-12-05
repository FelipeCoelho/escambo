import { Pipe, PipeTransform } from '@angular/core';

const FORMAT = new Intl.NumberFormat('pt-BR', { minimumFractionDigits: 0, maximumFractionDigits: 2 });

/** Formata Coin Unidos: "32 CU", "12,5 CU", "−15 CU". CU não é dinheiro — sem símbolo de moeda. */
@Pipe({ name: 'cu' })
export class CuPipe implements PipeTransform {
  transform(value: number | null | undefined, signed = false): string {
    if (value === null || value === undefined) {
      return '—';
    }
    const sign = signed && value > 0 ? '+' : '';
    return `${sign}${FORMAT.format(value)} CU`;
  }
}
