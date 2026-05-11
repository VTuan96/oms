export const VALID_POWERS: number[] = [];
for (let p = 0; p <= 8; p += 0.25) {
  VALID_POWERS.push(Math.round(p * 100) / 100);
}
