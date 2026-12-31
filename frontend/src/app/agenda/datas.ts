// Contas com datas usadas na agenda. Todas usam o horário local do navegador.

// A segunda-feira, à meia-noite, da semana em que a data está.
export function segundaFeira(data: Date): Date {
  const diasDesdeSegunda = (data.getDay() + 6) % 7; // getDay(): domingo é 0 e segunda é 1
  return somarDias(new Date(data.getFullYear(), data.getMonth(), data.getDate()), -diasDesdeSegunda);
}

// Devolve uma data nova, sem mudar a original. O setDate resolve a virada de mês e de ano.
export function somarDias(data: Date, dias: number): Date {
  const nova = new Date(data);
  nova.setDate(nova.getDate() + dias);
  return nova;
}

export function mesmoDia(a: Date, b: Date): boolean {
  return a.toDateString() === b.toDateString();
}
