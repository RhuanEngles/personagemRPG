


-- Tabela de jogadores
CREATE TABLE IF NOT EXISTS jogadores (
    id SERIAL PRIMARY KEY,
    nome VARCHAR(50) UNIQUE NOT NULL,
    criado_em TIMESTAMP DEFAULT NOW()
);

-- Tabela de runs (cada partida)
CREATE TABLE IF NOT EXISTS runs (
    id SERIAL PRIMARY KEY,
    jogador_id INT NOT NULL,
    pontuacao INT NOT NULL DEFAULT 0,
    moedas INT NOT NULL DEFAULT 0,
    vitoria BOOLEAN NOT NULL DEFAULT FALSE,
    andar_final INT NOT NULL DEFAULT 1,
    data_run TIMESTAMP DEFAULT NOW(),
    CONSTRAINT fk_runs_jogador
        FOREIGN KEY (jogador_id) REFERENCES jogadores(id)
        ON DELETE CASCADE
);

-- Tabela de upgrades permanentes
CREATE TABLE IF NOT EXISTS upgrades_jogador (
    id SERIAL PRIMARY KEY,
    jogador_id INT NOT NULL,
    upgrade_key VARCHAR(50) NOT NULL,
    nivel INT NOT NULL DEFAULT 1,
    CONSTRAINT fk_upgrades_jogador
        FOREIGN KEY (jogador_id) REFERENCES jogadores(id)
        ON DELETE CASCADE,
    CONSTRAINT uq_upgrade UNIQUE (jogador_id, upgrade_key)
);

-- Inventario salvo por jogador
CREATE TABLE IF NOT EXISTS inventario_jogador (
    id SERIAL PRIMARY KEY,
    jogador_id INT NOT NULL,
    item_nome VARCHAR(80) NOT NULL,
    item_tipo VARCHAR(30) NOT NULL,
    item_valor INT NOT NULL DEFAULT 0,
    item_descricao TEXT,
    quantidade INT NOT NULL DEFAULT 1,
    CONSTRAINT fk_inventario_jogador
        FOREIGN KEY (jogador_id) REFERENCES jogadores(id)
        ON DELETE CASCADE
);

-- Itens desbloqueados de progressao
CREATE TABLE IF NOT EXISTS progresso_jogador (
    id SERIAL PRIMARY KEY,
    jogador_id INT NOT NULL,
    chave VARCHAR(60) NOT NULL,
    valor VARCHAR(120) NOT NULL,
    CONSTRAINT fk_progresso_jogador
        FOREIGN KEY (jogador_id) REFERENCES jogadores(id)
        ON DELETE CASCADE,
    CONSTRAINT uq_progresso UNIQUE (jogador_id, chave)
);

-- Ranking por melhor score
CREATE OR REPLACE VIEW vw_ranking AS
SELECT j.nome, MAX(r.pontuacao) AS melhor_pontuacao
FROM jogadores j
LEFT JOIN runs r ON r.jogador_id = j.id
GROUP BY j.nome
ORDER BY melhor_pontuacao DESC NULLS LAST;
