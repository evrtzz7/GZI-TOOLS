<p align="center">
  <img src="app/src/main/res/drawable-nodpi/logo.png" width="150" alt="Ícone GZI TOOLS">
</p>

<h1 align="center">GZI TOOLS (Open Source Edition)</h1>

<p align="center">
  Ferramentas open source para jogos no Android: ajustes gráficos por jogo, downscale, painel flutuante com FPS, mira e controles de resolução/DPI. Funciona com Shizuku via Depuração Sem Fio ou com root.
</p>

<p align="center">
  <a href="https://github.com/evrtzz7/GZI-TOOLS/releases/latest"><strong>Baixar a versão mais recente (APK)</strong></a>
  ·
  <a href="https://shizuku.rikka.app/">Documentação do Shizuku</a>
</p>

## Instalação rápida

1. Baixe e instale o APK pela página de [Releases](https://github.com/evrtzz7/GZI-TOOLS/releases/latest).
2. Para usar sem root, instale o [Shizuku](https://shizuku.rikka.app/download/), inicie-o usando Depuração Sem Fio e autorize o GZI TOOLS. Em aparelhos com root, o app também detecta o acesso `su`.
3. Conceda as permissões do Android para **Modificar configurações do sistema** e **Sobrepor a outros apps**.
4. Adicione um jogo à biblioteca, abra sua área de ajustes e escolha os recursos compatíveis com seu aparelho.

## Funcionalidades

- **Biblioteca de jogos**: adiciona jogos instalados por busca de nome ou pacote, mostra ajustes ativos, permite abrir e remover jogos e aceita até 12 jogos.
- **Pixel Lab (Android 15+)**: configura filtro de textura ANGLE por jogo, com cinco níveis, preview interativo, presets e controles de filtragem, LOD e driver ANGLE.
- **Downscale & cmd game (Android 11+)**: configura escala de 30% a 100%, modo de jogo (`Padrão`, `Desempenho`, `Bateria` ou `Personalizado`), limite de FPS (máximo da tela, sem limite, 60, 90 ou 120), boost de carregamento e opção ANGLE. Usa `cmd game` e tenta fallback de compatibilidade quando disponível.
- **Toque e sensibilidade**: ajusta os eixos X/Y que controlam `pointer_speed`, pode aplicar ao iniciar o jogo e restaura o valor original.
- **Painel flutuante em jogo**:
  - Mostra FPS, uso de CPU, RAM disponível e temperatura da bateria; inclui um mini HUD compacto opcional.
  - Ajusta volume de mídia, brilho manual/automático e taxa de atualização (60/90/120/144 Hz, quando suportada pela tela).
  - **Mira flutuante**: oito estilos vetoriais e imagens PNG, WebP, JPG ou JPEG. Ajusta tamanho, opacidade, cor e posição; imagens podem ficar em `assets/crosshair/` ou em `Android/data/com.gzitools/files/crosshair`.
  - **Resolução e DPI**: presets de 75% e 85%, valores manuais e restauração.
  - Atalho de limpeza de memória/cache e alça lateral que pode ficar à esquerda ou à direita.
- **Tela Esticada (Beta)**: controle flutuante independente para escala de 1,00× a 1,65×, três modos de proporção, presets de 1,10×/1,25×/1,50× e nitidez ajustável. Oferece ações para restaurar a tela e encerrar o serviço.
- **Reversão de ajustes**: o painel pode reverter os ajustes do jogo após cinco minutos fora dele; também há um comando para reverter os ajustes compatíveis nas configurações.

## Compatibilidade e requisitos

- Android 8.0 ou superior (API 26+).
- Acesso privilegiado por **Shizuku** (Depuração Sem Fio) ou **root**.
- Permissões de sobreposição (`SYSTEM_ALERT_WINDOW`) e escrita de configurações (`WRITE_SETTINGS`).

| Recurso | Android mínimo | Observações |
| --- | --- | --- |
| Biblioteca, painel, mira, resolução/DPI, sensibilidade e Tela Esticada | Android 8 (API 26) | Requer permissões e acesso privilegiado; suporte a comandos pode variar por fabricante. |
| Downscale & cmd game | Android 11 (API 30) | Os flags aceitos variam por versão; há fallback para alguns modos de downscale. |
| Pixel Lab (ANGLE) | Android 15 (API 35) | Requer suporte do sistema à configuração de recursos ANGLE. |

## Segurança e limitações

- Os ajustes usam comandos privilegiados do Android; a disponibilidade e o resultado variam conforme a versão do sistema, o fabricante e o jogo.
- A **auto-reversão** vem ativada por padrão. Quando o painel detecta que o jogo está fora de primeiro plano por cinco minutos, tenta reverter os ajustes de jogo. O tempo pode ser configurado em **Ajustes**.
- A **Tela Esticada** é um serviço separado que altera resolução, densidade e opções globais de compatibilidade. Use **RESTAURAR** no controle flutuante ou a ação da notificação para voltar ao padrão.
- Resolução e DPI são ajustes globais e podem afetar outros apps. Use as opções de restauração antes de sair do jogo ou se a imagem ficar inadequada.
- A limpeza de RAM/cache pode encerrar processos em segundo plano; não garante aumento de FPS.
- O projeto não promete aumento universal de FPS. O resultado depende do aparelho, do jogo e das condições térmicas; este repositório não publica benchmarks padronizados.

## Problemas, sugestões e contribuições

Abra uma [issue](https://github.com/evrtzz7/GZI-TOOLS/issues/new) para reportar um problema ou sugerir um recurso. Inclua, se possível, o modelo do aparelho, a versão do Android, a versão do GZI TOOLS, se usa Shizuku ou root, os passos para reproduzir e o resultado observado.

Contribuições são bem-vindas por pull request. Consulte o código e a licença antes de redistribuir alterações.

## Compilação

### Via Android Studio / Gradle

Abra a pasta raiz do projeto no Android Studio e execute `./gradlew assembleRelease` (ou `assembleDebug`).

### Via linha de comando

Em Termux ou Linux com `aapt2`, `kotlinc`, `d8` e `apksigner`, veja o script `build_apk.sh` na raiz do repositório.

## Licença

Distribuído sob a licença **MIT**. Veja [LICENSE](LICENSE).
