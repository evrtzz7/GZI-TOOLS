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

- **Biblioteca de Jogos**: adicione e gerencie jogos instalados, veja os ajustes ativos por jogo e abra-os diretamente.
- **Pixel Lab**: ajustes de filtragem de textura via ANGLE (`forceNearestFiltering`, `forceNearestMipFiltering`, `forceTextureLodOffset`), com presets e preview antes/depois.
- **Modo Leve / Grafik Burik**: escala gráfica por jogo via `cmd game` (com fallback `am compat`), modo de jogo e opções de limite de FPS.
- **Sensibilidade**: ajuste da velocidade do ponteiro (`pointer_speed`), com restauração do valor original.
- **Painel flutuante em jogo**:
  - Monitoramento de FPS, CPU e temperatura da bateria.
  - Seletor de taxa de atualização, controles de áudio e brilho.
  - Mira flutuante com estilos vetoriais e suporte a imagens PNG; personalize tamanho, opacidade, cor e posição.
  - Ajustes de resolução e DPI com presets, campos manuais e opção de restauração.
  - Mini HUD compacto e alça lateral configurável.

## Compatibilidade e requisitos

- Android 8.0 ou superior (API 26+).
- Acesso privilegiado por **Shizuku** (Depuração Sem Fio) ou **root**.
- Permissões de sobreposição (`SYSTEM_ALERT_WINDOW`) e escrita de configurações (`WRITE_SETTINGS`).

| Recurso | Android mínimo | Observações |
| --- | --- | --- |
| Biblioteca, painel flutuante, mira, resolução/DPI e sensibilidade | Android 8 (API 26) | Alguns controles dependem do suporte do sistema e do fabricante. |
| Modo Leve / Grafik Burik | Android 11 (API 30) | Os comandos disponíveis podem variar entre versões e fabricantes. |
| Pixel Lab (ANGLE) | Android 15 (API 35) | Requer suporte do Android à configuração de recursos ANGLE. |

## Segurança e limitações

- Os ajustes usam comandos de sistema privilegiados; o comportamento pode variar conforme o Android, o fabricante e o jogo.
- A **auto-reversão** vem ativada por padrão e tenta restaurar os ajustes quando o jogo deixa de estar em primeiro plano por 5 minutos. É configurável em **Ajustes**.
- Resolução e DPI são configurações do sistema e podem afetar outros apps. Use **Reverter todos os ajustes** ou os controles de restauração para desfazer alterações.
- O projeto não promete aumento universal de FPS. O resultado depende do aparelho, do jogo, da temperatura e das limitações do sistema; não há benchmarks padronizados publicados neste repositório.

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
