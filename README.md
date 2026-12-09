# GZI TOOLS (Open Source Edition)

Utilitário open source em Kotlin para Android voltado a ajuste gráfico, downscale via `cmd game`, taxa de atualização, resolução/DPI, sensibilidade, mira flutuante e monitoramento de FPS/CPU/RAM em tempo real via **Root (`su`)** ou **Shizuku**.

## Funcionalidades

- **Biblioteca de Jogos**: adicione e gerencie jogos instalados com busca rápida, status dos ajustes ativos por jogo e lançamento direto.
- **Filtro de Textura (Android 15+)**: ajustes via ANGLE (`forceNearestFiltering`, `forceNearestMipFiltering`, `forceTextureLodOffset`) com presets (`Suave`, `8-Bit`, `Bloco`, `Mosaico`, `Normal`) e preview interativo antes/depois.
- **Downscale & `cmd game` (Android 11+)**:
  - Escala de renderização livre de **30% a 100%** por jogo (slider de 1% em 1%, botões `-` / `+` e atalhos rápidos).
  - Seleção de modo nativo do GameManager (`Personalizado`, `Padrão`, `Desempenho` e `Bateria`).
  - Trava de FPS (`Máx Tela`, `Sem Trava`, `60`, `90`, `120`), `--loading-boost` e `--use-angle` opcionais, com fallback `am compat` e botão `Resetar`.
- **Toque & Sensibilidade**: ajuste fino da velocidade do ponteiro (`pointer_speed`) nos eixos X/Y com restauração automática para o valor original.
- **Painel Flutuante em Jogo (`OverlayService`)**:
  - Interface sólida chanfrada na paleta verde original (`#39FF88`), sem blur e com ícones vetoriais em Canvas (zero emojis).
  - Alça lateral posicionável na borda esquerda ou direita.
  - Gauge de **FPS em tempo real** (`SurfaceFlinger --latency` com fallback para `SurfaceView` e `BlastBufferQueue`), **CPU %** (`/proc/stat`), **RAM livre** e **Temperatura da Bateria**.
  - Tile compacto **CLEAN / RAM** para liberar processos em segundo plano e cache com um toque.
  - **Mini HUD Compacto** opcional (com chave liga/desliga na Arena e nos ajustes) exibindo FPS, temperatura e RAM no topo da tela.
  - Seletor de taxa de atualização (`60 / 90 / 120 / 144 Hz`).
  - Controle de **Áudio** (mídia) e **Brilho** (manual ou automático).
  - **Mira Flutuante (Crosshair)**: 8 estilos vetoriais + miras PNG (`assets/crosshair/` ou `Android/data/com.gzitools/files/crosshair`), controle de tamanho, opacidade, deslocamento fino X/Y e cor (aplicada tanto em vetores quanto em PNGs).
  - **Resolução & DPI**: presets rápidos (`75%`, `85%`, `RESET`) e campos manuais com proteção contra inversão de orientação e restauração.
  - **Auto-reversão de segurança**: restaura alterações automaticamente após 5 minutos fora do jogo (configurável).

## Requisitos

- Android 8.0+ (`minSdk 26`, `targetSdk 34`); `cmd game` e downscale a partir do Android 11+ e Filtro de Textura ANGLE completo no Android 15+.
- Acesso **Root (`su`)** ou **[Shizuku](https://shizuku.rikka.app/)** instalado e ativo (ADB sem fio ou root).
- Permissões de sobreposição (`SYSTEM_ALERT_WINDOW`) e escrita de configurações (`WRITE_SETTINGS`).

## Compilação

### Via GitHub Actions (recomendado)
O repositório inclui `.github/workflows/build.yml` para compilar automaticamente `app-release.apk` e `app-debug.apk` a cada push na branch `main`.

### Via Android Studio / Gradle
Abra a pasta raiz do projeto no Android Studio e execute `./gradlew assembleRelease` (ou `assembleDebug`).

### Via linha de comando (Termux / Linux com `aapt2`, `kotlinc`, `d8`, `apksigner`)
Veja o script `build_apk.sh` na raiz do repositório.

## Licença

Distribuído sob a licença **MIT**. Veja [LICENSE](LICENSE).
