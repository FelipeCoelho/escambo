import { splitList } from './text';

describe('splitList', () => {
  it('splits comma separated skills ignoring blanks', () => {
    expect(splitList(' hidráulica, bolos ,, aulas ')).toEqual(['hidráulica', 'bolos', 'aulas']);
    expect(splitList('')).toEqual([]);
  });
});
