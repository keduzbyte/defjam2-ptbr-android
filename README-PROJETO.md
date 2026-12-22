# Def Jam 2 (Fight for NY) — Android nativo (PT-BR) — projeto

Port do **Def Jam: Fight for NY** (Xbox, USA — title id `0x45410049`, 2004 EA/AKI) para
**Android arm64**, em cima do port livre **PotatoRecomp/DefJam-FFNY-Android v1.4** (GPL-3.0),
feito com o SDK **XboxXBE-Recomp** (TGP482): o `default.xbe` (x86) é recompilado estaticamente
para C++ e roda num host nativo **Vulkan + SDL3**. Sem emulador.

> **Estado (2026-12-22, v1.5-blocknight):**
> - **Build e validação no moto g47 5G**: THX → intro → título a 59–60 fps; HUD Block Night
>   desenhado e animado nos **21 alvos**; Ajustes em PT-BR abrindo pelo GEAR e fechando no
>   BACK; contador de FPS desligado por padrão; tela sempre ligada; **QA automatizada:
>   41 PASS · 0 FAIL · 0 WARN**, sem FATAL/ANR/erro `defjam` no logcat.
> - **HUD "Block Night"** (`TouchControls.java`, `hud_*.png`, `tools/hud_icons.py`,
>   `native/touch.cpp`): instrumentos de vidro com acento por ação, ícones brancos com
>   contorno, rótulos PT-BR, mola/pop/halo/ripple com faíscas a cada toque; layout ajustado
>   (fileira do topo em y=0,110, D-pad em y=0,382) com migração automática de layouts antigos.
> - **Visual oficial Android** (mesma leva): ajustes e editor em PT-BR com tema escuro
>   próprio "Block Night", nome do app **Def Jam 2 PT-BR**, ícone novo, contador de FPS
>   desligado por padrão, tela sempre ligada e compilação nativa otimizada (Release com
>   `-O3`/`NDEBUG` nos dois tipos de build).
> - **APK**: [`apk/DefJam2-PTBR-v1.5-blocknight.apk`](apk/DefJam2-PTBR-v1.5-blocknight.apk)
>   — 25.550.753 B, debug-assinado, `com.datfooldive.defjam`, versionName
>   `1.5-blocknight` / code `2`, minSdk 29, targetSdk 36, label **Def Jam 2 PT-BR**;
>   SHA-256 `3cfba9c07da4d1500896d750ceb6ac52b2773f51c05458b254594e7a752fd201`
>   (`apk/DefJam2-PTBR-v1.5-blocknight.apk.sha256`).
> - **Publicação**: repositório público
>   [keduzbyte/defjam2-ptbr-android](https://github.com/keduzbyte/defjam2-ptbr-android),
>   release [v1.5-blocknight](https://github.com/keduzbyte/defjam2-ptbr-android/releases/tag/v1.5-blocknight)
>   e site em [keduzbyte.github.io/defjam2-ptbr-android](https://keduzbyte.github.io/defjam2-ptbr-android/);
>   guia [INSTALAR-SEM-PC.md](docs/INSTALAR-SEM-PC.md), demo em GIF e templates de issue.
>   **Escopo do PT-BR:** HUD, Ajustes e editor; os textos internos do jogo seguem em inglês.

## Base e dados

- **Base**: [PotatoRecomp/DefJam-FFNY-Android](https://github.com/PotatoRecomp/DefJam-FFNY-Android)
  v1.4 (GPL-3.0) — `app/` (Activity, GameImporter, LayoutEditor, SettingsDialog, Theme,
  TouchControls), `native/` (host SDL3 + render Vulkan + toque), `src/` (código host do jogo),
  `sdk/` (XboxXBE-Recomp com runtime Android), `config/game.toml` (símbolos do XBE USA),
  `tools/host/` (recompilador `xbe_recomp` para PC), `tools/controls_art.py` (formas dos
  controles), `build.sh` (Linux) e Gradle (AGP 8.10.1 / Gradle 8.11.1).
- **Dump USA**: `origem/Def Jam - Fight for NY (USA).xiso.iso` (ignorado no git) —
  3.023.831.040 B, XISO (arquivo de `def-jam-fight-for-ny-.-xbox` no archive.org; zip md5
  `15c79cdcf4c457199295a8769bd61373`, ISO sha1 `213529352df683119876075c5eec76e21c83a873`).
  - `default.xbe`: 3.284.992 B, **sha1 `4352dc8438bce03e792fab51e5cbf24ef492f770`** (o app
    confere o sha1 do XBE e o mesmo dump foi usado na recompilação).
  - Árvore extraída (`extract-xiso` 2.7.1): 2,9 GB — `assets/`, `audio/`, `fonts/`, `motion/`,
    `movies/`, `screens/`, `default.xbe`, `fighter.xml`, `gamedata.xml`, `gconfig.xml`,
    `venue.xml`.
- **No celular**: o ISO fica em `/sdcard/DefJam/defjam_ffny_usa.iso` (o app procura em
  `/storage/emulated/0/DefJam`, `/sdcard/DefJam`, cartões e na pasta privada; aceita ISO ou
  arquivos extraídos com `default.xbe` ao lado das pastas).

## HUD "Block Night" (novo)

Documento completo de referência: [`docs/HUD-BLOCK.md`](docs/HUD-BLOCK.md).

- **Arquivos**: `app/src/main/java/com/datfooldive/defjam/TouchControls.java` (toda a arte
  vetorial, animações, toque e editor), `app/src/main/res/drawable-nodpi/hud_*.png`
  (10 ícones 512×512 brancos com contorno escuro `#06111A`), `tools/hud_icons.py` (gerador
  dos ícones a partir de `tools/controls_art.py` + play do INICIAR), `native/touch.cpp`
  (estado dos dedos, overlay no pad, macros, layout) e `native/settings_bridge.cpp` (JNI).
- **Linguagem visual**: disco de vidro `#0A141E` (alfa ~0,88–0,96 × opacidade), brilho de
  82° a 7 %, aro de sombra preto (62 %), aro de acento (0,052–0,074 do raio) e aro interno
  (0,022), 3 arcos de 44° a 120° girando a 0,895 do raio, ticks nos sticks (24, com marco a
  cada 6), ícone branco (0,41 do raio de meia-largura com rótulo), rótulo PT-BR em
  `sans-serif-condensed` negrito com sombra.
- **Acentos**: menta `#8BE6A8` (AGARRAR), violeta `#B69CFF` (CORRER), gelo `#7FD7FF` (CHUTE e
  stick direito), âmbar `#FFB347` (SOCO), fogo `#FF8A4C` (PESADO), ciano `#6FE3E1`
  (DEFENDER), branco-gelo `#EAF7FF` (ALVO), ouro `#F2C14E` (INICIAR), aço `#DCE6F2` (MOVER,
  D-PAD, VOLTAR, AJUSTES), macros laranja `#FF9E3D` (SOCO FORTE), azul-claro `#6FC4FF` (CHUTE
  FORTE) e menta-claro `#7FE8BC` (AGARRAR FORTE).
- **Mapa do HUD** (sem letras do Xbox): stick esquerdo (mover), stick direito (câmera),
  D-pad de 4 setas com chevron, A→**AGARRAR**, B→**CORRER**, X→**CHUTE**, Y→**SOCO**,
  LT→**PESADO** (raio), RT→**DEFENDER** (escudo), White→**ALVO** (mira), START→**INICIAR**
  (play), BACK→**VOLTAR**, engrenagem→AJUSTES, macros **SOCO FORTE** (LT+Y), **CHUTE FORTE**
  (LT+X) e **AGARRAR FORTE** (LT+A) com selo de raio. L3, R3 e Black continuam no layout
  (`Unit` 10/11/14) mas não são desenhados nem aceitam toque.
- **Animações**: mola de pressão por slot (`v += ((alvo−p)·420 − v·30)·dt`, p ∈ [0, 1,3]),
  pop do ícone (+30 % / −18 %, 400 ms, senoide amortecida), halo radial na cor do acento,
  arcos/ticks que aceleram de 1,2 para 3,8 rad/s com a pressão, e **ripple** de 430 ms
  (anel 4→52 dp com easing cúbico, halo e **6 faíscas** a cada 60°) na posição do dedo, pool
  de 12.
- **Otimização**: `requestUnbufferedDispatch` no `ACTION_DOWN`; áreas de toque ×1,2 (botões,
  redondos, macros), ×1,14 (setas), ×1,25 (engrenagem) e ×1,75 (sticks); `postInvalidateOnAnimation()`
  só enquanto há mola, pop (400 ms) ou ripple (430 ms) ativos; até 10 dedos; gamepad
  esconde tudo menos a engrenagem e solta os toques.
- **Layout**: posições padrão de `native/touch.cpp` (stick 0,130·0,760; losango 0,855·0,835 /
  0,917·0,700 / 0,793·0,700 / 0,855·0,565; D-pad 0,130·0,382, livre do alvo ampliado do
  stick; fileira do topo em y=0,110 — PESADO 0,090, VOLTAR 0,420, AJUSTES 0,500, INICIAR
  0,580, DEFENDER 0,910; ALVO 0,812·0,430; stick direito 0,640·0,700; macros
  0,740/0,820/0,900 · 0,270). Tamanhos por tipo (stick 0,110 do lado; losango 0,075; LT/RT
  0,060; seta 0,057; demais 0,052; engrenagem 0,0322×1,3) × escala 50–150 % por unidade.
  Persistido em `[controls]` do `settings.toml`; migração das posições antigas
  (`kFormerUnits`: losango, White/Black, D-pad em 0,393, topo em y=0,090) e do
  `controls_scale` legado.
- **Sticks/câmera**: modos fixo (padrão), flutuante (poço nasce sob o dedo, centro acompanha
  além do alcance) e deslizar (*swipe*, empurrão normalizado por `0,12 × lado ÷ sensibilidade`
  e decaimento ×0,8 por consulta no nativo); sensibilidade 50–300 % (padrão 300 %; alcance
  cheio = `0,10 × lado ÷ (sens/100)`).
- **Macros**: passos de 50 ms `LT`, 120 ms `LT + botão`, 60 ms solto (230 ms); um por vez;
  toque durante a execução é ignorado.
- **Editor**: barra inferior com dica e nome da ação (`NOME — TAMANHO`), slider de tamanho
  50–150 % (passo 5 %), **PADRÃO** e **PRONTO**; arrasto preso às bordas; grava ao soltar.

## Ajustes e visual oficial Android (mesma leva)

- **PT-BR + tema escuro nativo "Block Night"**: `Theme.java`, `SettingsDialog.java` e
  `LayoutEditor.java` compartilham o visual escuro do app — vidro obsidiana `#0B131C`, cantos
  arredondados de 7 dp, borda fina `#24384C`, acentos ouro `#F2C14E`/gelo `#7FD7FF`, chips,
  sliders e switches próprios (sem widgets claros do sistema). Painel com título
  `Ajustes — Def Jam 2 PT-BR`, abas **GRÁFICOS / DESEMPENHO / TELA / CONTROLES / EXTRAS**,
  rodapé `As mudanças são salvas na hora` com `VOLTAR` e `PADRÕES`; barra do editor com
  `TOQUE NUM CONTROLE PARA MOVER OU AJUSTAR`, `NOME — TAMANHO`, `PADRÃO` e `PRONTO`; nomes das
  unidades em português (`NAMES` em `TouchControls.java`). O nome do app vira **Def Jam 2
  PT-BR** (`res/values/strings.xml`).
- **Contador de FPS desligado por padrão** (`fps_counter = false` em `src/common/options.h` e
  `nativeSettingsDefaults` em `native/settings_bridge.cpp`); continua ligável em **Tela →
  CONTADOR DE FPS**.
- **Tela sempre ligada** durante o jogo (`FLAG_KEEP_SCREEN_ON` em `DefJamActivity.onCreate`;
  a flag acompanha a janela e não segura a tela em segundo plano).
- **Ícone novo do app** (identidade Block Night, adaptive icon nos mipmaps WebP).
- **Build otimizado (debug e release)**: `app/build.gradle` passa `-DCMAKE_BUILD_TYPE=Release`
  no `defaultConfig` (e o `CMakeLists.txt` usa Release por padrão); `CMakeLists.txt` compila
  `main` com `-O3 -fomit-frame-pointer -fno-strict-aliasing -fsigned-char` e `NDEBUG`, os
  fontes gerados com `-O3 -fomit-frame-pointer`, link com `-Wl,--gc-sections` e páginas de
  16 KB (`-Wl,-z,max-page-size=16384`). Mantém NDK `30.0.16138531`, `compileSdk 36` e CMake
  `3.22.1`.

## Ferramentas instaladas (host Linux)

- SDK Android em `~/.local/opt/android-sdk`: `platforms;android-36`, `build-tools;36.0.0`,
  `cmake;3.22.1`, **`ndk;30.0.16138531`** (além do 28.2 já existente), `platform-tools`.
- JDK 21 (`~/.local/opt/jdk-21`), LLVM 23 (`~/DevCaches/llvm/LLVM-23.1.8-Linux-X64`),
  cmake/ninja do sistema, `extract-xiso` 2.7.1 em `~/defjam-build/extract-xiso/build`.
- Gradle baixou o wrapper 8.11.1 e as dependências (AGP 8.10.1, SDL3 `release-3.4.16`,
  glslang 16.0.0, toml++ 3.4.0, Dear ImGui 1.91.0, VMA) em `~/.gradle`.
- Ícones do HUD: `rsvg-convert` (librsvg) + Python 3 para `tools/hud_icons.py`.

## Build reproduzido (Linux)

```sh
cd ~/defjam-build/potato         # cópia de trabalho (o repo do projeto tem o mesmo fonte)
mkdir -p assets && cp <dump>/default.xbe assets/default.xbe
cmake -S tools/host -B out/host -G Ninja -DCMAKE_BUILD_TYPE=Release   # xbe_recomp (clang)
cmake --build out/host
./out/host/xbe_recomp config/game.toml --xdk sdk/xdk                 # → generated/game (117 MB)
JAVA_HOME=~/.local/opt/jdk-21 ANDROID_HOME=~/.local/opt/android-sdk ./gradlew assembleRelease
# app/build/outputs/apk/release/app-release.apk
```

- `xbe_recomp`: 19.315 funções, 740.683 instruções (termina em segundos).
- Gradle: BUILD SUCCESSFUL em ~3 min (primeira vez; compila `libmain.so` com NDK 30).
- **APK final (v1.5-blocknight)**: `apk/DefJam2-PTBR-v1.5-blocknight.apk` (25.550.753 B,
  debug-assinado, `com.datfooldive.defjam`, versionName `1.5-blocknight` / code `2`, minSdk
  29, targetSdk 36, label `Def Jam 2 PT-BR`; sha256 `3cfba9c0…fd201`). `./gradlew
  assembleRelease` roda em ~3 s incremental (com o C++ já compilado) e ~1 min 40 s
  recompilando o nativo com `-O3`. O APK base v1.4 (24.541.025 B, versionName 1.4 / code 1)
  saiu de `apk/` para dar lugar ao final.
- Fonte do build: `TouchControls.java`, `hud_*.png`, `tools/hud_icons.py`,
  `tools/app_icon.py`, `Theme.java`, `SettingsDialog.java`, `LayoutEditor.java`,
  `DefJamActivity.java`, `strings.xml`, `native/touch.cpp`, `native/settings_bridge.cpp`,
  `src/common/options.h`, `app/build.gradle`, `CMakeLists.txt`; `build.sh` regenera
  `generated/game` se preciso.

## Validado no moto g47 5G (ZF525PBKDV — Android 16, 2400×1080, Mali-G57 MC2)

- Log (`adb logcat -s defjam`): `Game: default.xbe in /sdcard/DefJam/defjam_ffny_usa.iso,
  sha1 4352dc84…`; `GPU: Mali-G57 MC2 (Vulkan 1.3.219)`; `widescreen 1.6667, guest 640x480,
  back buffer 2400x1080`; `audio: SDL3 48000 Hz stereo`.
- Fluxo: THX → intro (filme) → título **Def Jam FIGHT FOR NY — Press START** a **59–60 fps**;
  o START do HUD responde (segurar ~0,45 s; o `input tap` de ~100 ms não é lido pelo jogo no
  título) e entra na atração (câmera da cidade, 31 fps).
- HUD base (build anterior): `TouchControls.java` desenhando PNGs `ctl_*.png` (normal/held):
  sticks, D-pad, A/B/X/Y com ações (mão/corrida/chute/soco), LT/RT, White/Black, L3/R3, START,
  BACK, engrenagem (ajustes) + macros **LB+Y / LT+X / LT+A**; `SettingsDialog` no estilo ImGui
  (abas Graphics / Performance / Display / Controls / Cheats) — resol. 65 % (1560×702), AA off.
- Capturas do build base: `docs/screenshots/01_titulo_hud.jpg`, `02_ajustes_base.jpg`,
  `03_intro_com_hud.jpg`, `04_atracao.jpg`.
- **HUD Block Night (v1.5-blocknight)**: QA automatizada (`/tmp/opencode/defjam_qa.py`, log
  `/tmp/opencode/defjam_qa_run2.log`): **PASS=41 · FAIL=0 · WARN=0 · INFO=2 · SKIP=1** —
  boot em 3,5 s; título sem contador de FPS; Ajustes PT-BR abriu pelo GEAR (uiautomator:
  `Ajustes — Def Jam 2 PT-BR`, abas `GRÁFICOS`, `DESEMPENHO`, `TELA`, `CONTROLES`, `EXTRAS`,
  `RESOLUÇÃO`, `PADRÕES`…) e fechou no BACK; os **21 alvos** do HUD (SOCO, AGARRAR, CORRER,
  CHUTE, PESADO, DEFENDER, ALVO, VOLTAR, INICIAR, macros SOCO/CHUTE/AGARRAR FORTE, 4 setas do
  D-pad, sticks MOVER e CÂMERA e engrenagem) com animação medida por diff de pixels na ROI
  durante o hold (SOCO Δ33,5; AGARRAR Δ38,7–41,3; INICIAR Δ33,0; MOVER Δ39,0; CÂMERA Δ28,1;
  macros Δ9,7/11,9/20,2; setas Δ15,5–20,2); L3/R3/BLACK confirmados como no-op (fora do HUD
  novo); avanço START → A → B → START → A sem crash; app vivo e focado no fim; nenhum
  FATAL/ANR/erro `defjam` no logcat.
- Capturas novas (2400×1080) em `docs/screenshots/`: `05_hud_blocknight_titulo.jpg`,
  `06_ajustes_ptbr.jpg`, `07_hold_agarrar.jpg`, `08_hold_soco.jpg`, `09_hold_iniciar.jpg`,
  `10_hold_mover.jpg`, `11_hold_macro_soco_forte.jpg`, `12_hold_dpad_direita.jpg`,
  `13_thx_hud_blocknight.jpg`, `14_hold_chute.jpg`, `15_hold_camera.jpg`,
  `16_hold_correr.jpg`. As capturas 07–12 foram **refeitas no título** (as primeiras tinham
  pego diálogos de Autosave/Hard Disk do jogo) e 13 é o THX real (antes era a tela de
  licenças); 14–16 são novas (CHUTE, stick CÂMERA, CORRER).

## Arquivos do repositório

```
README.md               vitrine (badges, baixar, HUD, capturas, ajustes, desempenho, instalação, build)
README-PROJETO.md       este documento (estado técnico, base, build, decisões)
CHANGELOG.md            histórico (Keep a Changelog; [1.5-blocknight] fechada com QA)
LEIA-ME.txt             atalho curto
LICENSE                 GPL-3.0 (herdada do upstream)
docs/
  HUD-BLOCK.md          HUD Block Night: linguagem, mapa, animações, layout, editor, macros
  INSTALAR-SEM-PC.md    guia passo a passo só pelo celular (download, ISO, import, problemas)
  index.html            site do projeto (GitHub Pages, tema Block Night, responsivo)
  banner.png            banner do projeto (1600×500)
  demo.gif              gravação real no g47: HUD em ação no título → INICIAR → menu (960×432, 7,75 s)
  icon.png              ícone do app (432×432) para README/site
  social-preview.png    card 1280×640 para preview social / og:image
  screenshots/          capturas 2400×1080 (01–04 build base; 05–16 build v1.5-blocknight)
apk/                    DefJam2-PTBR-v1.5-blocknight.apk + .sha256
.github/ISSUE_TEMPLATE/ bug_report.yml, funcionou.yml, config.yml
app/                    Activity, SettingsDialog, LayoutEditor, TouchControls, Theme, huds e ícone
native/                 host SDL3 + Vulkan + toque + JNI de ajustes
src/                    código host do jogo (opções, cheats, input)
sdk/                    XboxXBE-Recomp com runtime Android
config/game.toml        entrada do recompilador (símbolos do XBE USA)
tools/
  hud_icons.py          gera os 10 hud_*.png 512×512 (rsvg-convert)
  app_icon.py           gera o ícone do app (adaptive + legacy WebP, rsvg-convert/PIL)
  controls_art.py       formas vetoriais dos controles (glove, sneaker, hand, dash, shield, bolt…)
  host/                 recompilador para PC (xbe_recomp)
origem/                 dump ISO local (ignorado no git)
assets/                 default.xbe para o build (ignorado no git)
```

## Decisões

1. **Base PotatoRecomp v1.4**: leve, Linux, mesma linhagem XboxXBE-Recomp/Black-Android, já
   compilada e rodando no g47. O dump USA (`4352dc84…`) e o `config/game.toml` do Linux são
   preservados; não regenerar o TOML.
2. **HUD em Canvas + ícones PNG pequenos** em vez de PNGs de botão completos (como o
   `ctl_*.png` antigo): vidro, aros, arcos, ticks, halo, brilho, chevrons e ripple são
   vetoriais e nítidos em qualquer DPI; só os 10 glifos brancos são bitmap (512×512). O
   desenho é feito na `View` Android por cima do `SDLSurface`, como no port original.
3. **Acento por ação + rótulo PT-BR**: cada ação tem cor e nome próprios (sem letras do
   controle Xbox). Ícones brancos com contorno escuro garantem leitura sobre o vidro e sobre
   a cena escura do jogo.
4. **Animação e otimização juntas**: mola/pop/ripple dão feedback tátil; o redraw só roda
   enquanto algo se move (parado não gasta), o toque não passa por buffering
   (`requestUnbufferedDispatch`) e a área de acerto é maior que o desenho (+20 % nos botões).
5. **Layout compatível**: `native/touch.cpp` segue a ordem de `Unit` do upstream; L3/R3/Black
   ficam no arquivo mas somem do HUD; posições padrão antigas migram sozinhas; escala
   50–150 % por controle no `settings.toml`.
6. **Visual do app**: tema escuro nativo compartilhado entre painel e editor, textos em
   PT-BR; FPS desligado por padrão para não poluir a tela; tela sempre ligada para sessões
   longas; release com flags otimizadas.
7. **Documentação pública**: README vitrine no padrão dos projetos anteriores, documento
   técnico próprio ([`docs/HUD-BLOCK.md`](docs/HUD-BLOCK.md)) e este `README-PROJETO.md` com
   estado, caminhos e decisões; banner e capturas 05–16 feitas após a validação.
8. **Vitrine e GitHub**: site estático em `docs/index.html` (GitHub Pages, tema Block Night,
   sem dependências externas), demo em GIF gravado no aparelho (`docs/demo.gif`), guia
   `docs/INSTALAR-SEM-PC.md`, card social `docs/social-preview.png`, templates de issue
   (bug e "funcionou") e Discussões habilitadas. O README deixa explícito que o PT-BR cobre
   HUD, Ajustes e editor — os textos internos do jogo ainda são em inglês.

## Próximos passos

1. ~~Build + QA da leva~~ — feito em 2026-12-22 (v1.5-blocknight, APK + sha256 em `apk/`,
   QA 41 PASS · 0 FAIL, capturas 05–16, demo em GIF).
2. Medir FPS/fluidez do jogo no build novo (título/atração) e registrar em Desempenho.
3. ~~Publicar o repositório~~ — feito em 2026-12-22: `keduzbyte/defjam2-ptbr-android`
   (público), release `v1.5-blocknight` com o APK + SHA-256, tópicos, Discussões e site
   GitHub Pages em <https://keduzbyte.github.io/defjam2-ptbr-android/>; templates de issue.
4. Depois: tradução dos textos internos do jogo (menus/cutscenes) — estudar
   `screens/screens.viv`, `fonts/fonts.viv` e o `cmfren.loc` (tradução francesa do disco) como
   referência de formato; otimização fina (PGO/afinagem) se necessário; CI.

## Alternativas de base (anotado)

- `contatg/Def-Jam-Android-Native-Port` v1.5-138-v17 (GPL-3.0, derivado do PC
  `vyanhursky/DefJamFFNY-recomp`): porta Android mais nova, com launcher, importador de ISO no
  aparelho, 30/60/120 fps, editor de controles e online (FFNY Online) — porém build
  PowerShell/Windows e árvore de 1.150 arquivos. Serve de referência para ideias (ex.:
  pacotes de idioma e legendas do PC).
- `vyanhursky/DefJamFFNY-recomp` (PC, 322★, ativo): suporta **language packs** (menus,
  legendas, fontes) e o `cmfren.loc` francês do disco — referência para a tradução PT-BR.
- Escolha atual: **PotatoRecomp** (leve, Linux, mesma linhagem XboxXBE-Recomp/Black-Android),
  já compilada e rodando no g47.
