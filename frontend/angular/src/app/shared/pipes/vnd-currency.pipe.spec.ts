import { VndCurrencyPipe } from './vnd-currency.pipe';

describe('VndCurrencyPipe', () => {
  let pipe: VndCurrencyPipe;

  beforeEach(() => {
    pipe = new VndCurrencyPipe();
  });

  describe('Unit Tests', () => {
    describe('Price Formatting Without Multiplication', () => {
      it('should format price without multiplication', () => {
        expect(pipe.transform(50000)).toBe('50.000đ');
      });

      it('should format zero as 0đ', () => {
        expect(pipe.transform(0)).toBe('0đ');
      });

      it('should format small numbers correctly', () => {
        expect(pipe.transform(50)).toBe('50đ');
      });

      it('should format large numbers with thousand separators', () => {
        expect(pipe.transform(1000000)).toBe('1.000.000đ');
      });

      it('should format numbers with decimal places', () => {
        const result = pipe.transform(50000.5);
        expect(result).toContain('đ');
        expect(result).toContain('50');
      });

      it('should format single digit numbers', () => {
        expect(pipe.transform(5)).toBe('5đ');
      });

      it('should format two digit numbers', () => {
        expect(pipe.transform(99)).toBe('99đ');
      });

      it('should format three digit numbers', () => {
        expect(pipe.transform(999)).toBe('999đ');
      });

      it('should format four digit numbers with separator', () => {
        expect(pipe.transform(1000)).toBe('1.000đ');
      });

      it('should format five digit numbers with separator', () => {
        expect(pipe.transform(10000)).toBe('10.000đ');
      });

      it('should format six digit numbers with separator', () => {
        expect(pipe.transform(100000)).toBe('100.000đ');
      });

      it('should format seven digit numbers with separator', () => {
        expect(pipe.transform(1000000)).toBe('1.000.000đ');
      });
    });

    describe('Null and Undefined Handling', () => {
      it('should return empty string for null', () => {
        expect(pipe.transform(null)).toBe('');
      });

      it('should return empty string for undefined', () => {
        expect(pipe.transform(undefined)).toBe('');
      });
    });

    describe('Vietnamese Locale Formatting', () => {
      it('should use Vietnamese locale for number formatting', () => {
        const result = pipe.transform(1234567);
        // Vietnamese locale uses dot as thousand separator
        expect(result).toContain('.');
        expect(result).toContain('đ');
      });

      it('should include đ symbol at the end', () => {
        const result = pipe.transform(50000);
        expect(result.endsWith('đ')).toBe(true);
      });

      it('should format with correct Vietnamese thousand separator', () => {
        // Vietnamese uses dot (.) as thousand separator
        expect(pipe.transform(1000)).toBe('1.000đ');
        expect(pipe.transform(10000)).toBe('10.000đ');
        expect(pipe.transform(100000)).toBe('100.000đ');
      });
    });

    describe('Edge Cases', () => {
      it('should handle negative numbers', () => {
        const result = pipe.transform(-50000);
        expect(result).toContain('đ');
        expect(result).toContain('-');
      });

      it('should handle very large numbers', () => {
        const result = pipe.transform(999999999);
        expect(result).toContain('đ');
        expect(result).toContain('.');
      });

      it('should handle decimal numbers', () => {
        const result = pipe.transform(50000.99);
        expect(result).toContain('đ');
      });

      it('should handle very small decimal numbers', () => {
        const result = pipe.transform(0.01);
        expect(result).toContain('đ');
      });
    });
  });

  describe('Property-Based Tests', () => {
    it('Property 1.1: Price Formatting Without Multiplication', () => {
      /**
       * Validates: Requirements 1.1, 1.2, 1.3, 1.4
       * Property: WHEN the VND Currency Pipe receives a price value,
       * THE Pipe SHALL format it with Vietnamese locale and the đ symbol WITHOUT multiplying by 1000
       */
      const testPrices = [50, 100, 1000, 10000, 50000, 100000, 1000000];

      testPrices.forEach((price) => {
        const result = pipe.transform(price);
        // Should always end with đ symbol
        expect(result.endsWith('đ')).toBe(true);
        // Should not contain the original value multiplied by 1000 (formatted)
        const multiplied = (price * 1000).toLocaleString('vi-VN');
        expect(result).not.toContain(multiplied);
        // Should contain the original value (formatted)
        expect(result).toContain(price.toLocaleString('vi-VN'));
      });

      // Zero is a special case: 0 * 1000 = 0, so we just verify the output is '0đ'
      expect(pipe.transform(0)).toBe('0đ');
    });

    it('Property 1.2: Null and Undefined Handling', () => {
      /**
       * Validates: Requirements 1.1, 1.2, 1.3, 1.4
       * Property: WHEN the VND Currency Pipe receives a null or undefined value,
       * THE Pipe SHALL return an empty string
       */
      expect(pipe.transform(null)).toBe('');
      expect(pipe.transform(undefined)).toBe('');
    });

    it('Property 1.3: Zero Value Handling', () => {
      /**
       * Validates: Requirements 1.1, 1.2, 1.3, 1.4
       * Property: WHEN the VND Currency Pipe receives a price value of 0,
       * THE Pipe SHALL display "0đ"
       */
      expect(pipe.transform(0)).toBe('0đ');
    });

    it('Property 1.4: Specific Price Value Formatting', () => {
      /**
       * Validates: Requirements 1.1, 1.2, 1.3, 1.4
       * Property: WHEN the VND Currency Pipe receives a price value of 50000,
       * THE Pipe SHALL display "50.000đ" (not "50,000,000đ")
       */
      expect(pipe.transform(50000)).toBe('50.000đ');
      // Verify it's NOT the old behavior (multiplied by 1000)
      expect(pipe.transform(50000)).not.toBe('50.000.000đ');
    });

    it('Property 1.5: Consistent Formatting Across All Prices', () => {
      /**
       * Validates: Requirements 1.1, 1.2, 1.3, 1.4
       * Property: For any price value, the pipe SHALL consistently format it
       * with Vietnamese locale and đ symbol without multiplication
       */
      const testPrices = [1, 10, 100, 1000, 10000, 100000, 1000000];

      testPrices.forEach((price) => {
        const result1 = pipe.transform(price);
        const result2 = pipe.transform(price);
        // Same input should produce same output (consistency)
        expect(result1).toBe(result2);
        // Should end with đ symbol
        expect(result1.endsWith('đ')).toBe(true);
        // Should not be multiplied by 1000
        expect(result1).not.toContain((price * 1000).toString());
      });
    });

    it('Property 1.6: Vietnamese Locale Formatting', () => {
      /**
       * Validates: Requirements 1.1, 1.2, 1.3, 1.4
       * Property: For any price value, the pipe SHALL use Vietnamese locale
       * for number formatting (dot as thousand separator in vi-VN)
       */
      const testPrices = [1000, 10000, 100000, 1000000];

      testPrices.forEach((price) => {
        const result = pipe.transform(price);
        // Vietnamese locale uses dot (.) as thousand separator
        if (price >= 1000) {
          expect(result).toContain('.');
        }
        // Should end with đ symbol
        expect(result.endsWith('đ')).toBe(true);
      });
    });
  });
});
