package com.mycompany.mavenproject2;

import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.TextArea;
import javafx.scene.image.ImageView;

/**
 * Controla a tela de combate por turnos.
 */
public class CombateController implements Initializable {

    // ── Painel esquerdo: botões de ação ─────────────────────────────────
    @FXML private Button btnAtacar, btnMagica, btnDefender, btnFugir, btnInventario;

    // ── Painel direito: status do jogador ───────────────────────────────
    @FXML private Label lblVida, lblMana, lblAlcool, lblPontuacao, lblMoedas, lblAndar;
    @FXML private ProgressBar barraVida, barraMana;
    @FXML private ImageView spriteJogador;

    // ── Área central: inimigo e log ─────────────────────────────────────
    @FXML private Label lblInimigo, lblVidaInimigo;
    @FXML private ProgressBar barraVidaInimigo;
    @FXML private TextArea logCombate;
    @FXML private ImageView spriteInimigo, bgCombate;

    private Inimigo inimigoAtual;
    private boolean turnoJogador = true;
    private boolean emTransicao = false;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        GameSession gs = GameSession.get();
        
        // Determina se é o boss ou inimigo comum
        boolean ehBoss = gs.isBossDesbloqueado() && gs.getAndarAtual() >= 6;
        inimigoAtual = ehBoss ? Inimigo.ogroBoss() : Inimigo.aleatorio(gs.getAndarAtual());

        // Música
        MusicManager.tocar(ehBoss ? "musicaboss.mp3" : "musicaluta.mp3");

        if (ehBoss) {
            // CURA TOTAL ao entrar no boss
            gs.setVidaAtual(gs.getVidaMax());
            gs.setManaAtual(gs.getManaMax());
            log("!!! ENERGIA RESTAURADA PARA O CONFRONTO FINAL !!!");
        }

        // Sprites e Background
        spriteJogador.setImage(Assets.carregar("balthazar.png"));
        bgCombate.setImage(Assets.carregar(escolherBackground(gs.getAndarAtual(), ehBoss)));
        
        if (ehBoss) {
            // A arte de fundo do boss já contém o Ogro
            spriteInimigo.setImage(null);
            spriteInimigo.setVisible(false);
        } else {
            spriteInimigo.setImage(Assets.carregar(inimigoAtual.getSpriteKey()));
            spriteInimigo.setVisible(true);
        }

        atualizarInterface();
        log("--- UM NOVO COMBATE COMEÇOU! ---");
        log("Você encontrou um " + inimigoAtual.getNome() + "!");
        
        if (ehBoss) {
            log("CUIDADO! O Ogro da Montanha é extremamente forte!");
        } else if (gs.getAndarAtual() == 1) {
            String recorde = JogadorDAO.getProgresso(gs.getJogadorId(), "maior_andar");
            if (recorde != null) log("Seu recorde de andar: " + recorde);
        }
    }

    private String escolherBackground(int andar, boolean boss) {
        if (boss) return "bg_boss_ogro.png";
        if (andar <= 2) return "bg_combate_1.png";
        return "bg_combate_2.png";
    }

    private void atualizarInterface() {
        GameSession gs = GameSession.get();

        // Jogador
        lblVida.setText("Vida: " + gs.getVidaAtual() + "/" + gs.getVidaMax());
        barraVida.setProgress((double) gs.getVidaAtual() / gs.getVidaMax());
        lblMana.setText("Mana: " + gs.getManaAtual() + "/" + gs.getManaMax());
        barraMana.setProgress((double) gs.getManaAtual() / gs.getManaMax());
        lblAlcool.setText("Álcool: " + gs.getAlcool() + "/100");
        lblPontuacao.setText("Pts: " + gs.getPontuacao());
        lblMoedas.setText("Moedas: " + gs.getMoedas());
        lblAndar.setText(gs.getAndarAtual() >= 6 ? "Andar: BOSS" : "Andar: " + gs.getAndarAtual() + "/5");

        // Inimigo
        lblInimigo.setText(inimigoAtual.getNome());
        lblVidaInimigo.setText("HP: " + inimigoAtual.getVidaAtual() + "/" + inimigoAtual.getVidaMax());
        barraVidaInimigo.setProgress((double) inimigoAtual.getVidaAtual() / inimigoAtual.getVidaMax());

        // Botões
        btnFugir.setDisable(inimigoAtual.isBoss() || emTransicao);
        btnAtacar.setDisable(emTransicao || !turnoJogador);
        btnMagica.setDisable(emTransicao || !turnoJogador);
        btnDefender.setDisable(emTransicao || !turnoJogador);
        btnInventario.setDisable(emTransicao);
    }

    private void log(String msg) {
        logCombate.appendText(msg + "\n");
        logCombate.setScrollTop(Double.MAX_VALUE);
    }

    @FXML
    private void atacar() {
        if (!turnoJogador || emTransicao) return;
        
        GameSession gs = GameSession.get();
        int dano = inimigoAtual.receberAtaque(gs.getAtaque());
        log(">> Você atacou o " + inimigoAtual.getNome() + " causando " + dano + " de dano!");
        
        concluirTurnoJogador();
    }

    @FXML
    private void usarMagica() {
        if (!turnoJogador || emTransicao) return;
        
        GameSession gs = GameSession.get();
        if (gs.getManaAtual() < 20) {
            log("!! Mana insuficiente para usar magia!");
            return;
        }

        gs.setManaAtual(gs.getManaAtual() - 20);
        int dano = (int) (gs.getAtaque() * 2.2);
        dano = inimigoAtual.receberAtaque(dano);
        
        log(">> VOCÊ LANÇOU UMA BOLA DE FOGO! " + dano + " de dano no " + inimigoAtual.getNome() + "!");
        concluirTurnoJogador();
    }

    @FXML
    private void defender() {
        if (!turnoJogador || emTransicao) return;
        log(">> Você se preparou para o impacto! Defesa aumentada neste turno.");
        concluirTurnoJogador();
    }

    @FXML
    private void fugir() throws IOException {
        if (!turnoJogador || emTransicao) return;
        log(">> Você fugiu do combate!");
        App.setRoot("loja");
    }

    @FXML
    private void abrirInventario() throws IOException {
        // No v3.2 o abrirPopup foi simplificado ou mudado para uma janela separada
        // Vamos usar a lógica que estava funcionando
        App.abrirPopup("inventario", "Inventário", this::atualizarInterface);
    }

    private void concluirTurnoJogador() {
        atualizarInterface();
        if (!inimigoAtual.estaVivo()) {
            vencerCombate();
        } else {
            turnoJogador = false;
            new Thread(() -> {
                try { Thread.sleep(800); } catch (InterruptedException ignored) {}
                javafx.application.Platform.runLater(this::turnoInimigo);
            }).start();
        }
    }

    private void turnoInimigo() {
        GameSession gs = GameSession.get();
        int dano;
        
        if (inimigoAtual.isBoss() && Math.random() < 0.3) {
            dano = inimigoAtual.golpeEsmagador();
            log("!! O OGRO USA GOLPE ESMAGADOR !!");
        } else {
            dano = inimigoAtual.atacar();
        }

        int danoFinal = Math.max(1, dano - (gs.getDefesa() / 2));
        gs.receberDano(danoFinal);
        
        log("<< O " + inimigoAtual.getNome() + " atacou você causando " + danoFinal + " de dano!");
        
        atualizarInterface();
        if (!gs.estaVivo()) {
            gameOver(gs);
        } else {
            turnoJogador = true;
            log("--- SEU TURNO ---");
            atualizarInterface();
        }
    }

    private void vencerCombate() {
        emTransicao = true;
        GameSession gs = GameSession.get();
        log("========================================");
        log("VITORIA! O " + inimigoAtual.getNome() + " foi derrotado!");
        log("Você ganhou " + inimigoAtual.getRecompensaMoedas() + " moedas!");
        log("Você ganhou " + inimigoAtual.getRecompensaPontos() + " pontos!");
        
        gs.setMoedas(gs.getMoedas() + inimigoAtual.getRecompensaMoedas());
        gs.setPontuacao(gs.getPontuacao() + inimigoAtual.getRecompensaPontos());

        // Drop de itens (Aumentado para 50% de chance total)
        if (Math.random() < 0.50) {
            Item drop;
            // Chance extra de dropar Breja (40% de chance de ser breja se dropar algo)
            if (Math.random() < 0.40) {
                drop = Item.breja();
            } else {
                drop = Item.gerarAleatorio();
            }
            gs.getInventario().add(drop);
            log("BÔNUS: O inimigo deixou cair um(a) " + drop.getNome() + "!");
        }
        
        JogadorDAO.salvarInventario(gs.getJogadorId(), gs.getInventario());
        atualizarRecordeAndar(gs);
        
        log("========================================");

        btnAtacar.setText("Continuar →");
        btnAtacar.setDisable(false);
        btnAtacar.setOnAction(e -> {
            try { avancarAndar(); } catch (IOException ex) { ex.printStackTrace(); }
        });
    }

    private void avancarAndar() throws IOException {
        GameSession gs = GameSession.get();
        if (inimigoAtual.isBoss()) {
            JogadorDAO.salvarRun(gs.getJogadorId(), gs.getPontuacao(), gs.getMoedas(), true, gs.getAndarAtual());
            App.setRoot("gameover");
            return;
        }

        gs.avancarAndar();
        if (gs.isBossDesbloqueado() && gs.getAndarAtual() >= 6) {
            App.setRoot("combate");
        } else {
            App.setRoot("loja");
        }
    }

    private void gameOver(GameSession gs) {
        emTransicao = true;
        log("!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!");
        log("VOCÊ MORREU... O High Wizard caiu.");
        log("!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!");
        
        JogadorDAO.salvarRun(gs.getJogadorId(), gs.getPontuacao(), gs.getMoedas(), false, gs.getAndarAtual());
        atualizarRecordeAndar(gs);
        
        btnAtacar.setText("Fim de Jogo");
        btnAtacar.setDisable(false);
        btnAtacar.setOnAction(e -> {
            try { App.setRoot("gameover"); } catch (IOException ex) { ex.printStackTrace(); }
        });
    }

    private void atualizarRecordeAndar(GameSession gs) {
        String atual = JogadorDAO.getProgresso(gs.getJogadorId(), "maior_andar");
        int recordeAtual = 0;
        try {
            if (atual != null) recordeAtual = Integer.parseInt(atual);
        } catch (NumberFormatException ignored) {}

        if (gs.getAndarAtual() > recordeAtual) {
            JogadorDAO.salvarProgresso(gs.getJogadorId(), "maior_andar", String.valueOf(gs.getAndarAtual()));
        }
    }
}
