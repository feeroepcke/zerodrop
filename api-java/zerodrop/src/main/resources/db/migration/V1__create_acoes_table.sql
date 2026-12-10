CREATE TABLE IF NOT EXISTS acoes (
    id BIGSERIAL PRIMARY KEY,
    customer_id VARCHAR(255) NOT NULL,
    tipo VARCHAR(150) NOT NULL,
    data TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    responsavel VARCHAR(150) NOT NULL,
    resultado VARCHAR(60) NOT NULL,
    observacao TEXT
);

CREATE INDEX IF NOT EXISTS idx_acoes_customer_id ON acoes (customer_id);
CREATE INDEX IF NOT EXISTS idx_acoes_data ON acoes (data DESC);
CREATE INDEX IF NOT EXISTS idx_acoes_tipo ON acoes (tipo);
