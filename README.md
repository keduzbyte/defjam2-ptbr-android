# Def Jam: Fight for NY — Android nativo (PT-BR) · HUD Block Night

![Def Jam 2 PT-BR — Android nativo · HUD Block Night · 60 fps](docs/banner.png)

<p align="center">
  <img alt="Versão" src="https://img.shields.io/badge/vers%C3%A3o-1.5%20%C2%B7%20Block%20Night-c8e04a?style=flat-square">
  <img alt="Android" src="https://img.shields.io/badge/Android-10%2B%20%C2%B7%20arm64--v8-3ddc84?style=flat-square&logo=android&logoColor=white">
  <img alt="GPU" src="https://img.shields.io/badge/Vulkan-1.1%20%E2%9C%93%20Mali--G57-7aa2ff?style=flat-square">
  <img alt="HUD" src="https://img.shields.io/badge/HUD-Block%20Night%20%C2%B7%20anima%20a%20cada%20toque-f2c14e?style=flat-square">
  <img alt="PT-BR" src="https://img.shields.io/badge/PT--BR-painel%20%2B%20HUD-009c3b?style=flat-square">
  <img alt="APK" src="https://img.shields.io/badge/APK-25%2C6%20MB%20%C2%B7%20sem%20emulador-ff9f43?style=flat-square">
  <img alt="QA" src="https://img.shields.io/badge/QA%20no%20g47-41%20PASS%20%C2%B7%200%20FAIL-3ddc84?style=flat-square">
  <img alt="Licença" src="https://img.shields.io/badge/licen%C3%A7a-GPL--3.0-blue?style=flat-square">
  <img alt="Base" src="https://img.shields.io/badge/base-PotatoRecomp%20v1.4-8fe3ff?style=flat-square">
</p>

> ### ⬇️ Baixar agora
> **[`apk/DefJam2-PTBR-v1.5-blocknight.apk`](apk/DefJam2-PTBR-v1.5-blocknight.apk)** · 25,6 MB · arm64 · Android 10+
> · versão **1.5-blocknight** (code 2) · `com.datfooldive.defjam`
> · SHA-256 em [`apk/DefJam2-PTBR-v1.5-blocknight.apk.sha256`](apk/DefJam2-PTBR-v1.5-blocknight.apk.sha256)
> (`3cfba9c07da4d1500896d750ceb6ac52b2773f51c05458b254594e7a752fd201`)
>
> Validado no **moto g47 5G** (Dimensity 6100+, Mali-G57 MC2, 2400×1080, Android 16): boot
> 3,5 s, HUD Block Night nos 21 alvos (animações em todos), Ajustes PT-BR abrindo/fechando,
> **41 PASS · 0 FAIL** na bateria automatizada (`/tmp/opencode/defjam_qa.py`); sem crash,
> FATAL ou erro da tag `defjam` no logcat.

**Def Jam: Fight for NY** (Xbox, USA 2004 — EA / AKI) rodando **nativo no Android, sem
emulador**: o `default.xbe` é recompilado estaticamente para C++ e compilado para **arm64**;
desenho em **Vulkan 1.1+**, janela/entrada/áudio em **SDL3**, em cima do port livre
[`PotatoRecomp/DefJam-FFNY-Android`](https://github.com/PotatoRecomp/DefJam-FFNY-Android)
v1.4 (GPL-3.0). Este projeto adiciona por cima:

- 🌃 **HUD "Block Night"** — todos os controles de toque redesenhados em tempo real: discos
  de **vidro escuro** (`#0A141E`) com **um acento por ação** (AGARRAR menta, CORRER violeta,
  CHUTE gelo, SOCO âmbar, PESADO fogo, DEFENDER ciano, ALVO branco-gelo, INICIAR ouro,
  VOLTAR aço…), aro duplo, 3 arcos girando, ticks, ícones brancos com contorno e rótulos em
  **PT-BR** — **zero letras A/B/X/Y/LB/RB do Xbox** na tela;
- ✨ **Animação a cada toque** — mola de pressão com quique, pop do ícone, halo, **ripple com
  6 faíscas** saindo do dedo e arcos que aceleram quando o botão é segurado;
- 🕹️ **Controles completos** — sticks esquerdo (mover) e direito (câmera fixa, flutuante ou
  deslizar), D-pad de 4 setas, AGARRAR/CORRER/CHUTE/SOCO, PESADO/DEFENDER/ALVO,
  INICIAR/VOLTAR, engrenagem de ajustes e 3 **macros** (SOCO/CHUTE/AGARRAR FORTE);
- ⚡ **Toque otimizado** — **20 % mais área de toque** que o desenho, entrega sem buffering
  (`requestUnbufferedDispatch`) e **redraw só enquanto algo anima**;
- 🇧🇷 **Ajustes em PT-BR com visual escuro nativo** — painel de ajustes e editor de layout
  no tema escuro próprio **Block Night** (vidro obsidiana, cantos arredondados, acentos
  ouro/gelo), com abas **GRÁFICOS**, **DESEMPENHO**, **TELA**, **CONTROLES** e **EXTRAS**;
- 📱 **Visual oficial Android** — nome **Def Jam 2 PT-BR**, ícone novo do app, contador de FPS
  **desligado por padrão**, tela sempre ligada durante o jogo e compilação nativa otimizada
  (Release com `-O3`/`NDEBUG`) nos dois tipos de build;
- 🧩 **Base sólida** — recompilação estática do Xbox (Vulkan 1.1, render passes; Vulkan
  moderno quando o driver oferece), layout do port original preservado, dump USA conferido
  por SHA-1 e build Linux reproduzível (NDK 30, `compileSdk 36`, CMake 3.22.1).

---

## 🎬 Sobre o projeto

| | |
|---|---|
| **Jogo** | Def Jam: Fight for NY (Xbox, USA — title id `0x45410049`, 2004, EA / AKI) |
| **Port base** | [PotatoRecomp/DefJam-FFNY-Android](https://github.com/PotatoRecomp/DefJam-FFNY-Android) v1.4 (GPL-3.0) |
| **Recompilador** | [XboxXBE-Recomp](https://github.com/TGP482/XboxXBE-Recomp) (TGP482): `default.xbe` x86 → C++ estático |
| **Aparelho / runtime** | Android 10+ (API 29), **arm64-v8a**, driver **Vulkan 1.1+**; janela/entrada/áudio SDL3; sem emulador |
| **Pacote / nome** | `com.datfooldive.defjam` · **Def Jam 2 PT-BR** · `minSdk 29` · `targetSdk 36` (`compileSdk 36`) |
| **Toolchain Linux** | NDK `30.0.16138531`, CMake `3.22.1`, AGP 8.10.1 / Gradle 8.11.1, JDK 17+ |
| **Dump exigido** | Xbox **USA** (`default.xbe` com SHA-1 `4352dc8438bce03e792fab51e5cbf24ef492f770`) |

O APK **não** inclui nenhum arquivo do jogo: você precisa da sua cópia legal do disco Xbox
USA (ISO ou `default.xbe` + pastas). O app procura o jogo em `/storage/emulated/0/DefJam`
(ou na raiz do cartão SD) e começa a rodar assim que o encontra.

---

## 🌃 HUD Block Night

Documento completo (paleta, anatomia, animações, tabela de todos os controles, layout,
editor, sticks, macros e integração): **[`docs/HUD-BLOCK.md`](docs/HUD-BLOCK.md)**.

Resumo da linguagem visual:

- **Vidro + aço + cor por ação**: cada controle é um pequeno instrumento — vidro
  `rgba(10, 20, 30, ~0,9)` com brilho no topo, aro de sombra preto, aro de acento duplo, três
  arcos de 44° girando a cada 120°, ticks nos sticks (24, com marco a cada 6) e ícone branco
  com contorno escuro.
- **Ícones próprios** (`hud_*.png` 512×512, gerados por [`tools/hud_icons.py`](tools/hud_icons.py)
  a partir de formas vetoriais): luva (SOCO), tênis (CHUTE), mão (AGARRAR), chevron duplo
  (CORRER), escudo (DEFENDER), raio (PESADO e selo dos macros), mira (ALVO), play (INICIAR),
  seta (VOLTAR), engrenagem (AJUSTES).
- **Rótulos PT-BR**: `AGARRAR`, `CORRER`, `CHUTE`, `SOCO`, `PESADO`, `DEFENDER`, `ALVO`,
  `INICIAR`, `VOLTAR`, `SOCO FORTE`, `CHUTE FORTE`, `AGARRAR FORTE` — nada de letras do
  controle Xbox no HUD.
- **Movimento**: a cada toque, mola de pressão (o disco encolhe e o aro acende), pop do
  ícone, halo e ripple de 430 ms com anel + 6 faíscas na cor do controle; segurando, os arcos
  e ticks aceleram (`1,2 → 3,8 rad/s`). Parado, a view não redesenha.

### Mapa rápido de controles

| Controle na tela | Rótulo | Ação no jogo | Acento |
|---|---|---|---|
| `AGARRAR` | AGARRAR | agarrar (A) | menta `#8BE6A8` |
| `CORRER` | CORRER | correr (B) | violeta `#B69CFF` |
| `CHUTE` | CHUTE | chute (X) | gelo `#7FD7FF` |
| `SOCO` | SOCO | soco (Y) | âmbar `#FFB347` |
| `PESADO` | PESADO | modificador de golpe forte (LT) | fogo `#FF8A4C` |
| `DEFENDER` | DEFENDER | defender / bloquear (RT) | ciano `#6FE3E1` |
| `ALVO` | ALVO | alvo (White) | branco-gelo `#EAF7FF` |
| `INICIAR` | INICIAR | iniciar / pausar (START) | ouro `#F2C14E` |
| `VOLTAR` | VOLTAR | voltar (BACK) | aço `#DCE6F2` |
| D-pad (4 setas) | — | direcional | aço `#DCE6F2` |
| Stick esquerdo | — | mover | aço `#DCE6F2` |
| Stick direito | — | câmera (fixo, flutuante ou deslizar) | gelo `#7FD7FF` |
| Engrenagem | — | abre os ajustes | aço `#DCE6F2` |
| `SOCO FORTE` | SOCO FORTE | macro `LT + Y` (230 ms) | laranja `#FF9E3D` |
| `CHUTE FORTE` | CHUTE FORTE | macro `LT + X` (230 ms) | azul-claro `#6FC4FF` |
| `AGARRAR FORTE` | AGARRAR FORTE | macro `LT + A` (230 ms) | menta-claro `#7FE8BC` |

L3, R3 e Black continuam no arquivo de layout (compatibilidade), mas não são desenhados nem
respondem a toque neste HUD.

---

## 📸 Capturas

### Build base — HUD anterior (`ctl_*.png`)

As quatro capturas abaixo são do **build base** (Linux, moto g47 5G, 2400×1080): mostram o
HUD anterior, com letras de botão do Xbox e o painel de ajustes em inglês. Servem de
referência do antes.

| | |
|---|---|
| ![Título do jogo com o HUD base: 59 FPS, botões com letras A/B/X/Y/LT/RT e macros LT+Y/LT+X/LT+A](docs/screenshots/01_titulo_hud.jpg) **Título — HUD base (59 FPS)** | ![Painel de ajustes do build base em inglês, estilo ImGui, resolução 65% (1560x702)](docs/screenshots/02_ajustes_base.jpg) **Ajustes do build base (inglês, 65%)** |
| ![Intro do jogo com o HUD base por cima](docs/screenshots/03_intro_com_hud.jpg) **Intro com o HUD base** | ![Atração no jogo com o HUD base, 31 FPS](docs/screenshots/04_atracao.jpg) **Atração — HUD base (31 FPS)** |

### Capturas do build novo — HUD Block Night

Capturas do build **v1.5-blocknight** no moto g47 5G (2400×1080), feitas na bateria de QA:

| | |
|---|---|
| ![Título do jogo com o HUD Block Night: botões de vidro com ações em PT-BR e sem contador de FPS](docs/screenshots/05_hud_blocknight_titulo.jpg) **Título — HUD Block Night, sem FPS no canto** | ![Ajustes em PT-BR no tema escuro obsidiana/ouro](docs/screenshots/06_ajustes_ptbr.jpg) **Ajustes — PT-BR, tema escuro nativo** |
| ![AGARRAR segurado: halo verde, anel e ícone ampliado](docs/screenshots/07_hold_agarrar.jpg) **AGARRAR segurado — halo + ripple + pop** | ![SOCO segurado: halo âmbar sobre os personagens](docs/screenshots/08_hold_soco.jpg) **SOCO segurado — âmbar aceso** |
| ![INICIAR segurado no título, botão dourado aceso](docs/screenshots/09_hold_iniciar.jpg) **INICIAR segurado — começa o jogo** | ![Stick esquerdo arrastado: knob deslocado com halo e feixe](docs/screenshots/10_hold_mover.jpg) **Stick MOVER arrastado** |
| ![Macro SOCO FORTE pressionado com selo de raio](docs/screenshots/11_hold_macro_soco_forte.jpg) **Macro SOCO FORTE** | ![Seta direita do D-pad pressionada](docs/screenshots/12_hold_dpad_direita.jpg) **D-pad — seta direita** |

Também: [`13_thx_hud_blocknight.jpg`](docs/screenshots/13_thx_hud_blocknight.jpg) (THX com o
HUD novo), e as sete demais capturas de pressão em `docs/screenshots/` (fonte das capturas:
`/tmp/opencode/defjam_qa/hold_*.png`).

---

## ⚙️ Ajustes

A engrenagem no topo central abre o **painel de ajustes** (`SettingsDialog.java`), desenhado
pelo app sobre o jogo (que continua rodando atrás), no **tema escuro nativo "Block Night"**
(`Theme.java`) compartilhado com o editor de layout: vidro obsidiana `#0B131C`, cantos
arredondados de 7 dp, borda fina, acentos ouro `#F2C14E` e gelo `#7FD7FF`, chips, sliders e
switches desenhados pelo app. Título **Ajustes — Def Jam 2 PT-BR**, textos e abas em
**PT-BR**, sem widgets claros do sistema; o painel ocupa até 90 % da altura da tela, tem
66 % da largura (máx. 680 dp) e rola entre as abas e o rodapé. Os valores são aplicados na
hora e gravados em `settings.toml` (na pasta privada do app); os sliders só gravam ao soltar
o dedo. O rodapé diz **As mudanças são salvas na hora** e traz **VOLTAR** e **PADRÕES**.

| Aba | O que tem |
|---|---|
| **GRÁFICOS** | **RESOLUÇÃO** de render (20–200 %), anti-aliasing (DESLIGADO / SMAA / MSAA 2X / MSAA 4X), **FILTRO ANISOTRÓPICO** (PADRÃO DO JOGO, 2X–16X), **FILTRO DE TELA** (DESLIGADO, NÍTIDO, VÍVIDO, SCANLINES, CRT, HDR) e **DESATIVAR FILTRO DE ARENA** |
| **DESEMPENHO** | **TAXA DE QUADROS** (AUTO ou 30 FPS), **VSYNC (SEM RASGAR)** e **PULAR QUADROS** (frame skip: pula quadros quando o desenho atrasa, mantendo a velocidade do jogo) |
| **TELA** | **BRILHO** (50–200 %), **PROPORÇÃO DA TELA** (ORIGINAL 4:3 com barras ou TELA CHEIA widescreen Hor+), **CONTADOR DE FPS (desligado por padrão)** e **SAÍDA HDR** (quando a tela suporta) |
| **CONTROLES** | **OPACIDADE DOS BOTÕES** (20–100 %), **STICK DIREITO** (FLUTUANTE, FIXO ou DESLIZAR), **SENSIBILIDADE DA CÂMERA** (50–300 %) e **MOVER CONTROLES** (abre o editor) |
| **EXTRAS** | **DESBLOQUEAR TUDO**, **DESBLOQUEAR ITENS**, **PONTOS DE DESENVOLVIMENTO INFINITOS**, **DINHEIRO INFINITO** e **DEFESA PERFEITA** — mantidos pelo port e salvos nas configurações |

Configurações fixas do build: nome **Def Jam 2 PT-BR**, pacote `com.datfooldive.defjam`,
`minSdk 29` (Android 10), `targetSdk 36`, `compileSdk 36`, NDK `30.0.16138531`, CMake
`3.22.1`.

### Editor de layout

**Ajustes → Controles → Mover controles**: o painel fecha, os controles ficam por cima do
jogo e uma barra aparece embaixo com a dica **TOQUE NUM CONTROLE PARA MOVER OU AJUSTAR**
(depois **NOME — TAMANHO**), slider de tamanho **50–150 %** (passo 5 %), **PADRÃO** e
**PRONTO**. Arraste qualquer controle para movê-lo (preso às bordas); o layout é gravado em
`[controls]` no `settings.toml` ao soltar. Layouts antigos (losango apertado, fileira do topo
em y=0,090, D-pad em 0,393) são migrados automaticamente para as posições novas.

---

## ⚡ Desempenho

O que já foi **medido no build base** no **moto g47 5G** (Android 16, 2400×1080,
Mali-G57 MC2, 20 threads):

- título **Def Jam FIGHT FOR NY — Press START** a **59–60 FPS** (log do port: Vulkan
  1.3.219; *widescreen* 1,6667, convidado 640×480, back buffer 2400×1080, áudio SDL3 48 kHz
  estéreo);
- intro/atração com a câmera da cidade a **31 FPS** (mesma cena do `04_atracao.jpg`);
- dump USA reconhecido por SHA-1 (`4352dc84…`) direto de
  `/sdcard/DefJam/defjam_ffny_usa.iso`.

O que este build novo faz pela fluidez e pela bateria:

- **Toque sem buffering** (`requestUnbufferedDispatch` no `ACTION_DOWN`) — o pressionar
  chega ao jogo no mesmo quadro, sem esperar o *batch* do Android.
- **Redraw só enquanto anima** — molas, pop e ripples rodam até assentar (≤ ~0,43 s); depois
  a view para de invalidar. Segurar um botão já assentado não redesenha nada.
- **Área de toque +20 %** (raios de acerto 1,2× para botões, 1,14× para setas, 1,25× para a
  engrenagem e 1,75× para os sticks) — menos toques perdidos, sem aumentar o tamanho visual.
- **Contador de FPS desligado por padrão** — sem texto sobreposto nem redesenho do contador
  no canto; pode ser religado na aba Tela.
- **Tela sempre ligada** durante o jogo (`FLAG_KEEP_SCREEN_ON` na janela; não segura a tela
  quando o app vai para segundo plano).
- **Compilação nativa otimizada nos dois tipos de build**: o Gradle passa
  `-DCMAKE_BUILD_TYPE=Release` (e o CMake usa Release por padrão), com `-O3
  -fomit-frame-pointer -fno-strict-aliasing -fsigned-char`, `NDEBUG`, fontes recompilados em
  `-O3`, `--gc-sections` no link e páginas de 16 KB — via NDK `30.0.16138531`, `compileSdk 36`
  e CMake `3.22.1`.

O build **v1.5-blocknight** foi validado no moto g47 5G (QA 41 PASS · 0 FAIL · 0 WARN, sem
FATAL/ANR/erro `defjam` no logcat); o contador foi conferido **desligado** no título. Uma
medição dedicada de FPS (título/atração) do build novo ainda não foi registrada.

---

## 🎮 Controles

| Toque | O que faz |
|---|---|
| **Stick esquerdo** | mover o lutador (normalizado até o raio do stick; mostra feixe e arco de direção) |
| **Stick direito — fixo** (padrão) | câmera: empurrão a partir do centro; alcance definido pela sensibilidade (100 % = 0,10 do lado menor; padrão 300 %) |
| **Stick direito — flutuante** | o poço de vidro nasce onde o dedo tocar e o centro acompanha o dedo além do alcance |
| **Stick direito — deslizar** | arrastar em qualquer ponto da metade direita gira a câmera; o movimento desacelera suavemente ao soltar |
| **AGARRAR / CORRER / CHUTE / SOCO** | ações do losango (A/B/X/Y do Xbox), com rótulo e ícone PT-BR |
| **PESADO** | modificador de golpe forte (LT): combine com SOCO/CHUTE/AGARRAR ou use os macros |
| **DEFENDER** | defender / bloquear (RT) |
| **ALVO** | alvo / mira (White) |
| **D-pad** | quatro setas de vidro com chevron; cada seta mantém a direção até soltar |
| **INICIAR / VOLTAR** | pausa/iniciar (START) e voltar (BACK) |
| **SOCO FORTE / CHUTE FORTE / AGARRAR FORTE** | macros de um toque: `LT + Y` / `LT + X` / `LT + A`, 230 ms cada; um toque durante outro macro é ignorado |
| **Engrenagem** | abre os ajustes; com um controle conectado, é o único botão que fica na tela |

Regras:

1. Um botão dispara ao tocar o dedo na área de acerto; soltar cancela a ação imediatamente
   (não há atraso nem "segurar para ativar").
2. Até 10 dedos ao mesmo tempo (dois sticks, botões e D-pad simultâneos).
3. Um controle conectado (gamepad SDL ou controle virtual de fabricante) esconde o HUD e
   assume o port; a engrenagem continua disponível para os ajustes.
4. Com a engrenagem, o painel de ajustes abre por cima do jogo; ao fechar, os controles
   voltam ao estado solto.

Detalhes de cada interação, animação e constante: [`docs/HUD-BLOCK.md`](docs/HUD-BLOCK.md).

---

## 📥 Dados do jogo (o APK não traz arquivos da EA)

Você precisa da sua cópia do **Def Jam: Fight for NY do Xbox USA** (title id
`0x45410049`):

- **ISO (XISO)** `Def Jam - Fight for NY (USA).xiso.iso` — 3.023.831.040 B
  (`Def Jam - Fight for NY (USA).iso`); copie como **`/sdcard/DefJam/defjam_ffny_usa.iso`**
  (ou qualquer `.iso` na pasta `DefJam`).
- **ou** a árvore extraída (`assets/`, `audio/`, `fonts/`, `motion/`, `movies/`, `screens/`,
  `default.xbe`, `fighter.xml`, `gamedata.xml`, `gconfig.xml`, `venue.xml`) com
  `default.xbe` ao lado das pastas — coloque tudo em `/storage/emulated/0/DefJam/`.
- **`default.xbe`**: 3.284.992 B, **SHA-1
  `4352dc8438bce03e792fab51e5cbf24ef492f770`** — o app confere esse hash e o mesmo dump foi
  usado na recompilação.

O app procura o jogo em `/storage/emulated/0/DefJam`, `/sdcard/DefJam`, na pasta `DefJam`
de cartões SD montados e na pasta privada do app
(`Android/data/com.datfooldive.defjam/files/assets`). Os saves (`hdd`) ficam na pasta do
jogo, ao lado dos arquivos, então desinstalar o app **não** apaga o progresso.
`settings.toml` fica na pasta privada do app. Erros e crashes vão para `defjam.log` na pasta
`DefJam`; no release, as linhas de erro também saem em `adb logcat -s defjam`.

---

## 📲 Como instalar

Requisitos: **Android 10 (API 29) ou mais novo**, **arm64-v8a** e driver **Vulkan 1.1+**.

1. Baixe o APK [`apk/DefJam2-PTBR-v1.5-blocknight.apk`](apk/DefJam2-PTBR-v1.5-blocknight.apk)
   e instale no celular. No aviso de segurança → **Baixar mesmo assim** → **Instalar**; se o
   Play Protect reclamar → **Mais detalhes** → **Instalar sem análise**.
2. Abra o app e permita **acesso a todos os arquivos** quando ele pedir (necessário para
   ler a pasta `DefJam`; no Android 10, a permissão de armazenamento).
3. Copie o seu dump para **`/storage/emulated/0/DefJam/defjam_ffny_usa.iso`** (ou os
   arquivos extraídos com `default.xbe` + pastas). O app cria a pasta e começa o jogo assim
   que encontra os arquivos.
4. O jogo abre no THX → intro → título **Press START**; segure o **INICIAR** por ~0,45 s
   para entrar (um toque curto de ~100 ms não é lido pelo jogo no título).

### Pelo PC via ADB

```sh
ADB=~/.local/opt/platform-tools/adb   # ou "adb" no PATH
SERIAL=SEU_SERIAL                       # adb devices

$ADB -s $SERIAL install -r apk/DefJam2-PTBR-v1.5-blocknight.apk
$ADB -s $SERIAL shell mkdir -p /sdcard/DefJam
$ADB -s $SERIAL push "Def Jam - Fight for NY (USA).xiso.iso" /sdcard/DefJam/defjam_ffny_usa.iso
$ADB -s $SERIAL shell am start -n com.datfooldive.defjam/.DefJamActivity
```

> `adb install` reclamando de verificação? Rode antes
> `adb shell settings put global verifier_verify_adb_installs 0` e depois
> `adb shell settings delete global verifier_verify_adb_installs`.

> O APK é **debug-assinado** (como o upstream). Se já tiver o "Def Jam Android" do
> upstream instalado com outra assinatura, desinstale antes. Atualizando por cima
> (`install -r`), o save em `/sdcard/DefJam` e o `settings.toml` são preservados; para ver os
> padrões novos (contador de FPS desligado etc.) toque em **PADRÕES** em Ajustes ou limpe os
> dados do app.

---

## 🔧 Compilar do fonte

Tudo roda em **Linux**. Requisitos: `clang`, `cmake`, `ninja`, `git`, **JDK 17+**, Android
SDK com **NDK `30.0.16138531`** e **CMake `3.22.1`** (`platforms;android-36`,
`build-tools;36.0.0`). O `local.properties` aponta o SDK (`build.sh` escreve a partir de
`ANDROID_HOME`, padrão `~/Android/Sdk`).

1. Coloque o `default.xbe` do seu dump em `assets/` (a ISO pode ficar ao lado).
2. Rode `./build.sh`. Se ainda não existir `generated/game`, ele compila o recompilador
   (`tools/host` → `out/host/xbe_recomp`), recompila o XBE a partir de `config/game.toml`
   (19.315 funções) e então roda o Gradle para gerar
   `app/build/outputs/apk/release/app-release.apk`.
3. Instale: `adb install -r app/build/outputs/apk/release/app-release.apk`.

```sh
# manualmente:
mkdir -p assets && cp /caminho/default.xbe assets/default.xbe
cmake -S tools/host -B out/host -G Ninja -DCMAKE_BUILD_TYPE=Release
cmake --build out/host
./out/host/xbe_recomp config/game.toml --xdk sdk/xdk      # → generated/game (~117 MB)
JAVA_HOME=~/.local/opt/jdk-21 ANDROID_HOME=~/.local/opt/android-sdk ./gradlew assembleRelease
```

`config/game.toml` é o do port Linux, com símbolos mapeados à mão — **mantenha, não
regenere**. Para regerar os ícones do HUD (requer `rsvg-convert`):

```sh
python3 tools/hud_icons.py     # app/src/main/res/drawable-nodpi/hud_*.png (512x512)
```

Build validado nesta máquina: `xbe_recomp` termina em segundos; Gradle
`BUILD SUCCESSFUL` em ~3 min na primeira vez (compila `libmain.so` com NDK 30). Detalhes de
ambiente, caminhos e decisões: [`README-PROJETO.md`](README-PROJETO.md).

---

## 🗂️ Estrutura

| Caminho | O que é |
|---|---|
| `app/` | módulo Android: `DefJamActivity`, `SettingsDialog`, `LayoutEditor`, `TouchControls`, `Theme`, `GameImporter`, `hud_*.png`, ícone adaptativo |
| `native/` | host Android: `main.cpp` (SDL/Vulkan/lifecycle), `vulkan.cpp` (backend Vulkan 1.1+), `touch.cpp` (toque, macros, layout), `settings_bridge.cpp` (JNI), `loose.cpp`, `game_files.cpp`, `system_info.cpp` |
| `src/` | código host do jogo compartilhado com o port Linux (opções, contador de FPS, input, cheats) |
| `sdk/` | runtime do XboxXBE-Recomp para Android |
| `config/game.toml` | entrada do recompilador (símbolos do XBE USA) |
| `tools/` | `hud_icons.py` (ícones do HUD), `app_icon.py` (ícone do app), `controls_art.py` (formas vetoriais), `host/` (recompilador para PC) |
| `docs/` | [`HUD-BLOCK.md`](docs/HUD-BLOCK.md), `screenshots/` (capturas) |
| `apk/` | APK final v1.5-blocknight + sha256 |
| `origem/` | ISO/dump local (ignorado pelo git) |
| `build.sh`, `gradlew`, `build.gradle`, `settings.gradle` | build Linux e Gradle (AGP 8.10.1 / Gradle 8.11.1) |

Documentos: [`README-PROJETO.md`](README-PROJETO.md) (estado técnico, base, build,
decisões), [`CHANGELOG.md`](CHANGELOG.md), [`docs/HUD-BLOCK.md`](docs/HUD-BLOCK.md),
[`LEIA-ME.txt`](LEIA-ME.txt).

---

## 🙏 Créditos e licença

- [PotatoRecomp/DefJam-FFNY-Android](https://github.com/PotatoRecomp/DefJam-FFNY-Android)
  v1.4 — base do port (GPL-3.0).
- [TGP482/XboxXBE-Recomp](https://github.com/TGP482/XboxXBE-Recomp) — recompilador e
  runtime SDK do Xbox.
- Host Android e renderizador Vulkan herdados da linhagem Black-Android, DW5-Android,
  Warriors-Android e PES5-Android.
- [SDL](https://github.com/libsdl-org/SDL) 3.4.16, [glslang](https://github.com/KhronosGroup/glslang) 16,
  [toml++](https://github.com/marzer/tomlplusplus) 3.4, [Dear ImGui](https://github.com/ocornut/imgui) 1.91,
  [VulkanMemoryAllocator](https://github.com/GPUOpen-LibrariesAndSDKs/VulkanMemoryAllocator).
- HUD "Block Night", ícones `hud_*.png`, ajustes em PT-BR e documentação: este projeto.

**Licença:** [GPL-3.0](LICENSE) (herdada do port base). *Def Jam: Fight for NY* é © 2004
Electronic Arts; desenvolvido por AKI Corporation. Este projeto não é afiliado nem
endossado pela Electronic Arts e não distribui arquivos do jogo.
