export function apiErrorMessage(err: unknown, fallback: string): string {
  if (err && typeof err === 'object') {
    const anyErr = err as { error?: { detail?: unknown; title?: unknown }; status?: unknown };
    const detail = anyErr.error?.detail;
    if (typeof detail === 'string' && detail.trim()) return detail;
    const title = anyErr.error?.title;
    if (typeof title === 'string' && title.trim()) return title;
    if (anyErr.status === 0) return 'No se pudo conectar con el servidor.';
  }
  return fallback;
}
