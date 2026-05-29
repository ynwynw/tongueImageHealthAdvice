import { describe, expect, it } from 'vitest'

import { formatPercent } from './formatters'


describe('formatPercent', () => {
  it('formats decimal number to percentage', () => {
    expect(formatPercent(0.82)).toBe('82%')
  })

  it('returns placeholder when value is invalid', () => {
    expect(formatPercent(undefined)).toBe('--')
  })
})
