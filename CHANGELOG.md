# Changelog

Todas as mudanças notáveis deste projeto são documentadas aqui. Formato baseado em
[Keep a Changelog](https://keepachangelog.com/pt-BR/1.1.0/); o versionamento acompanha a base
(`1.4`, PotatoRecomp/DefJam-FFNY-Android) e as releases da leva (`1.5-blocknight`).

## [1.5-blocknight] — 2026-12-22 — HUD Block Night + visual oficial Android

Base: **PotatoRecomp/DefJam-FFNY-Android v1.4** (GPL-3.0). Dump USA (`default.xbe` SHA-1
`4352dc8438bce03e792fab51e5cbf24ef492f770`) e build Linux (NDK `30.0.16138531`,
`compileSdk 36`, CMake `3.22.1`) mantidos.

### Adicionado

- **HUD "Block Night"** em `TouchControls.java` (Canvas em tempo real): cada controle é um
  instrumento de **vidro escuro `#0A141E`** com brilho, aro de sombra, aro duplo de acento,
  3 arcos de 44° girando e ticks; **um acento por ação** — AGARRAR menta `#8BE6A8`, CORRER
  violeta `#B69CFF`, CHUTE gelo `#7FD7FF`, SOCO âmbar `#FFB347`, PESADO fogo `#FF8A4C`,
  DEFENDER ciano `#6FE3E1`, ALVO branco-gelo `#EAF7FF`, INICIAR ouro `#F2C14E`, VOLTAR aço
  `#DCE6F2`, stick direito gelo, macros SOCO/CHUTE/AGARRAR FORTE.
- **Ícones próprios** `hud_*.png` (512×512, glifo branco com contorno escuro, sem disco e
  sem letra) gerados por `tools/hud_icons.py` a partir de `tools/controls_art.py`: luva,
  tênis, mão, chevron duplo, escudo, raio, mira, play, seta, engrenagem.
- **Rótulos PT-BR no HUD** (`AGARRAR`, `CORRER`, `CHUTE`, `SOCO`, `PESADO`, `DEFENDER`,
  `ALVO`, `INICIAR`, `VOLTAR`, `SOCO FORTE`, `CHUTE FORTE`, `AGARRAR FORTE`) e nomes das
  unidades no editor (`MOVER`, `AJUSTES`, `CÂMERA`, `D-PAD`…); nenhuma letra de botão do
  controle Xbox na tela.
- **Animações por toque**:
  - mola de pressão por controle (o disco encolhe, aro e arcos acendem, com quique ao
    soltar);
  - pop do ícone (+30 % ao pressionar, −18 % ao soltar, 400 ms);
  - halo radial na cor do acento;
  - **ripple com 6 faíscas** (anel + halo, 430 ms) em todo toque de controle, na posição do
    dedo e na cor do controle; pool de 12;
  - arcos e ticks (24 ticks no stick, marco a cada 6) girando e **acelerando com a pressão**
    (1,2 → 3,8 rad/s).
- **Sticks e câmera**: stick esquerdo com knob, feixe direcional e arco de inclinação; stick
  direito nos modos **fixo** (padrão), **flutuante** (poço de vidro nasce sob o dedo) e
  **deslizar** (*swipe*, com decaimento suave no nativo); sensibilidade 50–300 %.
- **D-pad redesenhado**: quatro discos de vidro separados com chevrons (branco + contorno
  escuro) que respondem à pressão.
- **Macros com selo de raio**: SOCO FORTE (`LT + Y`), CHUTE FORTE (`LT + X`) e AGARRAR FORTE
  (`LT + A`), com os mesmos tempos do nativo (230 ms, um por vez).
- **Editor de layout em PT-BR**: barra com `TOQUE NUM CONTROLE PARA MOVER OU AJUSTAR`,
  `NOME — TAMANHO`, slider de tamanho 50–150 % (passo 5 %), `PADRÃO` e `PRONTO`; unidades não
  usadas (L3, R3, Black) ficam fora do desenho e do editor; posições antigas (losango, fileira
  do topo em y=0,090, D-pad em 0,393) e `controls_scale` legado migram para o formato novo.

### Alterado

- **Toque mais responsivo e econômico**: `requestUnbufferedDispatch` no `ACTION_DOWN` (o
  toque não espera o batch do Android); área de acerto **20 % maior** que o desenho nos
  botões (×1,2; setas ×1,14; engrenagem ×1,25; sticks ×1,75); redraw
  (`postInvalidateOnAnimation`) **só enquanto há animação** (mola, pop ou ripple) — parado
  ou com botão segurado já assentado a view não redesenha. A fileira do topo sobe para
  `y = 0,110` e o D-pad vai para `y = 0,382` (livres da borda e do alvo ampliado do stick);
  layouts antigos com essas posições são migrados (`kFormerUnits`).
- **Visual oficial Android**: tema escuro próprio **Block Night** (`Theme.java`: vidro
  obsidiana `#0B131C`, cantos arredondados de 7 dp, borda fina, acentos ouro `#F2C14E` e gelo
  `#7FD7FF`, chips, sliders e switches próprios) compartilhado por `SettingsDialog` e
  `LayoutEditor`; painel com título **Ajustes — Def Jam 2 PT-BR**, textos e abas em **PT-BR**
  (**GRÁFICOS**, **DESEMPENHO**, **TELA**, **CONTROLES**, **EXTRAS** — com rótulos como
  `RESOLUÇÃO`, `VSYNC (SEM RASGAR)`, `PULAR QUADROS`, `CONTADOR DE FPS`, `OPACIDADE DOS
  BOTÕES`, `STICK DIREITO`, `MOVER CONTROLES`, `DESBLOQUEAR TUDO`, `DEFESA PERFEITA`), rodapé
  `As mudanças são salvas na hora` com `VOLTAR` e `PADRÕES`; barra do editor com
  `TOQUE NUM CONTROLE PARA MOVER OU AJUSTAR`, `NOME — TAMANHO`, `PADRÃO` e `PRONTO`; nome do
  app **Def Jam 2 PT-BR** (`strings.xml`). Valores aplicados na hora e gravados em
  `settings.toml` (sliders gravam ao soltar).
- **Contador de FPS desligado por padrão** (`fps_counter` e padrões do painel); pode ser
  religado em Tela.
- **Tela sempre ligada** durante o jogo (`FLAG_KEEP_SCREEN_ON`).
- **Ícone do app novo** (identidade Block Night, adaptive icon nos mipmaps WebP).
- **Compilação nativa otimizada nos dois tipos de build**: Gradle passa
  `-DCMAKE_BUILD_TYPE=Release` no `defaultConfig` e o CMake usa Release por padrão; `-O3
  -fomit-frame-pointer -fno-strict-aliasing -fsigned-char`, `NDEBUG`, fontes recompilados com
  `-O3`, `-Wl,--gc-sections` e páginas de 16 KB, mantendo NDK `30.0.16138531`, `compileSdk 36`
  e CMake `3.22.1`.
- **README.md** reescrito como vitrine PT-BR (badges, botões de baixar/release/site, índice,
  demonstração com GIF, destaques, capturas, HUD, ajustes, desempenho, controles, dados do
  jogo, instalação, FAQ, site, build, estrutura, créditos) com banner (`docs/banner.png`) e
  as capturas novas `05_hud_blocknight_titulo.jpg` … `16_hold_correr.jpg`; as capturas 01–04
  seguem documentadas como build base (HUD anterior). O escopo do PT-BR fica explícito: HUD,
  Ajustes e editor; os textos internos do jogo continuam em inglês nesta versão.

### Documentação e repositório

- [`docs/HUD-BLOCK.md`](docs/HUD-BLOCK.md): linguagem visual, paleta, anatomia dos botões,
  mapa completo de controles/ações, animações, toque/otimização, layout e editor, ajustes,
  macros.
- `README-PROJETO.md` atualizado (estado, base, dump, build, caminhos, decisões);
  `CHANGELOG.md` e `LEIA-ME.txt` criados.

### Validação no aparelho e release

- **Build (Release)**: `./gradlew assembleRelease` → `app-release.apk` **25.550.753 B**
  (`com.datfooldive.defjam`, versionName `1.5-blocknight` / code `2`, minSdk 29, targetSdk
  36, label **Def Jam 2 PT-BR**), debug-assinado, instalado no **moto g47 5G** (`ZF525PBKDV`,
  Android 16, 2400×1080, Mali-G57 MC2) com `pm clear` + `appops allow`.
- **Bugs corrigidos na revisão**: Y invertido do knob do right stick flutuante (agora
  `ky = y − py·r·0,64`); botões presos ao perder foco (`releaseAll()` em
  `onWindowFocusChanged(false)` além de `onPause`); guardas para raio ≤ 0/NaN em `glowAt` e
  `floatingCamera`; `wake()` não distorce mais o `dt` em 90/120 Hz; ícones reenquadrados (bbox
  até ~88 % do quadro) e traço uniforme (`WHITE_STROKE=18`, `DARK_STROKE=31`).
- **QA automatizada no g47** (`/tmp/opencode/defjam_qa.py`, log
  `/tmp/opencode/defjam_qa_run2.log`): **PASS=41 · FAIL=0 · WARN=0 · INFO=2 · SKIP=1**.
  Boot 3,5 s (THX), título sem FPS no canto; Ajustes PT-BR abriu pelo GEAR e fechou no BACK;
  os 21 alvos do HUD com animação medida por diff de pixels na ROI durante o hold (SOCO
  Δ33,5; AGARRAR Δ38,7–41,3; INICIAR Δ33,0; MOVER Δ39,0; CÂMERA Δ28,1; macros
  Δ9,7/11,9/20,2; setas Δ15,5–20,2; botões Δ13,6–24,6); L3/R3/BLACK no-op esperados;
  avanço START → A → B → START → A sem crash; app vivo/focado; nenhum FATAL/ANR/erro
  `defjam` no logcat.
- **Capturas novas (2400×1080)** em `docs/screenshots/`: `05_hud_blocknight_titulo.jpg`,
  `06_ajustes_ptbr.jpg`, `07_hold_agarrar.jpg`, `08_hold_soco.jpg`, `09_hold_iniciar.jpg`,
  `10_hold_mover.jpg`, `11_hold_macro_soco_forte.jpg`, `12_hold_dpad_direita.jpg`,
  `13_thx_hud_blocknight.jpg`.
- **APK**: `apk/DefJam2-PTBR-v1.5-blocknight.apk`, SHA-256
  `3cfba9c07da4d1500896d750ceb6ac52b2773f51c05458b254594e7a752fd201` em
  `apk/DefJam2-PTBR-v1.5-blocknight.apk.sha256`; o APK base v1.4 saiu de `apk/`.

### Vitrine no GitHub, demo e publicação (2026-12-22)

- **Demo em GIF** (`docs/demo.gif`, 960×432, 7,75 s, 12 fps): gravação real no moto g47 5G
  (`screenrecord` + toques ADB) — no título, SOCO, AGARRAR, stick MOVER e macros; INICIAR
  entra no jogo e chega ao menu principal. Substitui o nosso `screenrecord`/`ffmpeg` palette.
- **Capturas refeitas e novas** (2400×1080, `docs/screenshots/`): 07–12 refeitas **no título**
  com o botão aceso (antes tinham pego diálogos de Autosave/Hard Disk do jogo), 13 agora é o
  **THX real** (antes era a tela de licenças) e 14–16 são novas: CHUTE, stick CÂMERA e CORRER.
- **Site GitHub Pages** (`docs/index.html`): página estática no tema Block Night — hero com
  banner e botões de download, demo, cards de destaques, galeria de 16 capturas, passos de
  instalação, dados/hashes, QA, stack, FAQ e rodapé; responsivo, sem dependências externas,
  animações CSS com `prefers-reduced-motion`, botão de copiar SHA-256. Publicado em
  <https://keduzbyte.github.io/defjam2-ptbr-android/> (Pages a partir de `main` / `/docs`).
- **Guia sem PC** (`docs/INSTALAR-SEM-PC.md`): download do APK, instalação com Play Protect,
  extração com ZArchiver, pasta `DefJam` ou importador **Import game** do app, permissões,
  primeiro start e tabela de problemas comuns; hashes do ISO e do `default.xbe`.
- **Card social** `docs/social-preview.png` (1280×640) e ícone `docs/icon.png` (432×432).
- **Templates de issue** (`.github/ISSUE_TEMPLATE/`): `bug_report.yml` (aparelho, Android,
  GPU, versão, dump, passos, log) e `funcionou.yml` ("funcionou no meu aparelho" com
  checklist de compatibilidade); `config.yml` com links para Discussões, guia e site.
- **Publicação**: repositório público `keduzbyte/defjam2-ptbr-android` (push de `main` e da
  tag `v1.5-blocknight`), tópicos, descrição, Discussões habilitadas, site no campo
  *website*; release **v1.5-blocknight** com o APK, o `.sha256`, o banner e o GIF anexados.

## [1.4-base] — 2026-12-22

Base: **PotatoRecomp/DefJam-FFNY-Android v1.4** (`com.datfooldive.defjam`, GPL-3.0).

### Adicionado

- Importação da base v1.4 no repositório do projeto, com `build.sh`, Gradle e
  `config/game.toml`.
- Build Linux reproduzido para o moto g47 5G (Android 16, Mali-G57 MC2): `xbe_recomp`
  (19.315 funções, 740.683 instruções) → `generated/game` (~117 MB) → APK release
  debug-assinado `apk/DefJam2-Android-v1.4-base-linux.apk`.
- Validação do fluxo no g47: THX → intro → título a 59–60 fps; atração a 31 fps; dump USA
  `/sdcard/DefJam/defjam_ffny_usa.iso` reconhecido pelo SHA-1.
- `README-PROJETO.md` inicial e capturas do build base em `docs/screenshots/`
  (`01_titulo_hud.jpg`, `02_ajustes_base.jpg`, `03_intro_com_hud.jpg`, `04_atracao.jpg`).

[1.5-blocknight]: https://github.com/keduzbyte/defjam2-ptbr-android/releases/tag/v1.5-blocknight
