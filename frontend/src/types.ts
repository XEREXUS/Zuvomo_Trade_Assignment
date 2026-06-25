export type Direction = 'BUY' | 'SELL';
export type SignalStatus = 'OPEN' | 'TARGET_HIT' | 'STOPLOSS_HIT' | 'EXPIRED';

export type TradingSignal = {
  id: number;
  symbol: string;
  direction: Direction;
  entryPrice: number;
  stopLoss: number;
  targetPrice: number;
  entryTime: string;
  expiryTime: string;
  createdAt: string;
  status: SignalStatus;
  realizedRoi: number | null;
};

export type CreateSignalPayload = {
  symbol: string;
  direction: Direction;
  entryPrice: number;
  stopLoss: number;
  targetPrice: number;
  entryTime: string;
  expiryTime: string;
};

export type ApiError = {
  timestamp: string;
  status: number;
  error: string;
  messages: string[];
};
