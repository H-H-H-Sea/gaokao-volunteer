export function fmtPct(x: number): string {
  return `${(x * 100).toFixed(1)}%`
}

export function fmtSignedPct(x: number): string {
  return `${x >= 0 ? '+' : ''}${(x * 100).toFixed(1)}%`
}
