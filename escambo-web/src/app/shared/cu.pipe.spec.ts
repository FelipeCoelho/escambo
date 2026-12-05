import { CuPipe } from './cu.pipe';

describe('CuPipe', () => {
  const pipe = new CuPipe();

  it('formats Coin Unidos in pt-BR without currency symbol', () => {
    expect(pipe.transform(32)).toBe('32 CU');
    expect(pipe.transform(12.5)).toBe('12,5 CU');
    expect(pipe.transform(-50)).toBe('-50 CU');
    expect(pipe.transform(null)).toBe('—');
  });

  it('adds a plus sign for credits when signed', () => {
    expect(pipe.transform(32, true)).toBe('+32 CU');
    expect(pipe.transform(-15, true)).toBe('-15 CU');
  });
});
