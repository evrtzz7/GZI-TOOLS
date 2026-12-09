# GZI TOOLS

[![Android CI](https://github.com/evrtzz7/GZI-TOOLS/actions/workflows/build.yml/badge.svg?branch=main)](https://github.com/evrtzz7/GZI-TOOLS/actions/workflows/build.yml)
[![Licença MIT](https://img.shields.io/badge/licença-MIT-blue.svg)](LICENSE)
[![Plataforma](https://img.shields.io/badge/plataforma-Android-3DDC84?logo=android&logoColor=white)](https://www.android.com/)

Utilitário open source para Android, desenvolvido em Kotlin, com ferramentas de ajuste gráfico e controles flutuantes. O acesso a comandos privilegiados é feito pelo [Shizuku](https://shizuku.rikka.app/).

> **Aviso:** compatibilidade e disponibilidade dos ajustes dependem da versão do Android, do fabricante e do dispositivo. Alguns recursos alteram configurações do sistema. Leia as descrições antes de aplicá-los e conceda acesso Shizuku somente a aplicativos em que confia.

## Recursos

- **Biblioteca de jogos:** lista e gerencia jogos instalados, com busca e inicialização direta.
- **Pixel Lab (Android 15+):** opções ANGLE de filtragem e nível de textura, com presets e ajuste manual.
- **Modo Leve / Grafik Burik (Android 11+):** opções de escala de renderização por jogo, com mecanismos alternativos quando disponíveis.
- **Sensibilidade:** ajusta a velocidade do ponteiro e oferece restauração do valor original.
- **Painel flutuante durante o jogo:** acesso rápido a controles e indicadores.
  - FPS, uso de CPU e temperatura da bateria, sujeitos às limitações do dispositivo.
  - Seleção de taxa de atualização, áudio de mídia e brilho.
  - Mira flutuante com estilos vetoriais e suporte a imagens PNG; inclui tamanho, opacidade e posição ajustáveis.
  - Ajustes de resolução e DPI, com presets, entrada manual e opção de restauração.
- **Reversão de segurança:** pode restaurar ajustes automaticamente depois de um período fora do jogo; o README original do projeto indica cinco minutos e configuração disponível no aplicativo.

## Requisitos

- Android 8.0 ou posterior (API 26+).
- Shizuku instalado e iniciado, usando o método compatível com seu dispositivo (por exemplo, depuração sem fio ou root).
- Permissão de sobreposição para exibir o painel flutuante.
- Permissão para modificar configurações do sistema para os controles que a exigirem.
- Alguns recursos estão limitados a versões mais recentes do Android, como indicado acima.

A interface do Shizuku e os nomes das permissões podem variar conforme a versão do Android. Recursos privilegiados não funcionarão se o serviço Shizuku estiver parado ou sem autorização.

## Instalação

1. Instale o aplicativo a partir de uma versão publicada na página [Releases](https://github.com/evrtzz7/GZI-TOOLS/releases), quando disponível.
2. Instale e inicie o Shizuku seguindo a [documentação oficial](https://shizuku.rikka.app/guide/setup/).
3. Abra o GZI TOOLS e conceda as permissões solicitadas para os recursos que deseja usar.
4. Se um recurso não aparecer ou não funcionar, confira a versão do Android, o estado do Shizuku e as permissões do aplicativo.

Não instale APKs de fontes desconhecidas. Este repositório não garante que uma versão esteja publicada nas Releases em todos os momentos.

## Compilação

### Android Studio

1. Instale o Android Studio e os componentes do Android SDK necessários.
2. Abra a raiz do projeto no Android Studio.
3. Use JDK 17 e instale a plataforma Android SDK 34.
4. Execute as tarefas de build ou teste pela janela **Gradle**.

### Linha de comando

O projeto contém configuração Gradle, mas não inclui Gradle Wrapper. Com Gradle 8.7 e JDK 17 instalados e disponíveis no `PATH`, execute na raiz:

```bash
gradle testDebugUnitTest lintDebug assembleDebug assembleRelease --no-daemon
