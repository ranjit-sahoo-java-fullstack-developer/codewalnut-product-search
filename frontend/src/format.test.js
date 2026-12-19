import { expect, test } from 'vitest';
import { formatPrice } from './format.js';

test('formats cents as USD', () => {
  expect(formatPrice(10000)).toBe('$100.00');
  expect(formatPrice(450)).toBe('$4.50');
});
