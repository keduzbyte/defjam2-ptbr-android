# HUD "Block Night" — documentação

HUD de toque do **Def Jam 2 PT-BR Android**: uma `View` Android sobre o jogo
(`app/src/main/java/com/datfooldive/defjam/TouchControls.java`) que desenha cada controle em
tempo real com `Canvas` — vidro escuro, aro de acento por ação, arcos e ticks girando, ícone
branco e rótulo em **PT-BR** — e anima a cada toque. O estado dos dedos e o layout moram em
`native/touch.cpp`; a ponte JNI fica em `native/settings_bridge.cpp`; os ícones são PNGs
512×512 em `app/src/main/res/drawable-nodpi/hud_*.png`, gerados por `tools/hud_icons.py`.

Nenhum botão do HUD mostra letra de controle Xbox (`A/B/X/Y`, `LB/RB`, `LT/RT`, `START`,
`BACK`): o que aparece na tela é o **ícone da ação** e a **palavra da ação em português**.

> **Status (v1.5-blocknight, 2026-12-22):** implementado e **validado no moto g47 5G**
> (`ZF525PBKDV`, 2400×1080, Android 16): os 21 alvos responderam com animação (mola, pop,
> halo e ripple medidos por diff de pixels na ROI), **QA automatizada 41 PASS · 0 FAIL ·
> 0 WARN**, sem crash/FATAL. Capturas do build em `docs/screenshots/05_…13_*.jpg`.

---

## 1. Linguagem visual

### 1.1 Paleta

O HUD usa **um acento por ação**; o vidro é sempre o mesmo e o texto é o acento clareado
(40 % em direção ao branco) com sombra preta.

| Nome | Hex | Onde aparece |
|---|---|---|
| Vidro | `#0A141E` | disco de todos os controles (véu translúcido; alfa 0,88–0,96 × opacidade do painel) |
| Contorno/sombra | `#000000` | aro externo de sombra (62 %), contorno dos ícones e sombra do rótulo |
| Branco | `#FFFFFF` | ícone, centro do knob, faíscas do ripple, chevron do D-pad |
| Aço | `#DCE6F2` | **MOVER** (stick esquerdo), **D-PAD**, **VOLTAR**, **AJUSTES** (engrenagem) e unidades legadas |
| Menta | `#8BE6A8` | **AGARRAR** |
| Violeta | `#B69CFF` | **CORRER** |
| Gelo | `#7FD7FF` | **CHUTE** e stick direito (**CÂMERA**) |
| Âmbar | `#FFB347` | **SOCO** |
| Fogo | `#FF8A4C` | **PESADO** |
| Ciano | `#6FE3E1` | **DEFENDER** |
| Branco-gelo | `#EAF7FF` | **ALVO** |
| Ouro | `#F2C14E` | **INICIAR** |
| Laranja | `#FF9E3D` | **SOCO FORTE** (macro) |
| Azul-claro | `#6FC4FF` | **CHUTE FORTE** (macro) |
| Menta-claro | `#7FE8BC` | **AGARRAR FORTE** (macro) |

O painel de ajustes controla a **opacidade** (20–100 %): todos os alfas do HUD são
multiplicados por ela.

### 1.2 Anatomia de um botão redondo de ação

Desenhado de dentro para fora, por `round()` em `TouchControls.java`:

1. **Halo** (só enquanto pressionado): brilho radial no acento, raio ≈ 2,1 × o disco.
2. **Vidro** (`#0A141E`): círculo cheio; o raio encolhe até 8,5 % com a pressão.
3. **Brilho** (*sheen*): arco branco de 82° a 7 % de alfa, largo (0,09 do raio), no
   quadrante superior.
4. **Aro de sombra**: anel preto de 62 % de alfa junto à borda (dá profundidade de vidro).
5. **Aro de acento**: anel grosso (0,052–0,074 do raio) na cor da ação; acende de 82 % para
   100 % com a pressão.
6. **Aro interno**: anel fino (0,022 do raio) na cor da ação, de 16 % a 48 % de alfa.
7. **Arcos**: três arcos de 44° a cada 120°, sobre um círculo de 0,895 do raio, que giram e
   aceleram quando o botão está pressionado.
8. **Ícone**: PNG branco com contorno escuro (`hud_*.png`) reenquadrado para ocupar ~88 % do
   quadro; meia-largura de 0,50 × o raio (rótulo de uma linha), 0,44 × (duas linhas) ou
   0,52 × (sem rótulo), um pouco acima do centro.
9. **Rótulo PT-BR**: `sans-serif-condensed` negrito, espaçamento 0,05, na cor do acento
   clareada, sombra preta; os nomes longos (`SOCO FORTE`, `CHUTE FORTE`, `AGARRAR FORTE`)
   quebram em **duas linhas** pré-alocadas; a largura máxima é 1,34 × o raio (uma linha) ou
   1,36 × (duas linhas), com auto-shrink para caber dentro do aro.
10. **Selo de "forte"** (só nos macros): pequeno disco de vidro com aro de acento e o raio
    (`hud_pesado`) no canto superior direito do botão, indicando o modificador `LT`.

### 1.3 Ícones

Os ícones são **glifos brancos com contorno escuro** (`#06111A`), sem disco e sem letra,
gerados em `tools/hud_icons.py` a partir das formas vetoriais de `tools/controls_art.py`
(as mesmas do port original) mais o triângulo de *play* do INICIAR. Cada PNG tem
**512×512** e é desenhado no HUD já colorido pelo `Paint` (branco; a engrenagem é branca, o
raio do selo recebe a cor do acento). Saída: `app/src/main/res/drawable-nodpi/hud_*.png`.

| Arquivo | Forma | Usado em |
|---|---|---|
| `hud_soco.png` | luva de boxe | SOCO, SOCO FORTE |
| `hud_chute.png` | tênis | CHUTE, CHUTE FORTE |
| `hud_agarrar.png` | mão aberta | AGARRAR, AGARRAR FORTE |
| `hud_correr.png` | chevron duplo (avanço) | CORRER |
| `hud_defender.png` | escudo | DEFENDER |
| `hud_pesado.png` | raio | PESADO e selo dos macros |
| `hud_alvo.png` | mira | ALVO |
| `hud_iniciar.png` | triângulo de play | INICIAR |
| `hud_voltar.png` | seta para a esquerda | VOLTAR |
| `hud_engrenagem.png` | engrenagem | AJUSTES |

Regenerar (requer `rsvg-convert`):

```sh
cd <raiz do projeto>
python3 tools/hud_icons.py     # regera os 10 hud_*.png 512x512
```

### 1.4 Stick, D-pad e engrenagem

- **Stick esquerdo (MOVER)** — instrumento de gelo: vidro, aro de sombra, aro de acento,
  **24 ticks** ao redor (um tick longo a cada 6, ou seja, 4 marcos cardeais), 3 arcos
  girando, anel interno a 0,62 do raio e um **knob** de vidro que caminha até 0,55 do raio.
  Pressionado/puxado: halo no knob, knob mais claro (`#16394D`), aro do knob mais grosso e
  um **feixe direcional** (cunha suave + arco aceso) na direção da inclinação.
- **Stick direito (CÂMERA)** — no modo **fixo** é o mesmo instrumento, com acento gelo
  (`#7FD7FF`). No modo **flutuante** só aparece enquanto o dedo está na tela: um poço de
  vidro circular sob o dedo, com arcos e knob que segue o arrasto. No modo **deslizar**
  (*swipe*) não há stick desenhado: o arrasto gira a câmera.
- **D-pad** — quatro discos de vidro separados (um por direção), cada um com aro de aço
  (`#DCE6F2`) e um **chevron** (branco com contorno escuro) apontando para o lado; o
  chevron cresce com a mola/pop ao ser pressionado. O D-pad é desenhado como quatro setas
  ao redor do centro; no editor ele é movido como uma peça só.
- **Engrenagem (AJUSTES)** — disco de vidro com o ícone de engrenagem em branco, no topo
  central. Toque abre o painel de ajustes e solta todos os controles; com um controle
  conectado, é o único botão que permanece na tela (abre o painel).

---

## 2. Mapa completo de controles e ações

Ordem das unidades = ordem de `Unit` em `native/touch.cpp` e das constantes em
`TouchControls.java`. A coluna "Equivalente Xbox" é só referência de origem — esse texto
**não aparece no HUD**; o layout guarda o índice da unidade, e o editor usa nomes de ação.

| Unidade | Controle na tela | Rótulo no HUD | Ícone | Ação no jogo | Equivalente Xbox | Acento | Centro padrão (x, y) |
|---:|---|---|---|---|---|---|---|
| 0 | analógico esquerdo | (sem rótulo) | — (instrumento) | mover / direção | stick esquerdo | Aço `#DCE6F2` | 0,130 · 0,760 |
| 1 | AGARRAR | `AGARRAR` | `hud_agarrar` | agarrar | A | Menta `#8BE6A8` | 0,855 · 0,835 |
| 2 | CORRER | `CORRER` | `hud_correr` | correr | B | Violeta `#B69CFF` | 0,917 · 0,700 |
| 3 | CHUTE | `CHUTE` | `hud_chute` | chute | X | Gelo `#7FD7FF` | 0,793 · 0,700 |
| 4 | SOCO | `SOCO` | `hud_soco` | soco | Y | Âmbar `#FFB347` | 0,855 · 0,565 |
| 5 | D-pad (4 setas) | (sem rótulo) | chevrons | direcional | D-pad | Aço `#DCE6F2` | 0,130 · 0,382 |
| 6 | INICIAR | `INICIAR` | `hud_iniciar` | iniciar / pausar | START | Ouro `#F2C14E` | 0,580 · 0,110 |
| 7 | VOLTAR | `VOLTAR` | `hud_voltar` | voltar | BACK | Aço `#DCE6F2` | 0,420 · 0,110 |
| 8 | PESADO | `PESADO` | `hud_pesado` | modificador de golpe forte | LT | Fogo `#FF8A4C` | 0,090 · 0,110 |
| 9 | DEFENDER | `DEFENDER` | `hud_defender` | defender / bloquear | RT | Ciano `#6FE3E1` | 0,910 · 0,110 |
| 10 | — (layout legado) | — | — | não desenhado/inalcançável | L3 | — | 0,235 · 0,920 |
| 11 | — (layout legado) | — | — | não desenhado/inalcançável | R3 | — | 0,700 · 0,920 |
| 12 | AJUSTES | (ícone) | `hud_engrenagem` | abre o painel de ajustes | engrenagem | Aço `#DCE6F2` | 0,500 · 0,110 |
| 13 | ALVO | `ALVO` | `hud_alvo` | alvo / travar mira | White | Branco-gelo `#EAF7FF` | 0,812 · 0,430 |
| 14 | — (layout legado) | — | — | não desenhado/inalcançável | Black | — | 0,898 · 0,430 |
| 15 | stick direito | (sem rótulo) | — (instrumento) | câmera | stick direito | Gelo `#7FD7FF` | 0,640 · 0,700 |
| 16 | SOCO FORTE | `SOCO FORTE` | `hud_soco` + selo | macro `LT + Y` (golpe forte) | — | Laranja `#FF9E3D` | 0,740 · 0,270 |
| 17 | CHUTE FORTE | `CHUTE FORTE` | `hud_chute` + selo | macro `LT + X` (chute forte) | — | Azul-claro `#6FC4FF` | 0,820 · 0,270 |
| 18 | AGARRAR FORTE | `AGARRAR FORTE` | `hud_agarrar` + selo | macro `LT + A` (agarrão forte) | — | Menta-claro `#7FE8BC` | 0,900 · 0,270 |

**Unidades só de layout (não desenhadas):** `L3` (10), `R3` (11) e `BLACK` (14) continuam
existindo no arquivo de layout para não quebrar layouts salvos, mas o HUD novo não as
desenha nem as aceita como toque — o editor também as ignora. O `RSTICK` (15) só aparece no
modo **fixo**; nos modos flutuante e deslizar ele não é desenhado.

### Layout padrão (retrato do que aparece na tela)

- **Esquerda, embaixo:** analógico **MOVER**. **Esquerda, no meio:** D-pad (4 setas ao
  redor do centro). **Canto superior esquerdo:** **PESADO**.
- **Topo (y = 0,110):** **PESADO** no canto esquerdo, **VOLTAR** (0,42), **AJUSTES** (0,50) e
  **INICIAR** (0,58) no centro, **DEFENDER** no canto direito — a fileira fica afastada da
  borda para o toque não disputar espaço com a barra do sistema.
- **Direita, embaixo:** losango **AGARRAR** (baixo), **CHUTE** (esquerda), **SOCO** (topo),
  **CORRER** (direita). Acima do losango: **ALVO** (0,812 · 0,430). Entre o losango e os
  cliques: stick direito **CÂMERA** (modo fixo, 0,640 · 0,700).
- **Sob o DEFENDER:** fileira de três macros **SOCO FORTE**, **CHUTE FORTE** e
  **AGARRAR FORTE** (0,740 / 0,820 / 0,900 · 0,270).

### Tamanhos

`lado = min(largura, altura)` da tela; raio base (× `escala` de 0,5 a 1,5):

| Controle | Raio base |
|---|---|
| sticks (esquerdo e direito) | 0,110 × lado |
| botões de ação do losango (AGARRAR/CORRER/CHUTE/SOCO) | 0,075 × lado |
| PESADO / DEFENDER / macros SOCO·CHUTE·AGARRAR FORTE | 0,060 × lado |
| cada seta do D-pad | 0,057 × lado (centros a ±0,100 × lado × escala do D-pad) |
| INICIAR / VOLTAR / ALVO | 0,055 × lado |
| engrenagem | 0,0322 × 1,3 ≈ 0,0419 × lado |

---

## 3. Animações por toque

Tudo é calculado no `onDraw` com relógio monotônico (`System.nanoTime()`), sem threads nem
`ObjectAnimator` — o estado de cada controle é um slot (19 controles + 4 setas do D-pad).

| Efeito | Como funciona |
|---|---|
| **Mola de pressão** | Cada slot tem posição `p` (0 solto → 1 pressionado) e velocidade `v`, integradas por `v += ((alvo − p) × 420 − v × 30) × dt` e `p += v × dt`, com `p` limitado a 0–1,3. Ao pressionar, o disco encolhe e o aro/arcos acendem; ao soltar, volta com pequeno quique. |
| **Pop do ícone** | No instante do toque o ícone cresce até ~30 % e oscila amortecido (`0,30 × e^(−11t) × sen(30t)`, por 400 ms). Ao soltar, encolhe até ~18 % com `0,18 × e^(−12t) × sen(28t)`. O chevron do D-pad e o knob do stick usam o mesmo `pop()`. |
| **Halo** | Gradiente radial na cor do acento, com raio ≈ 2× o do controle e alfa proporcional à pressão (`p × 0,9`); só é desenhado com `p > 0`. |
| **Arcos e ticks girando** | Os 3 arcos giram continuamente enquanto o controle está pressionado, a `1,2 + 2,6 × p` rad/s (aceleram junto com a pressão). O stick esquerdo tem ainda 24 ticks girando a meia velocidade; o stick flutuante/knob também gira. |
| **Ripple de toque** | Todo `ACTION_DOWN`/`POINTER_DOWN` em um controle (exceto a engrenagem, que já abre o painel) dispara uma onda na posição exata do dedo, na cor do acento do controle tocado: pool de 12 ondas, duração 430 ms, anel que sai de 4 dp até 52 dp com easing cúbico (`1 − (1−u)³`), halo radial e **6 faíscas** em círculo a cada 60° (0,3 rad de defasagem) enquanto `u < 0,62`. |
| **Brilho do vidro** | Arco branco fixo de 82° a 7 % no topo do disco; o alfa do vidro sobe de 0,88 para 0,96 com a pressão. |
| **Selo dos macros** | Raio no canto superior direito do macro (disco pequeno com aro do acento), estático; o macro inteiro participa de mola, pop, halo e ripple como os demais. |

O **redraw só acontece enquanto algo anima**: `step()` marca `animating` se alguma mola não
assentou (`|alvo − p| > 0,003` ou `|v| > 0,02`), se há pop dentro de 400 ms ou ripple dentro
de 430 ms; só então `postInvalidateOnAnimation()` é chamado. Parado, ou com um botão
segurado e já assentado, a view não redesenha — não há laço de animação gastando CPU/GPU.

---

## 4. Toque e otimização

- **Sem buffering de toque:** no `ACTION_DOWN` a view chama
  `requestUnbufferedDispatch(e)`; o evento chega ao jogo e ao HUD no mesmo quadro, sem
  esperar o próximo *vsync*/*batch* do Android.
- **Área de toque maior que o desenho:** o teste de acerto (`hitRole`) usa o raio desenhado
  × **1,2** para botões de ação, redondos e macros (raio de acerto 20 % maior), × 1,14 para
  cada seta do D-pad, × 1,25 para a engrenagem e × 1,75 para os sticks (limitados a
  `x < 0,45 × largura` para o stick esquerdo / `x > 0,45 × largura` para câmera nos modos
  não fixos, para não roubar o toque do lado oposto).
- **Multi-toque:** até 10 dedos simultâneos, rastreados por `pointerId`; cada dedo tem papel
  (stick, câmera, face, redondo, seta, macro) e posição. `ACTION_CANCEL` e `releaseAll()`
  soltam tudo.
- **Seta não troca de direção sozinha:** depois de tocar uma seta do D-pad, arrastar o dedo
  não muda a direção; só soltar e tocar outra seta.
- **Controle conectado:** quando um gamepad é detectado (`native/touch.cpp::Frame` →
  `controlsSync`/`setPad`), o HUD libera tudo e desenha apenas a engrenagem (para abrir os
  ajustes); ao desconectar, os controles voltam.
- **Pausa/background:** `DefJamActivity.onPause()` chama `controls.releaseAll()`; abrir o
  painel (engrenagem) ou o editor também solta tudo antes de continuar.
- **Sem texturas de botão:** os únicos bitmaps são os 10 ícones `hud_*.png` (512×512);
  vidro, aros, arcos, ticks, halo, brilho, chevron e ripple são vetoriais em `Canvas`.

---

## 5. Layout, editor de controles e ajustes

### 5.1 Arquivo de layout (`settings.toml`)

O layout é salvo no `settings.toml` (pasta privada do app, `files/settings.toml`) na tabela
`[controls]`: uma entrada `{x, y, scale}` por unidade, na ordem acima. `x` e `y` são
frações da tela (0–1, presas às bordas) e `scale` vai de **0,5 a 1,5** (50–150 %).
Compatibilidade: arquivo antigo com `controls_scale` único é lido como escala inicial de
todas as unidades; layouts antigos com o losango na posição apertada, a fileira do topo em
`y = 0,090` ou o D-pad em `0,393` são migrados para as posições novas (`kFormerUnits` em
`native/touch.cpp`); `SetUnit(..., commit=true)` e `ResetUnits()` gravam o arquivo.

### 5.2 Editor de layout (dentro dos ajustes)

- Abre por **Ajustes → Controles → Mover controles** (`DefJamActivity.beginLayoutEdit()`):
  o painel fecha, os controles ficam por cima do jogo e uma barra aparece embaixo.
- Na barra: dica `TOQUE NUM CONTROLE PARA MOVER OU AJUSTAR` (depois `NOME — TAMANHO`),
  **slider de tamanho 50–150 %** (passo 5 %) que vale para o controle selecionado, e os
  botões **PADRÃO** (restaura posições e tamanhos padrão) e **PRONTO** (sai do editor).
- Tocar num controle seleciona e arrasta (preso aos limites da tela); o anel de seleção e
  o nome da ação aparecem na barra; o layout é gravado ao fim de cada arrasto ou mudança de
  tamanho. Engrenagem e stick direito fora do modo fixo seguem regras próprias; L3, R3 e
  BLACK não aparecem.
- Os nomes das unidades no editor vêm de `TouchControls.NAMES`, em PT-BR:
  `MOVER, AGARRAR, CORRER, CHUTE, SOCO, D-PAD, INICIAR, VOLTAR, PESADO, DEFENDER, L3, R3,
  AJUSTES, ALVO, BLACK, CÂMERA, SOCO FORTE, CHUTE FORTE, AGARRAR FORTE`.

### 5.3 Ajustes do painel que o HUD lê

- **Opacidade dos botões** — 20–100 % (padrão 100 %), multiplica todos os alfas do HUD.
- **Stick direito** — **fixo** (padrão; o stick desenhado em 0,640 · 0,700), **flutuante**
  (poço de vidro que nasce sob o dedo) ou **deslizar** (arrasto gira a câmera).
- **Sensibilidade da câmera** — 50–300 % (padrão 300 %). O alcance de um toque cheio é
  `0,10 × lado ÷ (sensibilidade/100)`: a 100 % um empurrão cheio equivale a 0,10 do lado
  menor; a 300 %, a ~0,033. No modo flutuante, passar do alcance faz o centro do stick
  acompanhar o dedo. No modo deslizar, cada arrasto vira `Δ / (0,12 × lado ÷ sensibilidade)`
  de empurrão, e em `native/touch.cpp` esse empurrão decai ×0,8 por consulta (corta em 0,02).
- Demais abas do painel (Gráficos, Desempenho, Tela e Extras) são descritas no
  [`README.md`](../README.md). O painel e o editor usam o tema escuro próprio
  **Block Night** (`Theme.java`): vidro obsidiana `#0B131C`, cantos arredondados de 7 dp,
  borda fina `#24384C`, acentos ouro `#F2C14E`/gelo `#7FD7FF`, chips, sliders e switches
  desenhados pelo app.

---

## 6. Macros

Os três botões de macro executam um golpe inteiro por toque, com os tempos de `kMacros` em
`native/touch.cpp`. O `LT` desce um instante antes do botão modificado e tudo é solto no
fim; um toque novo enquanto outro macro está rodando é ignorado (`MacroStep`).

| Macro | Rótulo no HUD | Sequência (ms) | Duração |
|---|---|---|---:|
| `HARD_PUNCH` | `SOCO FORTE` | 50 ms `LT` → 120 ms `LT + Y` → 60 ms solto | 230 ms |
| `HARD_KICK` | `CHUTE FORTE` | 50 ms `LT` → 120 ms `LT + X` → 60 ms solto | 230 ms |
| `HARD_GRAB` | `AGARRAR FORTE` | 50 ms `LT` → 120 ms `LT + A` → 60 ms solto | 230 ms |

No HUD, cada macro usa o ícone da ação base (luva/tênis/mão) com o **selo de raio** no
canto; o estado "apertado" do dedo fica no bit `macros` para desenhar o botão pressionado
enquanto o dedo está nele.

---

## 7. Integração com o restante do app (onda "HUD Block Night + visual oficial Android")

Itens desta mesma leva de mudanças, além do HUD:

- **Ajustes e editor em PT-BR, visual escuro nativo "Block Night"** — `SettingsDialog.java`,
  `LayoutEditor.java` e `Theme.java` compartilham o tema escuro do app (vidro obsidiana,
  cantos de 7 dp, acentos ouro/gelo, sem widgets claros do sistema): título
  `Ajustes — Def Jam 2 PT-BR`, abas `GRÁFICOS`, `DESEMPENHO`, `TELA`, `CONTROLES` e `EXTRAS`,
  rodapé `As mudanças são salvas na hora` com `VOLTAR` e `PADRÕES`; barra do editor com
  `PADRÃO` e `PRONTO`. O nome do app vira **Def Jam 2 PT-BR** (`strings.xml`).
- **Contador de FPS desligado por padrão** — `fps_counter` em `src/common/options.h` e
  `nativeSettingsDefaults` em `native/settings_bridge.cpp` vêm desligados (`false`); pode ser
  ligado em **Tela → CONTADOR DE FPS**.
- **Tela sempre ligada** — `DefJamActivity.onCreate` adiciona `FLAG_KEEP_SCREEN_ON` à janela
  (vale enquanto o app está em primeiro plano; some em background, sem segurar a tela).
- **Ícone do app novo** — arte nova no tema Block Night (adaptive icon, mipmaps WebP).
- **Build otimizado** — o código nativo passa a ser compilado como **Release nos dois tipos
  de build** (`-DCMAKE_BUILD_TYPE=Release` no Gradle e padrão do CMake): `-O3
  -fomit-frame-pointer -fno-strict-aliasing -fsigned-char`, `NDEBUG`, fontes recompilados com
  `-O3`, `--gc-sections` no link e páginas de 16 KB — mantendo NDK `30.0.16138531`,
  `compileSdk 36` e CMake `3.22.1`.

## 8. Arquivos relacionados

| Arquivo | Papel |
|---|---|
| `app/src/main/java/com/datfooldive/defjam/TouchControls.java` | toda a arte vetorial, animações, toque e editor |
| `app/src/main/res/drawable-nodpi/hud_*.png` | 10 ícones 512×512 (branco com contorno escuro) |
| `tools/hud_icons.py` | gerador dos `hud_*.png` a partir de `tools/controls_art.py` |
| `native/touch.cpp` | estado dos dedos, overlay no pad, macros, layout e persistência |
| `native/settings_bridge.cpp` | JNI de ajustes, cheats, layout e sincronização do controle |
| `app/src/main/java/com/datfooldive/defjam/Theme.java` | tema escuro compartilhado (painel e editor) |
| `app/src/main/java/com/datfooldive/defjam/SettingsDialog.java` | painel de ajustes em PT-BR |
| `app/src/main/java/com/datfooldive/defjam/LayoutEditor.java` | barra do editor de layout |
