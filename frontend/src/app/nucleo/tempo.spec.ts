import { tempoAteLargada } from './tempo';

describe('tempoAteLargada', () => {
  const agora = Date.parse('2030-01-01T12:00:00Z');

  it('conta em minutos, em horas e se cala acima de um dia', () => {
    expect(tempoAteLargada('2030-01-01T11:59:00Z', agora)).toBe('Larga em instantes');
    expect(tempoAteLargada('2030-01-01T12:19:30Z', agora)).toBe('Larga em 20 min');
    expect(tempoAteLargada('2030-01-01T14:05:00Z', agora)).toBe('Larga em 2 h 5 min');
    expect(tempoAteLargada('2030-01-02T12:00:00Z', agora)).toBe('');
  });
});
