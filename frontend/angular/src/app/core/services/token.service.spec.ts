import { TestBed } from '@angular/core/testing';
import { TokenService } from './token.service';

/** Build a minimal JWT with the given payload (no real signature). */
function buildJwt(payload: object): string {
  const header = btoa(JSON.stringify({ alg: 'HS256', typ: 'JWT' }))
    .replace(/=/g, '').replace(/\+/g, '-').replace(/\//g, '_');
  const body = btoa(JSON.stringify(payload))
    .replace(/=/g, '').replace(/\+/g, '-').replace(/\//g, '_');
  return `${header}.${body}.fakesignature`;
}

function nowSeconds(): number {
  return Math.floor(Date.now() / 1000);
}

describe('TokenService', () => {
  let service: TokenService;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(TokenService);
  });

  // ---------------------------------------------------------------------------
  // decodeToken
  // ---------------------------------------------------------------------------
  describe('decodeToken', () => {
    it('should decode a valid JWT and return the payload', () => {
      const token = buildJwt({ sub: '123', exp: nowSeconds() + 3600 });
      const payload = service.decodeToken(token);
      expect(payload).not.toBeNull();
      expect(payload.sub).toBe('123');
    });

    it('should return null for an empty string', () => {
      expect(service.decodeToken('')).toBeNull();
    });

    it('should return null for a token with wrong number of parts', () => {
      expect(service.decodeToken('only.two')).toBeNull();
    });

    it('should return null for a completely malformed token', () => {
      expect(service.decodeToken('not-a-jwt-at-all')).toBeNull();
    });

    it('should return null when payload is not valid base64/JSON', () => {
      expect(service.decodeToken('header.!!!invalid!!!.sig')).toBeNull();
    });
  });

  // ---------------------------------------------------------------------------
  // getTokenExpirationTime
  // ---------------------------------------------------------------------------
  describe('getTokenExpirationTime', () => {
    it('should return the exp claim value from a valid token', () => {
      const exp = nowSeconds() + 3600;
      const token = buildJwt({ exp });
      expect(service.getTokenExpirationTime(token)).toBe(exp);
    });

    it('should return 0 for a token without an exp claim', () => {
      const token = buildJwt({ sub: 'no-exp' });
      expect(service.getTokenExpirationTime(token)).toBe(0);
    });

    it('should return 0 for a malformed token', () => {
      expect(service.getTokenExpirationTime('bad.token')).toBe(0);
    });
  });

  // ---------------------------------------------------------------------------
  // isTokenExpired
  // ---------------------------------------------------------------------------
  describe('isTokenExpired', () => {
    it('should return false for a token expiring in the future', () => {
      const token = buildJwt({ exp: nowSeconds() + 3600 });
      expect(service.isTokenExpired(token)).toBeFalse();
    });

    it('should return true for a token whose exp is in the past', () => {
      const token = buildJwt({ exp: nowSeconds() - 1 });
      expect(service.isTokenExpired(token)).toBeTrue();
    });

    it('should return true for a token expiring exactly now (exp === now)', () => {
      const token = buildJwt({ exp: nowSeconds() });
      expect(service.isTokenExpired(token)).toBeTrue();
    });

    it('should return true for a malformed token', () => {
      expect(service.isTokenExpired('not.a.jwt')).toBeTrue();
    });

    it('should return true for an empty string', () => {
      expect(service.isTokenExpired('')).toBeTrue();
    });

    it('should return true for a token without an exp claim', () => {
      const token = buildJwt({ sub: 'no-exp' });
      expect(service.isTokenExpired(token)).toBeTrue();
    });
  });

  // ---------------------------------------------------------------------------
  // getTimeUntilExpiration
  // ---------------------------------------------------------------------------
  describe('getTimeUntilExpiration', () => {
    it('should return a positive value for a future token', () => {
      const token = buildJwt({ exp: nowSeconds() + 3600 });
      const time = service.getTimeUntilExpiration(token);
      expect(time).toBeGreaterThan(0);
      // Should be roughly 1 hour in ms (allow 2s tolerance)
      expect(time).toBeLessThanOrEqual(3600 * 1000);
      expect(time).toBeGreaterThan(3598 * 1000);
    });

    it('should return a negative value for an expired token', () => {
      const token = buildJwt({ exp: nowSeconds() - 60 });
      expect(service.getTimeUntilExpiration(token)).toBeLessThan(0);
    });

    it('should return -Infinity for a malformed token', () => {
      expect(service.getTimeUntilExpiration('bad.token')).toBe(-Infinity);
    });
  });

  // ---------------------------------------------------------------------------
  // shouldRefreshToken
  // ---------------------------------------------------------------------------
  describe('shouldRefreshToken', () => {
    it('should return false for a token expiring well in the future (> 5 min)', () => {
      const token = buildJwt({ exp: nowSeconds() + 600 }); // 10 minutes
      expect(service.shouldRefreshToken(token)).toBeFalse();
    });

    it('should return true for a token expiring within 5 minutes', () => {
      const token = buildJwt({ exp: nowSeconds() + 240 }); // 4 minutes
      expect(service.shouldRefreshToken(token)).toBeTrue();
    });

    it('should return true for an already expired token', () => {
      const token = buildJwt({ exp: nowSeconds() - 1 });
      expect(service.shouldRefreshToken(token)).toBeTrue();
    });

    it('should return true for a malformed token', () => {
      expect(service.shouldRefreshToken('bad.token')).toBeTrue();
    });

    it('should return true for a token expiring exactly at the 5-minute boundary', () => {
      const token = buildJwt({ exp: nowSeconds() + 300 }); // exactly 5 minutes
      expect(service.shouldRefreshToken(token)).toBeTrue();
    });
  });
});
