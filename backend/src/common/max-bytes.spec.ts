import { validate } from 'class-validator';
import { MaxBytes } from './max-bytes.validator';

class Sample {
  constructor(public value: string) {}
}
MaxBytes(72)(Sample.prototype, 'value');

describe('MaxBytes', () => {
  it('accepts 72 ASCII chars', async () => {
    expect(await validate(new Sample('a'.repeat(72)))).toHaveLength(0);
  });
  it('rejects 73 ASCII chars', async () => {
    expect(await validate(new Sample('a'.repeat(73)))).toHaveLength(1);
  });
  it('rejects 40 Arabic chars (80 bytes) even though length < 72', async () => {
    expect(await validate(new Sample('ك'.repeat(40)))).toHaveLength(1);
  });
});
