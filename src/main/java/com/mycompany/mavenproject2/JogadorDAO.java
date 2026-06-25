package com.mycompany.mavenproject2;

import java.sql.*;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Acesso ao banco para jogadores, runs, upgrades, inventário e progresso.
 *
 * Quando o PostgreSQL não está disponível, todas as operações caem
 * automaticamente para um fallback em memória (válido durante a execução
 * do programa), então o jogo permanece 100% jogável sem banco configurado.
 */
public class JogadorDAO {

    // ── Fallback em memória ──────────────────────────────────────────────
    private static final Map<String, Integer> memJogadores = new LinkedHashMap<>(); // nome -> id
    private static final Map<Integer, List<int[]>> memRuns = new LinkedHashMap<>(); // id -> lista de [pontuacao, moedas, vitoria(0/1), andarFinal]
    private static final Map<String, Map<String, Integer>> memUpgrades = new LinkedHashMap<>(); // nome -> (upgradeKey -> nivel)
    private static final Map<String, List<Item>> memInventarios = new LinkedHashMap<>(); // nome -> itens salvos
    private static final Map<String, Map<String, String>> memProgresso = new LinkedHashMap<>(); // nome -> (chave -> valor)
    private static int proximoIdMem = 1;

    private static boolean bancoOk() {
        return DatabaseInitializer.isBancoDisponivel();
    }

    // ── Jogador ───────────────────────────────────────────────────────────
    /** Busca ou cria jogador pelo nome. Retorna o id. */
    public static int buscarOuCriar(String nome) {
        if (!bancoOk()) {
            return memBuscarOuCriar(nome);
        }

        String select = "SELECT id FROM jogadores WHERE nome = ?";
        String insert = "INSERT INTO jogadores (nome) VALUES (?) RETURNING id";

        try (Connection conn = ConnectionFactory.getConnection()) {
            try (PreparedStatement ps = conn.prepareStatement(select)) {
                ps.setString(1, nome);
                ResultSet rs = ps.executeQuery();
                if (rs.next()) return rs.getInt("id");
            }
            try (PreparedStatement ps = conn.prepareStatement(insert)) {
                ps.setString(1, nome);
                ResultSet rs = ps.executeQuery();
                if (rs.next()) return rs.getInt("id");
            }
        } catch (SQLException e) {
            System.err.println("DAO erro: " + e.getMessage());
            return memBuscarOuCriar(nome);
        }
        return memBuscarOuCriar(nome);
    }

    private static synchronized int memBuscarOuCriar(String nome) {
        return memJogadores.computeIfAbsent(nome, n -> proximoIdMem++);
    }

    // ── Runs ──────────────────────────────────────────────────────────────
    /** Salva o resultado de uma run, incluindo o andar em que ela terminou. */
    public static void salvarRun(int jogadorId, int pontuacao, int moedas, boolean vitoria, int andarFinal) {
        if (!bancoOk()) {
            memSalvarRun(jogadorId, pontuacao, moedas, vitoria, andarFinal);
            return;
        }

        String sql = "INSERT INTO runs (jogador_id, pontuacao, moedas, vitoria, andar_final) VALUES (?,?,?,?,?)";
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, jogadorId);
            ps.setInt(2, pontuacao);
            ps.setInt(3, moedas);
            ps.setBoolean(4, vitoria);
            ps.setInt(5, andarFinal);
            ps.executeUpdate();
        } catch (SQLException e) {
            System.err.println("DAO salvarRun: " + e.getMessage());
            memSalvarRun(jogadorId, pontuacao, moedas, vitoria, andarFinal);
        }
    }

    private static synchronized void memSalvarRun(int jogadorId, int pontuacao, int moedas, boolean vitoria, int andarFinal) {
        memRuns.computeIfAbsent(jogadorId, k -> new ArrayList<>())
                .add(new int[]{pontuacao, moedas, vitoria ? 1 : 0, andarFinal});
    }

    /** Retorna top 10 jogadores por maior pontuação (usa a view vw_ranking quando há banco). */
    public static List<String[]> getRanking() {
        if (!bancoOk()) {
            return memGetRanking();
        }

        List<String[]> lista = new ArrayList<>();
        String sql = "SELECT nome, melhor_pontuacao FROM vw_ranking WHERE melhor_pontuacao IS NOT NULL LIMIT 10";

        try (Connection conn = ConnectionFactory.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                lista.add(new String[]{rs.getString("nome"), String.valueOf(rs.getInt("melhor_pontuacao"))});
            }
        } catch (SQLException e) {
            System.err.println("DAO getRanking: " + e.getMessage());
            return memGetRanking();
        }
        return lista;
    }

    private static synchronized List<String[]> memGetRanking() {
        Map<String, Integer> melhores = new LinkedHashMap<>();
        for (Map.Entry<String, Integer> e : memJogadores.entrySet()) {
            String nome = e.getKey();
            int id = e.getValue();
            int melhor = 0;
            for (int[] run : memRuns.getOrDefault(id, List.of())) {
                melhor = Math.max(melhor, run[0]);
            }
            melhores.put(nome, melhor);
        }

        List<String[]> lista = new ArrayList<>();
        melhores.entrySet().stream()
                .sorted((a, b) -> b.getValue() - a.getValue())
                .limit(10)
                .forEach(e -> lista.add(new String[]{e.getKey(), String.valueOf(e.getValue())}));
        return lista;
    }

    // ── Upgrades permanentes ─────────────────────────────────────────────
    /** Retorna nível de um upgrade (0 = não possui). */
    public static int getNivelUpgrade(int jogadorId, String upgradeKey) {
        if (!bancoOk()) {
            return memGetNivelUpgrade(jogadorId, upgradeKey);
        }

        String sql = "SELECT nivel FROM upgrades_jogador WHERE jogador_id=? AND upgrade_key=?";
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, jogadorId);
            ps.setString(2, upgradeKey);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt("nivel");
        } catch (SQLException e) {
            System.err.println("DAO getNivelUpgrade: " + e.getMessage());
            return memGetNivelUpgrade(jogadorId, upgradeKey);
        }
        return 0;
    }

    private static synchronized int memGetNivelUpgrade(int jogadorId, String upgradeKey) {
        String nome = nomeDoId(jogadorId);
        if (nome == null) return 0;
        return memUpgrades.getOrDefault(nome, Map.of()).getOrDefault(upgradeKey, 0);
    }

    /** Salva ou atualiza um upgrade do jogador. */
    public static void salvarUpgrade(int jogadorId, String upgradeKey, int nivel) {
        if (!bancoOk()) {
            memSalvarUpgrade(jogadorId, upgradeKey, nivel);
            return;
        }

        String sql = """
            INSERT INTO upgrades_jogador (jogador_id, upgrade_key, nivel)
            VALUES (?,?,?)
            ON CONFLICT (jogador_id, upgrade_key) DO UPDATE SET nivel = EXCLUDED.nivel
            """;
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, jogadorId);
            ps.setString(2, upgradeKey);
            ps.setInt(3, nivel);
            ps.executeUpdate();
        } catch (SQLException e) {
            System.err.println("DAO salvarUpgrade: " + e.getMessage());
            memSalvarUpgrade(jogadorId, upgradeKey, nivel);
        }
    }

    private static synchronized void memSalvarUpgrade(int jogadorId, String upgradeKey, int nivel) {
        String nome = nomeDoId(jogadorId);
        if (nome == null) return;
        memUpgrades.computeIfAbsent(nome, n -> new LinkedHashMap<>()).put(upgradeKey, nivel);
    }

    // ── Inventário persistente (NOVO — bônus) ────────────────────────────
    /** Substitui completamente o inventário salvo do jogador pelo estado atual. */
    public static void salvarInventario(int jogadorId, List<Item> itens) {
        if (!bancoOk()) {
            memSalvarInventario(jogadorId, itens);
            return;
        }

        String delete = "DELETE FROM inventario_jogador WHERE jogador_id=?";
        String insert = "INSERT INTO inventario_jogador (jogador_id, item_nome, item_tipo, item_valor, item_descricao, quantidade) VALUES (?,?,?,?,?,1)";

        try (Connection conn = ConnectionFactory.getConnection()) {
            try (PreparedStatement psd = conn.prepareStatement(delete)) {
                psd.setInt(1, jogadorId);
                psd.executeUpdate();
            }
            try (PreparedStatement psi = conn.prepareStatement(insert)) {
                for (Item it : itens) {
                    psi.setInt(1, jogadorId);
                    psi.setString(2, it.getNome());
                    psi.setString(3, it.getTipo().name());
                    psi.setInt(4, it.getValor());
                    psi.setString(5, it.getDescricao());
                    psi.addBatch();
                }
                if (!itens.isEmpty()) psi.executeBatch();
            }
        } catch (SQLException e) {
            System.err.println("DAO salvarInventario: " + e.getMessage());
            memSalvarInventario(jogadorId, itens);
        }
    }

    private static synchronized void memSalvarInventario(int jogadorId, List<Item> itens) {
        String nome = nomeDoId(jogadorId);
        if (nome == null) return;
        memInventarios.put(nome, new ArrayList<>(itens));
    }

    /** Carrega o inventário salvo do jogador (lista vazia se não houver nada). */
    public static List<Item> carregarInventario(int jogadorId) {
        if (!bancoOk()) {
            return memCarregarInventario(jogadorId);
        }

        List<Item> lista = new ArrayList<>();
        String sql = "SELECT item_nome, item_tipo, item_valor, item_descricao FROM inventario_jogador WHERE jogador_id=?";
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, jogadorId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Item.Tipo tipo = Item.Tipo.valueOf(rs.getString("item_tipo"));
                lista.add(new Item(rs.getString("item_nome"), tipo, rs.getInt("item_valor"), rs.getString("item_descricao")));
            }
        } catch (SQLException e) {
            System.err.println("DAO carregarInventario: " + e.getMessage());
            return memCarregarInventario(jogadorId);
        }
        return lista;
    }

    private static synchronized List<Item> memCarregarInventario(int jogadorId) {
        String nome = nomeDoId(jogadorId);
        if (nome == null) return new ArrayList<>();
        return new ArrayList<>(memInventarios.getOrDefault(nome, List.of()));
    }

    // ── Progresso / recordes (NOVO — bônus) ──────────────────────────────
    /** Salva ou atualiza um valor de progresso (ex: "maior_andar" -> "4"). */
    public static void salvarProgresso(int jogadorId, String chave, String valor) {
        if (!bancoOk()) {
            memSalvarProgresso(jogadorId, chave, valor);
            return;
        }

        String sql = """
            INSERT INTO progresso_jogador (jogador_id, chave, valor)
            VALUES (?,?,?)
            ON CONFLICT (jogador_id, chave) DO UPDATE SET valor = EXCLUDED.valor
            """;
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, jogadorId);
            ps.setString(2, chave);
            ps.setString(3, valor);
            ps.executeUpdate();
        } catch (SQLException e) {
            System.err.println("DAO salvarProgresso: " + e.getMessage());
            memSalvarProgresso(jogadorId, chave, valor);
        }
    }

    private static synchronized void memSalvarProgresso(int jogadorId, String chave, String valor) {
        String nome = nomeDoId(jogadorId);
        if (nome == null) return;
        memProgresso.computeIfAbsent(nome, n -> new LinkedHashMap<>()).put(chave, valor);
    }

    /** Retorna o valor de progresso salvo, ou null se não houver. */
    public static String getProgresso(int jogadorId, String chave) {
        if (!bancoOk()) {
            return memGetProgresso(jogadorId, chave);
        }

        String sql = "SELECT valor FROM progresso_jogador WHERE jogador_id=? AND chave=?";
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, jogadorId);
            ps.setString(2, chave);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getString("valor");
        } catch (SQLException e) {
            System.err.println("DAO getProgresso: " + e.getMessage());
            return memGetProgresso(jogadorId, chave);
        }
        return null;
    }

    private static synchronized String memGetProgresso(int jogadorId, String chave) {
        String nome = nomeDoId(jogadorId);
        if (nome == null) return null;
        return memProgresso.getOrDefault(nome, Map.of()).get(chave);
    }

    // ── Util ──────────────────────────────────────────────────────────────
    private static String nomeDoId(int jogadorId) {
        for (Map.Entry<String, Integer> e : memJogadores.entrySet()) {
            if (e.getValue() == jogadorId) return e.getKey();
        }
        return null;
    }
}
