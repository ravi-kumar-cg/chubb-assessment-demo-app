import { describe, expect, it } from 'vitest';
import { claimSubmissionSchema, step1Schema, step2Schema } from './claim-schemas';

const validStep1 = {
  incidentDate: new Date('2026-01-01T00:00:00.000Z'),
  incidentLocation: 'Downtown intersection',
  claimAmount: 12500.5,
};

const validStep2 = {
  description: 'Rear-end collision at the downtown intersection.',
};

describe('claim submission validation', () => {
  it('accepts a complete valid claim', () => {
    expect(claimSubmissionSchema.safeParse({ ...validStep1, ...validStep2 }).success).toBe(true);
  });

  it('rejects a future incident date', () => {
    const result = step1Schema.safeParse({
      ...validStep1,
      incidentDate: new Date(Date.now() + 86_400_000),
    });
    expect(result.success).toBe(false);
  });

  it.each([0, -1, 1_000_000.01])('rejects invalid claim amount %s', (claimAmount) => {
    expect(step1Schema.safeParse({ ...validStep1, claimAmount }).success).toBe(false);
  });

  it('rejects descriptions shorter than 10 characters', () => {
    expect(step2Schema.safeParse({ description: 'short' }).success).toBe(false);
  });

  it('rejects incident locations shorter than 5 characters', () => {
    expect(step1Schema.safeParse({ ...validStep1, incidentLocation: 'Park' }).success).toBe(false);
  });
});
