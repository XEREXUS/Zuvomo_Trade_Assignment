CREATE TABLE trading_signals (
    id BIGSERIAL PRIMARY KEY,
    symbol VARCHAR(20) NOT NULL,
    direction VARCHAR(4) NOT NULL CHECK (direction IN ('BUY', 'SELL')),
    entry_price NUMERIC(20, 8) NOT NULL CHECK (entry_price > 0),
    stop_loss NUMERIC(20, 8) NOT NULL CHECK (stop_loss > 0),
    target_price NUMERIC(20, 8) NOT NULL CHECK (target_price > 0),
    entry_time TIMESTAMP WITH TIME ZONE NOT NULL,
    expiry_time TIMESTAMP WITH TIME ZONE NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    status VARCHAR(20) NOT NULL CHECK (status IN ('OPEN', 'TARGET_HIT', 'STOPLOSS_HIT', 'EXPIRED')),
    realized_roi NUMERIC(10, 2),
    CONSTRAINT chk_expiry_after_entry CHECK (expiry_time > entry_time)
);

CREATE INDEX idx_trading_signals_status ON trading_signals(status);
CREATE INDEX idx_trading_signals_symbol ON trading_signals(symbol);
