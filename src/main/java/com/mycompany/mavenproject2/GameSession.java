package com.mycompany.mavenproject2;

import java.util.ArrayList;
import java.util.List;

/**
 * Estado global da run atual. Resetado a cada nova partida.
 */
public class GameSession {

    private static GameSession instance;

    // ── Identificação do jogador ────────────────────────────────────────
    private String nomeJogador = "";
    private int jogadorId = -1;

    // ── Atributos do personagem ─────────────────────────────────────────
    private int vidaMax = 100;
    private int vidaAtual = 100;
    private int manaMax = 80;
    private int manaAtual = 80;
    private int alcool = 0; // barra de "alcool / embriaguez"
    private int alcoolMax = 100;
    private int ataque = 15;
    private int defesa = 5;

    // ── Progressão da run ───────────────────────────────────────────────
    private int pontuacao = 0;
    private int moedas = 0;
    private int andarAtual = 1; // 1-5: andar normal; 6: boss
    private boolean bossDesbloqueado = false;

    // ── Inventário ───────────────────────────────────────────────────────
    private final List<Item> inventario = new ArrayList<>();

    // ── Singleton ────────────────────────────────────────────────────────
    private GameSession() {}

    public static GameSession get() {
        if (instance == null) instance = new GameSession();
        return instance;
    }

    /** Reseta a run mas preserva identidade do jogador e upgrades permanentes carregados. */
    public void resetar() {
        String nome = this.nomeJogador;
        int id = this.jogadorId;
        instance = new GameSession();
        instance.nomeJogador = nome;
        instance.jogadorId = id;
    }

    // ── Métodos de utilidade ───────────────────────────────────────────
    public void receberDano(int dano) {
        setVidaAtual(vidaAtual - dano);
    }

    // ── Getters / Setters ───────────────────────────────────────────────
    public String getNomeJogador() { return nomeJogador; }
    public void setNomeJogador(String n) { this.nomeJogador = n; }

    public int getJogadorId() { return jogadorId; }
    public void setJogadorId(int id){ this.jogadorId = id; }

    public int getVidaMax() { return vidaMax; }
    public void setVidaMax(int v) { this.vidaMax = v; }

    public int getVidaAtual() { return vidaAtual; }
    public void setVidaAtual(int v) { this.vidaAtual = Math.max(0, Math.min(v, vidaMax)); }

    public int getManaMax() { return manaMax; }
    public void setManaMax(int m) { this.manaMax = m; }

    public int getManaAtual() { return manaAtual; }
    public void setManaAtual(int m) { this.manaAtual = Math.max(0, Math.min(m, manaMax)); }

    public int getAlcool() { return alcool; }
    public int getAlcoolMax() { return alcoolMax; }
    public void setAlcool(int a) { this.alcool = Math.max(0, Math.min(a, alcoolMax)); }

    public int getAtaque() { return ataque; }
    public void setAtaque(int a) { this.ataque = a; }

    public int getDefesa() { return defesa; }
    public void setDefesa(int d) { this.defesa = d; }

    public int getPontuacao() { return pontuacao; }
    public void setPontuacao(int p) { this.pontuacao = p; }
    public void addPontuacao(int p) { this.pontuacao += p; }

    public int getMoedas() { return moedas; }
    public void setMoedas(int m) { this.moedas = m; }
    public void addMoedas(int m) { this.moedas += m; }

    public boolean gastarMoedas(int m) {
        if (moedas < m) return false;
        moedas -= m;
        return true;
    }

    public int getAndarAtual() { return andarAtual; }
    public void avancarAndar() {
        andarAtual++;
        if (andarAtual >= 6) bossDesbloqueado = true;
    }

    public boolean isBossDesbloqueado() { return bossDesbloqueado; }

    public List<Item> getInventario() { return inventario; }
    public void adicionarItem(Item i) { inventario.add(i); }

    public boolean estaVivo() { return vidaAtual > 0; }
}
