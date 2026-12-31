import { mesmoDia, segundaFeira, somarDias } from './datas';

describe('datas da agenda', () => {
  it('encontra a segunda-feira a partir de qualquer dia da semana', () => {
    // 28/12/2026 é uma segunda, e a semana termina no domingo, 03/01/2027.
    const segunda = new Date(2026, 11, 28);
    for (let dia = 0; dia < 7; dia++) {
      expect(segundaFeira(new Date(2026, 11, 28 + dia, 15, 30))).toEqual(segunda);
    }
    expect(segundaFeira(new Date(2027, 0, 4))).toEqual(new Date(2027, 0, 4));
  });

  it('soma dias sem alterar a data original', () => {
    const original = new Date(2026, 11, 31);
    expect(somarDias(original, 1)).toEqual(new Date(2027, 0, 1));
    expect(original).toEqual(new Date(2026, 11, 31));
  });

  it('compara só o dia, sem o horário', () => {
    expect(mesmoDia(new Date(2027, 0, 1, 0, 5), new Date(2027, 0, 1, 23, 50))).toBe(true);
    expect(mesmoDia(new Date(2027, 0, 1), new Date(2027, 0, 2))).toBe(false);
  });
});
