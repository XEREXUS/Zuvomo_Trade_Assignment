import type { ApiError, CreateSignalPayload, TradingSignal } from './types';

const API_BASE_URL = import.meta.env.VITE_API_BASE_URL ?? 'http://localhost:8080';

async function request<T>(path: string, init?: RequestInit): Promise<T> {
  const response = await fetch(`${API_BASE_URL}${path}`, {
    headers: {
      'Content-Type': 'application/json',
      ...init?.headers,
    },
    ...init,
  });

  if (!response.ok) {
    let message = `${response.status} ${response.statusText}`;
    try {
      const error = (await response.json()) as ApiError;
      message = error.messages?.join('\n') || error.error || message;
    } catch {
      // Keep the HTTP status text when the response is not JSON.
    }
    throw new Error(message);
  }

  if (response.status === 204) {
    return undefined as T;
  }
  return response.json() as Promise<T>;
}

export const api = {
  listSignals: () => request<TradingSignal[]>('/api/signals'),
  createSignal: (payload: CreateSignalPayload) =>
    request<TradingSignal>('/api/signals', {
      method: 'POST',
      body: JSON.stringify(payload),
    }),
  refreshSignal: (id: number) => request<TradingSignal>(`/api/signals/${id}`),
  deleteSignal: (id: number) =>
    request<void>(`/api/signals/${id}`, {
      method: 'DELETE',
    }),
};
