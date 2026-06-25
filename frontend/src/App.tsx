import { FormEvent, KeyboardEvent, useEffect, useMemo, useState } from 'react';
import { Activity, Plus, RefreshCw, Trash2 } from 'lucide-react';
import { api } from './api';
import type { CreateSignalPayload, Direction, SignalStatus, TradingSignal } from './types';

type FormState = {
  symbol: string;
  direction: Direction;
  entryPrice: string;
  stopLoss: string;
  targetPrice: string;
  entryTime: string;
  expiryTime: string;
};

const statusLabels: Record<SignalStatus, string> = {
  OPEN: 'Open',
  TARGET_HIT: 'Target hit',
  STOPLOSS_HIT: 'Stop loss hit',
  EXPIRED: 'Expired',
};

const symbolOptions = [
  'BTCUSDT',
  'ETHUSDT',
  'BNBUSDT',
  'SOLUSDT',
  'XRPUSDT',
  'ADAUSDT',
  'DOGEUSDT',
  'AVAXUSDT',
  'DOTUSDT',
  'LINKUSDT',
  'MATICUSDT',
  'LTCUSDT',
];

const defaultForm = (): FormState => {
  const now = new Date();
  const expiry = new Date(now.getTime() + 60 * 60 * 1000);
  return {
    symbol: 'BTCUSDT',
    direction: 'BUY',
    entryPrice: '',
    stopLoss: '',
    targetPrice: '',
    entryTime: toDatetimeLocal(now),
    expiryTime: toDatetimeLocal(expiry),
  };
};

export function App() {
  const [signals, setSignals] = useState<TradingSignal[]>([]);
  const [form, setForm] = useState<FormState>(() => defaultForm());
  const [loading, setLoading] = useState(true);
  const [saving, setSaving] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [notice, setNotice] = useState<string | null>(null);

  const openCount = useMemo(
    () => signals.filter((signal) => signal.status === 'OPEN').length,
    [signals],
  );

  useEffect(() => {
    void loadSignals();
  }, []);

  async function loadSignals() {
    setLoading(true);
    setError(null);
    try {
      setSignals(await api.listSignals());
    } catch (err) {
      setError(errorMessage(err));
    } finally {
      setLoading(false);
    }
  }

  async function handleSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    setSaving(true);
    setError(null);
    setNotice(null);

    try {
      const created = await api.createSignal(toPayload(form));
      setSignals((current) => [created, ...current]);
      setForm(defaultForm());
      setNotice(`Signal ${created.symbol} created.`);
    } catch (err) {
      setError(errorMessage(err));
    } finally {
      setSaving(false);
    }
  }

  async function refreshOne(id: number) {
    setError(null);
    setNotice(null);
    try {
      const updated = await api.refreshSignal(id);
      setSignals((current) => current.map((signal) => (signal.id === id ? updated : signal)));
    } catch (err) {
      setError(errorMessage(err));
    }
  }

  async function deleteOne(id: number) {
    setError(null);
    setNotice(null);
    try {
      await api.deleteSignal(id);
      setSignals((current) => current.filter((signal) => signal.id !== id));
      setNotice(`Signal #${id} deleted.`);
    } catch (err) {
      setError(errorMessage(err));
    }
  }

  return (
    <main className="shell">
      <section className="topbar">
        <div>
          <p className="eyebrow">Trading Signal Tracker</p>
          <h1>Signal desk</h1>
        </div>
        <div className="metrics" aria-label="Signal counts">
          <div>
            <span>{signals.length}</span>
            <small>Total</small>
          </div>
          <div>
            <span>{openCount}</span>
            <small>Open</small>
          </div>
        </div>
      </section>

      <section className="workspace">
        <form className="signal-form" onSubmit={handleSubmit}>
          <div className="section-title">
            <Activity size={18} aria-hidden="true" />
            <h2>Create signal</h2>
          </div>

          <label>
            Symbol
            <select
              value={form.symbol}
              onChange={(event) => setFormField('symbol', event.target.value)}
              required
            >
              {symbolOptions.map((symbol) => (
                <option key={symbol} value={symbol}>
                  {symbol}
                </option>
              ))}
            </select>
          </label>

          <label>
            Direction
            <select
              value={form.direction}
              onChange={(event) => setFormField('direction', event.target.value as Direction)}
            >
              <option value="BUY">BUY</option>
              <option value="SELL">SELL</option>
            </select>
          </label>

          <div className="field-grid">
            <label>
              Entry price
              <input
                type="number"
                min="0"
                step="0.01"
                value={form.entryPrice}
                onKeyDown={preventExponentInput}
                onChange={(event) => setPriceField('entryPrice', event.target.value)}
                required
              />
            </label>
            <label>
              Stop loss
              <input
                type="number"
                min="0"
                step="0.01"
                value={form.stopLoss}
                onKeyDown={preventExponentInput}
                onChange={(event) => setPriceField('stopLoss', event.target.value)}
                required
              />
            </label>
            <label>
              Target price
              <input
                type="number"
                min="0"
                step="0.01"
                value={form.targetPrice}
                onKeyDown={preventExponentInput}
                onChange={(event) => setPriceField('targetPrice', event.target.value)}
                required
              />
            </label>
          </div>

          <label>
            Entry time
            <input
              type="datetime-local"
              value={form.entryTime}
              onChange={(event) => setFormField('entryTime', event.target.value)}
              required
            />
          </label>

          <label>
            Expiry time
            <input
              type="datetime-local"
              value={form.expiryTime}
              onChange={(event) => setFormField('expiryTime', event.target.value)}
              required
            />
          </label>

          <button className="primary-action" type="submit" disabled={saving}>
            <Plus size={18} aria-hidden="true" />
            {saving ? 'Creating' : 'Create signal'}
          </button>
        </form>

        <section className="signal-list">
          <div className="list-header">
            <div>
              <p className="eyebrow">Live evaluation</p>
              <h2>Tracked signals</h2>
            </div>
            <button className="icon-button" type="button" onClick={() => void loadSignals()} title="Refresh all">
              <RefreshCw size={18} aria-hidden="true" />
            </button>
          </div>

          {error && <div className="alert error">{error}</div>}
          {notice && <div className="alert success">{notice}</div>}

          <div className="table-wrap">
            <table>
              <thead>
                <tr>
                  <th>Symbol</th>
                  <th>Side</th>
                  <th>Entry</th>
                  <th>Stop</th>
                  <th>Target</th>
                  <th>Expiry</th>
                  <th>Status</th>
                  <th>ROI</th>
                  <th aria-label="Actions" />
                </tr>
              </thead>
              <tbody>
                {loading ? (
                  <tr>
                    <td colSpan={9} className="empty">Loading signals...</td>
                  </tr>
                ) : signals.length === 0 ? (
                  <tr>
                    <td colSpan={9} className="empty">No signals yet.</td>
                  </tr>
                ) : (
                  signals.map((signal) => (
                    <tr key={signal.id}>
                      <td data-label="Symbol">
                        <strong>{signal.symbol}</strong>
                      </td>
                      <td data-label="Side">
                        <span className={`side ${signal.direction.toLowerCase()}`}>{signal.direction}</span>
                      </td>
                      <td data-label="Entry">{formatPrice(signal.entryPrice)}</td>
                      <td data-label="Stop">{formatPrice(signal.stopLoss)}</td>
                      <td data-label="Target">{formatPrice(signal.targetPrice)}</td>
                      <td data-label="Expiry">{formatDate(signal.expiryTime)}</td>
                      <td data-label="Status">
                        <span className={`status ${signal.status.toLowerCase()}`}>{statusLabels[signal.status]}</span>
                      </td>
                      <td data-label="ROI">{signal.realizedRoi == null ? '-' : `${signal.realizedRoi.toFixed(2)}%`}</td>
                      <td className="actions">
                        <button
                          className="icon-button"
                          type="button"
                          onClick={() => void refreshOne(signal.id)}
                          title="Refresh signal"
                        >
                          <RefreshCw size={16} aria-hidden="true" />
                        </button>
                        <button
                          className="icon-button danger"
                          type="button"
                          onClick={() => void deleteOne(signal.id)}
                          title="Delete signal"
                        >
                          <Trash2 size={16} aria-hidden="true" />
                        </button>
                      </td>
                    </tr>
                  ))
                )}
              </tbody>
            </table>
          </div>
        </section>
      </section>
    </main>
  );

  function setFormField<K extends keyof FormState>(field: K, value: FormState[K]) {
    setForm((current) => ({ ...current, [field]: value }));
  }

  function setPriceField(field: 'entryPrice' | 'stopLoss' | 'targetPrice', value: string) {
    setFormField(field, normalizeDecimalInput(value));
  }
}

function toPayload(form: FormState): CreateSignalPayload {
  const entryPrice = parseDecimalPrice(form.entryPrice, 'Entry price');
  const stopLoss = parseDecimalPrice(form.stopLoss, 'Stop loss');
  const targetPrice = parseDecimalPrice(form.targetPrice, 'Target price');

  return {
    symbol: form.symbol.trim().toUpperCase(),
    direction: form.direction,
    entryPrice,
    stopLoss,
    targetPrice,
    entryTime: new Date(form.entryTime).toISOString(),
    expiryTime: new Date(form.expiryTime).toISOString(),
  };
}

function normalizeDecimalInput(value: string) {
  const cleaned = value.replace(/[^0-9.]/g, '');
  const [whole, ...decimalParts] = cleaned.split('.');
  return decimalParts.length === 0 ? whole : `${whole}.${decimalParts.join('')}`;
}

function preventExponentInput(event: KeyboardEvent<HTMLInputElement>) {
  if (['e', 'E', '+', '-'].includes(event.key)) {
    event.preventDefault();
  }
}

function parseDecimalPrice(value: string, label: string) {
  if (!/^\d+(\.\d+)?$/.test(value)) {
    throw new Error(`${label} must be a decimal number`);
  }

  const price = Number(value);
  if (!Number.isFinite(price) || price <= 0) {
    throw new Error(`${label} must be greater than zero`);
  }
  return price;
}

function toDatetimeLocal(date: Date) {
  const local = new Date(date.getTime() - date.getTimezoneOffset() * 60000);
  return local.toISOString().slice(0, 16);
}

function formatPrice(value: number) {
  return new Intl.NumberFormat('en-US', {
    maximumFractionDigits: 8,
  }).format(value);
}

function formatDate(value: string) {
  return new Intl.DateTimeFormat('en-IN', {
    dateStyle: 'medium',
    timeStyle: 'short',
  }).format(new Date(value));
}

function errorMessage(error: unknown) {
  return error instanceof Error ? error.message : 'Something went wrong';
}
