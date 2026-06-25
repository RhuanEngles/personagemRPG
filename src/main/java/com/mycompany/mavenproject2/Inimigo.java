package com.mycompany.mavenproject2;

import java.util.Random;

/**
 * Representa um inimigo em combate de turno.
 */
public class Inimigo {

    private final String nome;
    private int vidaMax;
    private int vidaAtual;
    private final int ataque;
    private final int defesa;
    private final int recompensaMoedas;
    private final int recompensaPontos;
    private final boolean isBoss;

    /** Chave usada para localizar o sprite em /images (ex: "sapomerica.png"). */
    private final String spriteKey;

    private static final Random RNG = new Random();

    public Inimigo(String nome, int vida, int ataque, int defesa,
                    int moedas, int pontos, boolean isBoss, String spriteKey) {
        this.nome = nome;
        this.vidaMax = vida;
        this.vidaAtual = vida;
        this.ataque = ataque;
        this.defesa = defesa;
        this.recompensaMoedas = moedas;
        this.recompensaPontos = pontos;
        this.isBoss = isBoss;
        this.spriteKey = spriteKey;
    }

    // ── Fábricas — inimigos comuns (andares 1 a 5) ─────────────────────
    // Aumentamos consideravelmente o drop de moedas para facilitar a progressão
    public static Inimigo sapoMerica(int andar) {
        int escala = andar;
        return new Inimigo("Sapo Mérica", 40 + 10 * escala, 8 + 2 * escala, 2,
                30 + 15 * escala, 50 + 20 * escala, false, "sapomerica.png");
    }

    public static Inimigo penFrifa(int andar) {
        int escala = andar;
        return new Inimigo("Pen Frifa", 55 + 12 * escala, 12 + 3 * escala, 4,
                45 + 20 * escala, 80 + 30 * escala, false, "penfrifa.png");
    }

    public static Inimigo winklersa(int andar) {
        int escala = andar;
        return new Inimigo("Winklersa", 48 + 11 * escala, 10 + 3 * escala, 3,
                40 + 18 * escala, 65 + 25 * escala, false, "winklersa.png");
    }

    public static Inimigo ratovasco(int andar) {
        int escala = andar;
        return new Inimigo("Ratovasco", 35 + 9 * escala, 9 + 2 * escala, 1,
                25 + 12 * escala, 55 + 20 * escala, false, "ratovasco.png");
    }

    /**
     * Boss final — o Ogro. Sem magia: só força bruta.
     */
    public static Inimigo ogroBoss() {
        return new Inimigo("Ogro da Montanha", 400, 26, 12, 500, 2000, true, "ogro.png");
    }

    /** Escolhe inimigo aleatório para o andar dado, entre os 4 tipos comuns. */
    public static Inimigo aleatorio(int andar) {
        int r = RNG.nextInt(4);
        return switch (r) {
            case 0 -> sapoMerica(andar);
            case 1 -> penFrifa(andar);
            case 2 -> winklersa(andar);
            default -> ratovasco(andar);
        };
    }

    // ── Lógica de combate ────────────────────────────────────────────────
    /** Calcula dano que o inimigo recebe de um ataque do jogador. */
    public int receberAtaque(int ataqueJogador) {
        int dano = Math.max(1, ataqueJogador - defesa + RNG.nextInt(5) - 2);
        vidaAtual = Math.max(0, vidaAtual - dano);
        return dano;
    }

    /** Dano que o inimigo causa no jogador (ataque básico). */
    public int atacar() {
        int variacao = RNG.nextInt(7) - 3;
        return Math.max(1, ataque + variacao);
    }

    /**
     * Golpe pesado do boss — dano físico bruto.
     */
    public int golpeEsmagador() {
        if (!isBoss) return atacar();
        int variacao = RNG.nextInt(9) - 2;
        return Math.max(1, (int) (ataque * 1.8) + variacao);
    }

    public boolean estaVivo() { return vidaAtual > 0; }
    public boolean isBoss() { return isBoss; }
    public String getNome() { return nome; }
    public int getVidaAtual() { return vidaAtual; }
    public int getVidaMax() { return vidaMax; }
    public int getRecompensaMoedas() { return recompensaMoedas; }
    public int getRecompensaPontos() { return recompensaPontos; }
    public String getSpriteKey() { return spriteKey; }

    @Override public String toString() {
        return nome + " [" + vidaAtual + "/" + vidaMax + " HP]";
    }
}
