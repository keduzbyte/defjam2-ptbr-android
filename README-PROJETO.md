# Def Jam 2 (Fight for NY) — Android nativo (PT-BR) — projeto

Port do **Def Jam: Fight for NY** (Xbox, USA — title id `0x45410049`, 2004 EA/AKI) para
**Android arm64**, em cima do port livre **PotatoRecomp/DefJam-FFNY-Android v1.4** (GPL-3.0),
feito com o SDK **XboxXBE-Recomp** (TGP482): o `default.xbe` (x86) é recompilado estaticamente
para C++ e roda num host nativo **Vulkan + SDL3**. Sem emulador.

> **Estado (2026-12-22): base compilada do fonte no Linux e rodando no moto g47 5G.**
> Próximas etapas: HUD novo (animado a cada clique), PT-BR, otimização (PGO/afinagem) e
> repositório/release no padrão dos projetos anteriores.

## Base e dados

- **Base**: [PotatoRecomp/DefJam-FFNY-Android](https://github.com/PotatoRecomp/DefJam-FFNY-Android)
  v1.4 (GPL-3.0) — `app/` (Activity, GameImporter, LayoutEditor, SettingsDialog, Theme,
  TouchControls), `native/` (host SDL3 + render Vulkan + toque), `src/` (código host do jogo),
  `sdk/` (XboxXBE-Recomp com runtime Android), `config/game.toml` (símbolos do XBE USA),
  `tools/host/` (recompilador `xbe_recomp` para PC), `tools/controls_art.py` (arte dos
  controles em PNG), `build.sh` (Linux) e Gradle (AGP 8.10.1 / Gradle 8.11.1).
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

## Ferramentas instaladas (host Linux)

- SDK Android em `~/.local/opt/android-sdk`: `platforms;android-36`, `build-tools;36.0.0`,
  `cmake;3.22.1`, **`ndk;30.0.16138531`** (além do 28.2 já existente), `platform-tools`.
- JDK 21 (`~/.local/opt/jdk-21`), LLVM 23 (`~/DevCaches/llvm/LLVM-23.1.8-Linux-X64`),
  cmake/ninja do sistema, `extract-xiso` 2.7.1 em `~/defjam-build/extract-xiso/build`.
- Gradle baixou o wrapper 8.11.1 e as dependências (AGP 8.10.1, SDL3 `release-3.4.16`,
  glslang 16.0.0, toml++ 3.4.0, Dear ImGui 1.91.0, VMA) em `~/.gradle`.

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
- APK base: `apk/DefJam2-Android-v1.4-base-linux.apk` (24.541.025 B, debug-assinado,
  `com.datfooldive.defjam`, versionName 1.4 / code 1, minSdk 29, targetSdk 36).

## Validado no moto g47 5G (ZF525PBKDV — Android 16, 2400×1080, Mali-G57 MC2)

- Log (`adb logcat -s defjam`): `Game: default.xbe in /sdcard/DefJam/defjam_ffny_usa.iso,
  sha1 4352dc84…`; `GPU: Mali-G57 MC2 (Vulkan 1.3.219)`; `widescreen 1.6667, guest 640x480,
  back buffer 2400x1080`; `audio: SDL3 48000 Hz stereo`.
- Fluxo: THX → intro (filme) → título **Def Jam FIGHT FOR NY — Press START** a **59–60 fps**;
  o START do HUD responde (segurar ~0,45 s; o `input tap` de ~100 ms não é lido pelo jogo no
  título) e entra na atração (câmera da cidade, 31 fps).
- HUD base: `TouchControls.java` (View Android) desenhando PNGs `ctl_*.png` (normal/held):
  sticks, D-pad, A/B/X/Y com ações (mão/corrida/chute/soco), LT/RT, White/Black, L3/R3, START,
  BACK, engrenagem (ajustes) + macros **LB+Y / LT+X / LT+A**; `SettingsDialog` no estilo ImGui
  (abas Graphics / Performance / Display / Controls / Cheats) — resol. 65% (1560×702), AA off.
- Capturas: `docs/screenshots/01_titulo_hud.jpg`, `02_ajustes_base.jpg`, `03_intro_com_hud.jpg`,
  `04_atracao.jpg`.

## Próximos passos (o que faremos neste projeto)

1. **HUD próprio** (tema novo, desenhado/anima a cada clique — ripple + mola + pop do ícone,
   sem letras de botão do Xbox), seguindo o padrão do HUD SUMMIT/BLACK; arte gerada por script
   (substituir os `ctl_*.png` ou desenhar em Canvas/vector no `TouchControls`).
2. **PT-BR**: UI do app (SettingsDialog/Theme/TouchControls/DefJamActivity/GameImporter) em
   português; depois os textos do jogo (menus/cutscenes) — estudar `screens/screens.viv`,
   `fonts/fonts.viv` e o `cmfren.loc` (arquivo de tradução francesa que vem no disco) como
   referência de formato.
3. **Otimização no g47**: medir fps (contador do port), resolver gargalos de GPU (Vulkan no
   Mali-G57: sem BC, DXT na CPU), testar PGO no C++ recompilado, defaults de ajustes.
4. **Repositório bonito** no padrão anterior (`keduzbyte/defjam2-ptbr-android`): README com
   banner/badges/GIF, docs, patch/base, CI e release `v1.4-...` com APK + sha256.

## Alternativas de base (anotado)

- `contatg/Def-Jam-Android-Native-Port` v1.5-138-v17 (GPL-3.0, derivado do PC
  `vyanhursky/DefJamFFNY-recomp`): porta Android mais nova, com launcher, importador de ISO no
  aparelho, 30/60/120 fps, editor de controles e online (FFNY Online) — porém build
  PowerShell/Windows e árvore de 1.150 arquivos. Serve de referência para ideias (ex.:
  pacotes de idioma e legendas do PC).
- `vyanhursky/DefJamFFNY-recomp` (PC, 322★, ativo): suporta **language packs** (menus,
  legendas, fontes) e o `cmfren.loc` francês do disco — referência para a tradução PT-BR.
- Escolha atual: **PotatoRecomp** (leve, Linux, mesma linhagem XboxXBE-Recomp/Black-Android),
  já compilada e rodando no g47. Se preferir a base do contatg, dá para migrar antes do HUD.
