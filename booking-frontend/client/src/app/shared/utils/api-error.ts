export function apiErrorMessage(error: unknown, fallback: string): string {
  if (typeof error !== 'object' || error === null || !('error' in error)) {
    return fallback;
  }

  const body: unknown = error.error;
  if (typeof body !== 'object' || body === null) {
    return fallback;
  }

  if ('details' in body && typeof body.details === 'string') {
    return body.details;
  }

  if ('description' in body && typeof body.description === 'string') {
    return body.description;
  }

  if ('errors' in body && Array.isArray(body.errors)) {
    const descriptions = body.errors
      .filter((item): item is { source: string; details: string } =>
        typeof item === 'object' &&
        item !== null &&
        'source' in item &&
        'details' in item &&
        typeof item.source === 'string' &&
        typeof item.details === 'string'
      )
      .map(item => `${item.source}: ${item.details}`);
    if (descriptions.length) {
      return descriptions.join(', ');
    }
  }

  return fallback;
}
