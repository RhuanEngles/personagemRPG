package com.mycompany.mavenproject2;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Cria todas as tabelas necessárias ao iniciar o jogo (se ainda não existirem).
 *
 * A partir da v2, o esquema incorpora o SQL de bônus fornecido:
 * coluna andar_final em runs, tabela inventario_jogador (inventário
 * persistente entre sessões), tabela progresso_jogador (recordes/flags) e
 * a view vw_ranking usada pela tela de ranking.
 *
 * Se o banco não estiver disponível (ainda não foi criado / configurado),
 * o jogo continua 100% jogável usando o fallback em memória do JogadorDAO.
 */
public class DatabaseInitializer {

    /** true se conseguimos falar com o banco na última tentativa. */
    private static boolean bancoDisponivel = false;

    public static void initialize() {
        String sql = """
            CREATE TABLE IF NOT EXISTS jogadores (
                id SERIAL PRIMARY KEY,
                nome VARCHAR(50) UNIQUE NOT NULL,
                criado_em TIMESTAMP DEFAULT NOW()
            );

            CREATE TABLE IF NOT EXISTS runs (
                id SERIAL PRIMARY KEY,
                jogador_id INT NOT NULL REFERENCES jogadores(id) ON DELETE CASCADE,
                pontuacao INT NOT NULL DEFAULT 0,
                moedas INT NOT NULL DEFAULT 0,
                vitoria BOOLEAN NOT NULL DEFAULT FALSE,
                andar_final INT NOT NULL DEFAULT 1,
                data_run TIMESTAMP DEFAULT NOW()
            );
            ALTER TABLE runs ADD COLUMN IF NOT EXISTS andar_final INT NOT NULL DEFAULT 1;

            CREATE TABLE IF NOT EXISTS upgrades_jogador (
                id SERIAL PRIMARY KEY,
                jogador_id INT NOT NULL REFERENCES jogadores(id) ON DELETE CASCADE,
                upgrade_key VARCHAR(50) NOT NULL,
                nivel INT NOT NULL DEFAULT 1,
                UNIQUE(jogador_id, upgrade_key)
            );

            CREATE TABLE IF NOT EXISTS inventario_jogador (
                id SERIAL PRIMARY KEY,
                jogador_id INT NOT NULL REFERENCES jogadores(id) ON DELETE CASCADE,
                item_nome VARCHAR(80) NOT NULL,
                item_tipo VARCHAR(30) NOT NULL,
                item_valor INT NOT NULL DEFAULT 0,
                item_descricao TEXT,
                quantidade INT NOT NULL DEFAULT 1
            );

            CREATE TABLE IF NOT EXISTS progresso_jogador (
                id SERIAL PRIMARY KEY,
                jogador_id INT NOT NULL REFERENCES jogadores(id) ON DELETE CASCADE,
                chave VARCHAR(60) NOT NULL,
                valor VARCHAR(120) NOT NULL,
                UNIQUE(jogador_id, chave)
            );

            CREATE OR REPLACE VIEW vw_ranking AS
            SELECT j.nome, MAX(r.pontuacao) AS melhor_pontuacao
            FROM jogadores j
            LEFT JOIN runs r ON r.jogador_id = j.id
            GROUP BY j.nome
            ORDER BY melhor_pontuacao DESC NULLS LAST;
            """;

        try (Connection conn = ConnectionFactory.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.executeUpdate(sql);
            bancoDisponivel = true;
            System.out.println("Banco conectado — persistência ativada (esquema v2 com bônus).");
        } catch (SQLException e) {
            bancoDisponivel = false;
            System.err.println("Aviso: banco indisponível — rodando sem persistência (modo memória). " + e.getMessage());
        }
    }

    public static boolean isBancoDisponivel() {
        return bancoDisponivel;
    }
}
