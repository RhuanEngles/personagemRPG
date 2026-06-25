package com.mycompany.mavenproject2;

import java.util.Random;

/**
 * Representa um item do inventário do jogador.
 */
public class Item {

    public enum Tipo { POCAO_VIDA, POCAO_MANA, EQUIPAMENTO, CONSUMIVEL }

    private final String nome;
    private final Tipo tipo;
    private final int valor; // cura, dano, bônus dependendo do tipo
    private final String descricao;

    public Item(String nome, Tipo tipo, int valor, String descricao) {
        this.nome = nome;
        this.tipo = tipo;
        this.valor = valor;
        this.descricao = descricao;
    }

    // ── Itens prontos ────────────────────────────────────────────────────
    public static Item pocaoVida() { return new Item("Poção de Vida", Tipo.POCAO_VIDA, 30, "Restaura 30 de vida"); }
    public static Item pocaoMana() { return new Item("Poção de Mana", Tipo.POCAO_MANA, 25, "Restaura 25 de mana"); }
    public static Item grimorio() { return new Item("Grimório Antigo", Tipo.EQUIPAMENTO, 10, "+10 de ataque mágico"); }
    public static Item amuleto() { return new Item("Amuleto Arcano", Tipo.EQUIPAMENTO, 8, "+8 de defesa"); }
    public static Item breja() { return new Item("Breja Encantada", Tipo.CONSUMIVEL, 40, "Recupera 40 de mana e cura 20 de vida, mas sobe o nível de embriaguez"); }

    /** Gera um item aleatório para drop de inimigos. */
    public static Item gerarAleatorio() {
        int r = new Random().nextInt(5);
        return switch (r) {
            case 0 -> pocaoVida();
            case 1 -> pocaoMana();
            case 2 -> grimorio();
            case 3 -> amuleto();
            default -> breja();
        };
    }

    /** Usa o item sobre a sessão atual. Retorna true se foi consumido. */
    public boolean usar() {
        GameSession gs = GameSession.get();
        return switch (tipo) {
            case POCAO_VIDA -> { gs.setVidaAtual(gs.getVidaAtual() + valor); yield true; }
            case POCAO_MANA -> { gs.setManaAtual(gs.getManaAtual() + valor); yield true; }
            case CONSUMIVEL -> {
                gs.setManaAtual(gs.getManaAtual() + valor);
                gs.setVidaAtual(gs.getVidaAtual() + 20); // Agora cura vida também
                gs.setAlcool(gs.getAlcool() + 25);
                yield true;
            }
            default -> false; // equipamentos são passivos
        };
    }

    /**
     * Nome do arquivo de sprite/ícone em /images para este item, ou null se
     * não houver arte específica (a UI mostra apenas o texto nesse caso).
     */
    public String getIconKey() {
        if ("Breja Encantada".equals(nome)) return "breja.png";
        if (tipo == Tipo.POCAO_VIDA) return "breja.png"; // Placeholder
        if (tipo == Tipo.POCAO_MANA) return "breja.png"; // Placeholder
        return "breja.png"; // Garante que nunca seja null para sempre mostrar algo
    }

    public String getNome() { return nome; }
    public Tipo getTipo() { return tipo; }
    public int getValor() { return valor; }
    public String getDescricao() { return descricao; }

    @Override public String toString() { return nome + " — " + descricao; }
}
