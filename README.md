# Cubo Magico — Tic Tac Toe 3D

Um jogo do galo em **3 dimensões** (cubo 3×3×3) feito em Java/Swing, com visualizador 3D rotativo, símbolos especiais e sistema de pontos.

![Java](https://img.shields.io/badge/Java-8%2B-orange) ![Swing](https://img.shields.io/badge/UI-Swing-blue)

---

## Como correr

Pré-requisitos: **JDK 8 ou superior** instalado (`javac` e `java` disponíveis no PATH).

```bash
cd TicTacToe3D
javac -encoding UTF-8 TicTacToe3D.java
java TicTacToe3D
```

Ao iniciar aparece um **splash screen** com o título e um cubo animado a girar — clica em **COMECAR JOGO** para entrar.

---

## Regras

O tabuleiro é um cubo **3×3×3** = 27 células. Dois jogadores alternam: **X** (vermelho) e **O** (azul).

### Vitória imediata

Conseguir **3 X** ou **3 O** alinhados em qualquer das **49 linhas** do cubo:

- 27 linhas axiais (eixos X, Y, Z)
- 18 diagonais de face (2 por cada face × 9 fatias)
- 4 diagonais principais que atravessam o cubo

### Especiais (não dão vitória — só pontos)

7 células começam com símbolos especiais aleatórios. Quando completas uma linha com **2 marcas tuas + 1 especial**, ganhas pontos e o especial é consumido (passa a ✕):

| Símbolo | Nome     | Efeito                          |
|:-------:|----------|---------------------------------|
| ★      | Estrela  | **+2** pontos                   |
| ◆      | Diamante | **+5** pontos                   |
| ♥      | Coracao  | **+3** pontos + **jogada extra** |

### Fim do jogo

- Se alguém alinhar 3 marcas → **vitória imediata**
- Se o tabuleiro encher sem 3 em linha → **vence quem tem mais pontos** (ou empate)

---

## Interface

A janela principal tem 3 zonas:

**1. Centro — 3 camadas Z clicáveis**
Cada camada do cubo é mostrada como uma grelha 3×3. Clica numa célula vazia para jogar a tua marca.

**2. Direita (topo) — Vista 3D rotativa**
Renderização isométrica do cubo inteiro com sombreamento por face.

- **Arrastar com o rato** → roda o cubo (yaw + pitch)
- **Roda do rato** → zoom in/out
- Células vazias aparecem como **wireframe**
- Células preenchidas aparecem como **cubos sólidos coloridos** com o respetivo símbolo

**3. Direita (baixo) — Log estilizado**
Histórico colorido das jogadas:

- `▶ X em (1,2,3)` — jogada (cor do jogador)
- `✦ COMBO ★ Estrela +2 pts` — combo com especial
- `⚡ Jogada extra para X!` — bónus do Coração
- `✦ X VENCEU! ✦` — anúncio de vitória

E ainda: estado da vez, placar atual e botão **Novo Jogo**.

---

## Estrutura do código

Tudo num único ficheiro [`TicTacToe3D.java`](TicTacToe3D.java):

| Componente        | Responsabilidade                                            |
|-------------------|-------------------------------------------------------------|
| `TicTacToe3D`     | `JFrame` principal — estado do jogo e lógica de turnos      |
| `Mark` (enum)     | Tipos de células: `EMPTY`, `X`, `O`, `STAR`, `DIAMOND`, `HEART`, `BLOCK` |
| `CellButton`      | Célula clicável de uma camada Z                             |
| `IsoPanel`        | Renderização 3D com rotação interativa (painter's algorithm) |
| `SplashScreen`    | `JDialog` de abertura com cubo animado                      |
| `generateLines()` | Gera as 49 linhas vencedoras do cubo 3×3×3                  |
| `LINES`           | Lista estática de todas as linhas                           |
| `scoreSpecials()` | Deteta combos com especiais após cada jogada                |
| `logLine()`       | Helper para escrever no `JTextPane` com estilo              |

---

## Dicas estratégicas

- **Não atires às cegas**: como há 49 linhas possíveis, é fácil bloquear o adversário sem perceber.
- **Os especiais valem pontos, não jogadas**: usa-os para abrir vantagem quando uma linha de vitória estiver bloqueada.
- O **♥ Coracao** é o mais poderoso: jogada extra deixa-te encadear duas jogadas seguidas.
- O **centro do cubo** (1,1,1) participa em **13 linhas** — é a posição mais forte.
- As **8 esquinas** participam em 7 linhas cada.

---

## Capturas (descrição)

- **Splash:** título dourado "CUBO MAGICO" sobre fundo gradiente roxo, com cubo 3D a girar mostrando os 6 símbolos do jogo.
- **Jogo:** três grelhas coloridas no centro, cubo 3D rotativo à direita, log estilizado por baixo.

---

## Licença

Projeto pessoal — usa, modifica e partilha à vontade.
