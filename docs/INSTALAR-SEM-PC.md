# 📱 Instalar o Def Jam 2 PT-BR sem PC — guia só pelo celular

Passo a passo para instalar e jogar usando **apenas o celular** (Android 10 ou mais novo,
arm64, Vulkan 1.1+). O APK **não traz o jogo**: você precisa da sua cópia do dump Xbox USA
em `.iso`.

> Já tem o APK instalado e a ISO na pasta `DefJam`? Pule para o
> [Passo 4 — Primeiro start](#passo-4--primeiro-start).

## Antes de começar

- Celular **Android 10+**, **arm64-v8a** e driver **Vulkan 1.1+** (o moto g47 5G é o aparelho
  de teste oficial deste build).
- **Espaço livre:** ~3,3 GB se a ISO já estiver no aparelho; ~8–10 GB se você ainda vai baixar
  e extrair o arquivo compactado (`.7z`/`.zip`/`.rar`).
- **Wi-Fi** recomendado — o dump tem ~3 GB.
- Um gerenciador de arquivos com suporte a `.7z` (recomendado: **ZArchiver**, grátis na Play
  Store; o "Arquivos" do Android basta se a ISO já estiver pronta).

---

## Passo 1 — Baixar o APK

1. Abra no navegador do celular:
   - **Página da release:** <https://github.com/keduzbyte/defjam2-ptbr-android/releases/latest>
   - **Link direto do APK:** <https://github.com/keduzbyte/defjam2-ptbr-android/releases/latest/download/DefJam2-PTBR-v1.5-blocknight.apk>
2. Toque em **`DefJam2-PTBR-v1.5-blocknight.apk`** (25,6 MB) e confirme o download. O arquivo
   vai para **Downloads**.
3. (Opcional) Confira o **SHA-256** com qualquer app de hash:
   `3cfba9c07da4d1500896d750ceb6ac52b2773f51c05458b254594e7a752fd201`.

---

## Passo 2 — Instalar o APK

1. Abra o gerenciador de arquivos → **Downloads** → toque em
   `DefJam2-PTBR-v1.5-blocknight.apk`.
2. O Android vai pedir para **permitir instalar apps desconhecidos** para o app que abriu o
   arquivo (Arquivos/Chrome): ative a chave e volte.
3. O **Play Protect** pode avisar que o app não foi verificado (o APK é **debug-assinado**,
   como no port base). Toque em **Mais detalhes** → **Instalar mesmo assim**.
4. Toque em **Instalar** → **Abrir**.

> Já tem o "Def Jam Android" do upstream instalado? Desinstale antes: a assinatura é
> diferente. Atualizações futuras deste projeto (`install -r` por cima) preservam o save e o
> `settings.toml`.

---

## Passo 3 — Colocar a ISO do jogo (sem PC)

O app lê **qualquer arquivo `.iso`** de Xbox na pasta **`DefJam`** do armazenamento interno
(`/storage/emulated/0/DefJam/`) — ou no topo do cartão SD. Há dois caminhos:

### Caminho A — a ISO já está no celular (mais rápido)

1. Abra o gerenciador de arquivos (Arquivos do Android ou ZArchiver) e ache a ISO
   `Def Jam - Fight for NY (USA).xiso.iso` (3.023.831.040 bytes ≈ 2,81 GiB).
   - Se ela estiver **compactada** (`.7z`, `.zip`, `.rar`), extraia primeiro com o ZArchiver:
     toque no arquivo → **Extrair para…** → escolha uma pasta e aguarde. O que você quer é o
     arquivo interno terminado em **`.iso`**.
2. Crie a pasta **`DefJam`** na memória interna: no gerenciador de arquivos, menu
   **Novo → Pasta** (ou `+`), nome `DefJam`, local: armazenamento interno
   (`/storage/emulated/0/`).
3. **Mova** (ou copie) a ISO para dentro de `DefJam`. O nome pode ser qualquer coisa
   terminando em `.iso`; o recomendado é **`defjam_ffny_usa.iso`**. Caminho final:
   `/storage/emulated/0/DefJam/defjam_ffny_usa.iso`.
   - Se o gerenciador tiver "Mover para…", o app não precisa duplicar 3 GB.
4. (Alternativa avançada) Quem tem a árvore extraída (`default.xbe` + pastas `assets/`,
   `audio/`, `fonts/`, `motion/`, `movies/`, `screens/`…) pode colocar tudo dentro de
   `/storage/emulated/0/DefJam/` no lugar da ISO.

### Caminho B — o próprio app copia a ISO para você

O app tem um **importador embutido**: ele abre o seletor de arquivos do Android e copia a ISO
escolhida para a pasta `DefJam`, validando antes que é uma imagem de Xbox.

1. Abra o **Def Jam 2 PT-BR**. Na primeira vez aparece o aviso **"Storage access"**
   (em inglês, herdado do port base): toque em **Allow access** → na tela do sistema ative
   **"Permitir acesso para gerenciar todos os arquivos"** (`Allow access to manage all
   files`) para o **Def Jam 2 PT-BR** → volte ao app.
2. Se aparecer **"Game files"** (ainda não há jogo na pasta), toque em **Import game**. O
   seletor de arquivos do Android abre.
3. Vá até a sua ISO (por exemplo em **Downloads**), garantindo que o nome **termina em
   `.iso`**, e toque nela.
   - Arquivo compactado (`.7z`/`.zip`/`.rar`) **não** é aceito: extraia antes com o ZArchiver.
   - Nome sem `.iso`? Renomeie antes de escolher.
4. O app mostra **"Importing …"** com barra de progresso e copia a ISO para
   `/storage/emulated/0/DefJam/` (precisa de espaço livre igual ao tamanho da ISO + 64 MB).
   Não feche o app: ao terminar, o jogo começa sozinho.

> Recusou o acesso a todos os arquivos? O importador ainda funciona: ele copia a ISO para a
> pasta privada do app (não visível no gerenciador de arquivos e sem acesso pelo Caminho A).
> Para usar a ISO colocada manualmente, conceda o acesso em **Configurações do Android → Apps
> → Def Jam 2 PT-BR → Permissões → Arquivos e mídia / Acesso a todos os arquivos**.

---

## Passo 4 — Primeiro start

1. O jogo abre em **THX → intro → título "Press START"** (com o HUD **Block Night** por
   cima).
2. No título, **segure o botão INICIAR** por ~0,45–0,65 s (toque longo leve). Um toque curto
   de ~0,1 s não é lido pelo jogo no título — é assim no jogo original.
3. Controles na tela:
   - **Stick esquerdo (MOVER)** — arraste para andar.
   - **Stick direito (CÂMERA)** — arraste para girar a câmera (Ajustes → Controles → Stick
     direito: FLUTUANTE, FIXO ou DESLIZAR).
   - **AGARRAR / CORRER / CHUTE / SOCO** — ações do losango.
   - **PESADO / DEFENDER / ALVO**, **D-pad**, **INICIAR / VOLTAR** e os **macros**
     SOCO FORTE / CHUTE FORTE / AGARRAR FORTE.
   - **Engrenagem (⚙)** — abre os **Ajustes** em PT-BR (opacidade dos botões, stick direito,
     FPS, resolução, cheats etc.).
4. O progresso é salvo na pasta `DefJam` (pasta `hdd`), ao lado dos arquivos do jogo:
   **desinstalar o app não apaga o save**.

---

## Problemas comuns

| O que aparece | O que fazer |
|---|---|
| Diálogos em inglês **"Storage access"** / **"Game files"** | São do port base. Toque em **Allow access** (e ative "Permitir acesso para gerenciar todos os arquivos") ou **Import game**. Se o diálogo sumiu, feche o app pelos Recentes e abra de novo. |
| Permissão negada por engano | Configurações do Android → Apps → **Def Jam 2 PT-BR** → Permissões → ative **Arquivos e mídia** / **Acesso a todos os arquivos** (o nome varia conforme o fabricante). |
| **"Not enough space"** / **"The image needs X GB and the phone has Y GB free"** | Libere espaço: a cópia no importador precisa do tamanho da ISO + 64 MB. |
| **"… is not an Xbox disc image"** | O arquivo escolhido não é a ISO de Xbox correta (ou é um compactado renomeado). Use o dump USA de 3.023.831.040 bytes ou extraia o `.7z` primeiro. |
| O jogo não acha os arquivos | Confirme que existe um arquivo **`.iso`** dentro de `/storage/emulated/0/DefJam/` (ou `default.xbe` + pastas). Reabra o app. |
| Tela preta ou fecha sozinho | Verifique se o aparelho tem Vulkan 1.1+ e driver atualizado (Android 16 no moto g47 5G é o aparelho validado). O erro fica em `defjam.log` na pasta `DefJam`. |
| Toque no título não avança | Segure **INICIAR** por ~0,45–0,65 s; toque curto não conta no título. |
| Quero o layout/ajustes de volta ao padrão | Ajustes → **PADRÕES** (rodapé) ou Ajustes → Controles → **Mover controles** → **PADRÃO**. |

---

## Conferir a ISO (opcional, mas recomendado)

| Arquivo | Tamanho | SHA-1 |
|---|---|---|
| `Def Jam - Fight for NY (USA).xiso.iso` | 3.023.831.040 bytes (2,81 GiB) | `213529352df683119876075c5eec76e21c83a873` |
| `default.xbe` (dentro do dump) | 3.284.992 bytes | `4352dc8438bce03e792fab51e5cbf24ef492f770` |

Qualquer app de hash de arquivos (ex.: *Hash Checker*) calcula o SHA-1 no celular — em 3 GB
pode levar alguns minutos. O app confere o `default.xbe` internamente pelo SHA-1
`4352dc84…`; outro dump (região diferente ou modificado) não é aceito.

---

Voltar para a [vitrine do projeto](../README.md) · [Site do projeto](https://keduzbyte.github.io/defjam2-ptbr-android/)
· [Release v1.5-blocknight](https://github.com/keduzbyte/defjam2-ptbr-android/releases/latest)
