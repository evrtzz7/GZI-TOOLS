<p align="center">
  <img src="gzi_tools_banner_animado.svg" alt="GZI TOOLS" width="100%" />
</p>

<p align="center">
  <img src="app/src/main/res/drawable-nodpi/logo.png" width="128" alt="GZI TOOLS" />
</p>

<h1 align="center">GZI TOOLS</h1>

<p align="center">
  <strong>Ajustes gráficos por jogo, downscale, mira flutuante e HUD de FPS no Android.</strong><br />
  Leve, open source e compatível com Shizuku (Depuração Sem Fio) ou root.
</p>

<p align="center">
  <img src="https://img.shields.io/github/v/release/evrtzz7/GZI-TOOLS?style=flat-square&color=7C5CFF&label=release" alt="Release" />
  <img src="https://img.shields.io/github/downloads/evrtzz7/GZI-TOOLS/total?style=flat-square&color=22C55E&label=downloads" alt="Downloads" />
  <img src="https://img.shields.io/badge/Android-8.0%2B-3DDC84?style=flat-square&logo=android&logoColor=white" alt="Android 8.0+" />
  <img src="https://img.shields.io/badge/Shizuku%20%7C%20Root-suportado-2563EB?style=flat-square" alt="Shizuku ou Root" />
  <img src="https://img.shields.io/badge/licen%C3%A7a-MIT-64748B?style=flat-square" alt="Licença MIT" />
</p>

<p align="center">
  <a href="https://github.com/evrtzz7/GZI-TOOLS/releases/latest"><strong>Baixar APK mais recente</strong></a>
</p>

<p align="center">
  <a href="#instalação-rápida">Instalação</a> ·
  <a href="#funcionalidades">Funcionalidades</a> ·
  <a href="#compatibilidade">Compatibilidade</a> ·
  <a href="#segurança-e-limitações">Segurança</a> ·
  <a href="#compilação">Compilação</a> ·
  <a href="#licença">Licença</a>
</p>

> [!NOTE]
> Projeto independente e open source focado em controle prático por jogo. Não promete ganho universal de FPS: o resultado varia conforme o aparelho, a versão do Android, o jogo e as condições térmicas.

## Instalação rápida

1. Baixe e instale o APK pela página de [Releases](https://github.com/evrtzz7/GZI-TOOLS/releases/latest).
2. **Sem root:** instale o [Shizuku](https://shizuku.rikka.app/download/), ative pela **Depuração Sem Fio** e autorize o GZI TOOLS. **Com root:** o app detecta o acesso `su` automaticamente.
3. Conceda as permissões **Sobrepor a outros apps** (`SYSTEM_ALERT_WINDOW`) e **Modificar configurações do sistema** (`WRITE_SETTINGS`).
4. Adicione um jogo na biblioteca, abra os ajustes e ative apenas os recursos suportados pelo seu aparelho.

## Funcionalidades

<details open>
<summary><strong>Biblioteca e ajustes por jogo</strong></summary>

- **Biblioteca integrada:** busca jogos instalados por nome ou pacote, exibe ajustes ativos, abre/remove jogos e suporta até 12 títulos simultâneos.
- **Downscale & `cmd game` (Android 11+):** escala de **30% a 100%**, modo de jogo (`Padrão`, `Desempenho`, `Bateria` ou `Personalizado`), limite de FPS (máximo da tela, sem limite, 60, 90 ou 120), boost de carregamento e opção ANGLE com fallback automático de compatibilidade.
- **Pixel Lab (Android 15+):** configuração de filtro de textura ANGLE por jogo com 5 níveis, preview interativo, presets e controles de filtragem, LOD e driver ANGLE.
- **Toque e sensibilidade:** controle dos eixos X/Y ligados a `pointer_speed`, aplicação automática ao abrir o jogo e restauração do valor original.

</details>

<details>
<summary><strong>Painel flutuante em jogo e mira</strong></summary>

- **HUD em tempo real:** FPS, uso de CPU, RAM disponível e temperatura da bateria, com modo mini HUD compacto opcional.
- **Controles rápidos:** volume de mídia, brilho manual/automático e taxa de atualização (60 / 90 / 120 / 144 Hz, quando suportada pela tela).
- **Mira flutuante:** 8 estilos vetoriais e suporte a imagens `PNG`, `WebP`, `JPG` ou `JPEG` com ajuste de tamanho, opacidade, cor e posição (`assets/crosshair/` ou `Android/data/com.gzitools/files/crosshair`).
- **Resolução e DPI:** presets de 75% e 85%, valores manuais e botão de restauração.
- **Extras práticos:** atalho de limpeza de memória/cache e alça lateral posicionável à esquerda ou à direita.

</details>

<details>
<summary><strong>Auto-reversão e restauração segura</strong></summary>

- Ativada por padrão: após **5 minutos** fora do jogo em primeiro plano, o painel tenta reverter os ajustes aplicados (tempo configurável em **Ajustes**).
- Opção dedicada para reverter manualmente todos os ajustes compatíveis diretamente nas configurações.

</details>

## Compatibilidade

| Recurso | Android mínimo | Observações |
| --- | --- | --- |
| Biblioteca, painel, mira, resolução/DPI e sensibilidade | Android 8.0 (API 26) | Exige Shizuku ou root e permissões de sobreposição/sistema; comandos podem variar por fabricante. |
| Downscale e `cmd game` | Android 11 (API 30) | Flags aceitas variam por versão; inclui fallback para alguns modos de escala. |
| Pixel Lab (ANGLE) | Android 15 (API 35) | Requer suporte do sistema à configuração de recursos ANGLE. |

## Segurança e limitações

- Os ajustes utilizam comandos privilegiados do Android; o suporte real depende do fabricante, da ROM e do jogo.
- **Resolução e DPI** afetam o sistema inteiro — restaure antes de fechar o jogo se o layout ficar inadequado.
- A limpeza de RAM/cache pode encerrar aplicativos em segundo plano e não garante aumento de FPS.
- Este repositório não publica benchmarks padronizados.

## Compilação

- **Android Studio / Gradle:** abra a raiz do projeto e execute `./gradlew assembleRelease` (ou `assembleDebug`).
- **Linha de comando (Termux / Linux):** com `aapt2`, `kotlinc`, `d8` e `apksigner`, utilize o script `build_apk.sh` na raiz do repositório.

## Contribuições e suporte

Encontrou um bug ou tem uma sugestão? Abra uma [issue](https://github.com/evrtzz7/GZI-TOOLS/issues/new) informando:
- modelo do aparelho e versão do Android;
- versão do GZI TOOLS e modo de uso (Shizuku ou root);
- passos para reproduzir e resultado observado.

Pull requests são bem-vindos.

## Licença

Distribuído sob a licença **MIT**. Consulte o arquivo [LICENSE](LICENSE).
