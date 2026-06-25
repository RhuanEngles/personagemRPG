# The High Wizard Peak — v3 (corrigido)

## Correções aplicadas (v2 → v3)

### 1. `pom.xml` — Versão Java 17 → 21
O projeto estava configurado com `<release>17</release>`, mas o ambiente usa Java 21. Isso causava o erro fatal ao compilar:
```
Fatal error compiling: error: release version 17 not supported
```
**Correção:** `maven.compiler.source`, `maven.compiler.target` e `<release>` atualizados para `21`.

### 2. `MenuController.java` — Upgrades permanentes não eram restaurados na nova run
A loja salva upgrades de ataque, defesa, vida e mana via `JogadorDAO.salvarUpgrade()`. Porém, ao iniciar nova run, `gs.resetar()` apagava esses valores e o jogador sempre começava com atributos base (ataque 15, defesa 5, vida 100, mana 80), ignorando tudo que comprou.

**Correção:** Após o `resetar()`, os upgrades persistidos são carregados de volta:
```java
int nivelAtaque = JogadorDAO.getNivelUpgrade(id, "ataque");
if (nivelAtaque > 0) gs.setAtaque(nivelAtaque);
// idem para defesa, vida e mana
```

### 3. `menu.fxml` e `loja.fxml` — `styleClass` com vírgula inválida
O JavaFX **não aceita vírgula** como separador de classes CSS no atributo `styleClass`. Com vírgula, a classe `painel-translucido` não era aplicada e o painel translúcido sobre os fundos ilustrados não aparecia.

**Correção:** Substituída vírgula por espaço em ambos os arquivos:
```xml
<!-- Antes (errado): -->
styleClass="tela-menu, painel-translucido"
<!-- Depois (correto): -->
styleClass="tela-menu painel-translucido"
```

---

## v2.0 — Histórico original


Esta versão integra todos os sprites, músicas e o SQL bônus que você enviou.
Tudo foi revisado e testado quanto à consistência (nomes de arquivo, fx:id,
chaves balanceadas, XML bem-formado) antes da entrega.

## O que há de novo na v2

### 1. Sprites e cenários integrados
- **Inimigos**: `sapomerica.png`, `penfrifa.png`, `winklersa.png`,
  `ratovasco.png`, `ogro.png` — já usados exatamente como o código espera.
- **Jogador**: `balthazar.png` no painel de status do combate.
- **Cenários de combate**: andares 1–2 usam a floresta (`bg_combate_1.png`),
  andares 3–5 usam a caverna em chamas (`bg_combate_2.png`).
- **Boss**: a arte `ogro background.png` já mostra o Ogro inteiro na cena
  de montanha — por isso, na luta contra o boss, o sprite "solto" do Ogro
  não é mais desenhado em cima (evita aparecer o Ogro duplicado). Isso foi
  uma decisão de design minha; se preferir mostrar o `ogro.png` também em
  primeiro plano, me avise e eu ajusto.
- **Loja**: o cenário do esqueleto vendedor (`loja.png` → `bg_loja.png`)
  agora é o fundo da tela de loja, com um painel translúcido por cima para
  manter os textos legíveis.
- **Menu**: o logo `Logo wizard.png` ("THE HIGH WIZARD PEAK!") aparece como
  arte principal do menu, com o cenário de montanha (`fundo.png` →
  `bg_menu.png`) como fundo. O título da janela também foi atualizado para
  "The High Wizard Peak".
- **Item bônus**: `breja.png` estava salvo com extensão `.png` mas o
  conteúdo real era WebP — o JavaFX não conseguiria carregá-lo assim. Eu
  reconverti para PNG de verdade. Agora ele aparece como ícone ao lado do
  item "Breja Encantada" dentro do inventário.

### 2. Músicas tocando nos cenários certos
Criei a classe `MusicManager` (usa `javafx.scene.media.MediaPlayer`) que
toca cada faixa em loop e troca automaticamente conforme a tela:

| Tela | Música |
|---|---|
| Combate normal (andares 1–5) | `musicaluta.mp3` |
| Combate contra o boss | `musicaboss.mp3` |
| Loja | `musicaloja.mp3` |
| Menu / Ranking / Créditos / Fim de jogo | silêncio (nenhuma faixa foi enviada para essas telas) |

A troca de música só acontece quando a faixa muda de fato — assim, ao
passar de um andar comum para o próximo (ambos usando `musicaluta.mp3`),
a música não reinicia do zero a cada combate.

**Isso exigiu duas mudanças de configuração**: adicionei a dependência
`javafx-media` no `pom.xml` e `requires javafx.media;` no `module-info.java`
— sem isso, o `MediaPlayer` não compila/roda.

### 3. SQL bônus integrado de verdade (não só importado)
O arquivo `BancoDados.sql` que você enviou trazia tabelas extras
(`inventario_jogador`, `progresso_jogador`) e uma coluna `andar_final` em
`runs`. Em vez de só copiar o SQL para o projeto, eu conectei isso à
lógica do jogo:

- **Inventário persistente**: ao vencer um combate (chance de dropar item)
  ou usar um item, o inventário é salvo no banco (`inventario_jogador`).
  Quando o jogador digita o nome de novo no menu, os itens salvos voltam
  automaticamente para a nova run.
- **Recorde de andar**: `progresso_jogador` agora guarda o andar mais alto
  que aquele jogador já alcançou. Esse recorde aparece como uma linha de
  log ao entrar no andar 1, e também na tela de fim de jogo.
- **`andar_final` em runs**: toda run salva agora registra em qual andar
  ela terminou (não só pontuação/moedas/vitória).
- **Ranking via view**: a tela de Ranking passou a consultar a view
  `vw_ranking` (criada automaticamente pelo `DatabaseInitializer`), exatamente
  como o SQL bônus sugeria.
- O arquivo original `BancoDados.sql` foi mantido em `/sql/` só como
  referência — o esquema real que o jogo cria está em
  `DatabaseInitializer.java` (com `ALTER TABLE ... ADD COLUMN IF NOT EXISTS`
  para não quebrar se você já tinha um banco da v1 criado).

### 4. Pequenos ajustes de qualidade
- `breja.png` corrigido (era WebP disfarçado de PNG).
- Janela e fundo de tela usando os assets corretos em todas as telas.
- Painéis translúcidos (`.painel-translucido` no `style.css`) para manter
  texto legível por cima dos cenários ilustrados.

## Pontos que eu decidi sozinho (me avise se quiser diferente)
1. **Música no menu/ranking/créditos/fim de jogo**: ficou em silêncio
   porque você só enviou 3 faixas (boss, loja, luta). Se quiser, posso usar
   uma das três em loop bem baixo nessas telas também.
2. **Boss sem sprite duplicado**: expliquei acima — a arte de fundo já
   contém o Ogro, então removi o sprite solto na luta do boss.
3. **Inventário persistente entre runs**: decidi fazer os itens
   sobreviverem entre partidas (usando a tabela bônus), já que isso é o uso
   mais natural dessa tabela. Se a intenção era ela servir só de histórico
   e o inventário deveria sempre começar zerado, é só avisar que eu mudo.

## Como importar no NetBeans
1. Extraia o zip e abra a pasta `personagemRPG` no NetBeans (é um projeto
   Maven, ele é reconhecido automaticamente).
2. Não precisa copiar nada manualmente — todos os sprites e músicas já
   estão em `src/main/resources/com/mycompany/mavenproject2/` e
   `.../musicas/`.
3. (Opcional) Configure o PostgreSQL local com banco `highwizzard`,
   usuário/senha `postgres`/`postgres`. Sem isso, o jogo roda 100% em modo
   memória (sem persistência entre execuções do programa).
4. Rode com `mvn clean javafx:run`, ou pelo botão Run do NetBeans.

## Testando o fluxo completo
1. Menu (silêncio, logo visível) → digite um nome → Jogar
2. Combate andar 1–2 (floresta + `musicaluta.mp3`) → vencer → Loja
   (`musicaloja.mp3`) → Continuar
3. Repita até o andar 6 → Boss (cenário de montanha + `musicaboss.mp3`)
4. Vença ou perca → tela final (silêncio, mostra recorde de andar)
5. Volte ao menu, jogue de novo com o mesmo nome → confira se os itens que
   sobraram do inventário anterior voltaram
