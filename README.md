# GZI TOOLS

[![Android CI](https://github.com/evrtzz7/GZI-TOOLS/actions/workflows/build.yml/badge.svg?branch=main)](https://github.com/evrtzz7/GZI-TOOLS/actions/workflows/build.yml)
[![Licença MIT](https://img.shields.io/badge/licença-MIT-blue.svg)](LICENSE)
[![Versão](https://img.shields.io/badge/versão-2.3.0--oss-7B68EE)](gradle.properties)
[![Plataforma](https://img.shields.io/badge/plataforma-Android-3DDC84?logo=android&logoColor=white)](https://www.android.com/)

**GZI TOOLS** é um utilitário open source para Android, desenvolvido em Kotlin e voltado ao ajuste de gráficos, monitoramento de desempenho e acesso rápido a controles de dispositivo por meio de uma interface flutuante.

O projeto oferece suporte opcional ao **Shizuku** e aos principais métodos disponíveis no dispositivo para executar comandos privilegiados. Compatibilidade, permissões e disponibilidade dos recursos variam conforme Android, fabricante, modelo e estado do serviço privilegiado.

> [!WARNING]
> Os recursos podem alterar configurações do sistema, perfil gráfico do dispositivo ou comportamento de aplicativos instalados. Use somente em dispositivos próprios ou autorizados, revise antes de aplicar qualquer ajuste e mantenha uma forma de restauração disponível.

## Recursos

- Biblioteca de jogos instalados com pesquisa e lançamento direto.
- Painel flutuante com indicadores de FPS, CPU e temperatura da bateria.
- Controles rápidos de brilho, mídia e taxa de atualização quando suportados pelo dispositivo.
- Mira flutuante com estilos vetoriais, imagens PNG, tamanho, opacidade e deslocamento ajustáveis.
- Configurações por jogo para a escala de renderização e opções do Pixel Lab.
- Ajuste de sensibilidade do ponteiro com tentativa de restaurar o valor original.
- Ajustes de resolução e DPI com validação, presets e restauração.
- Reversão automática ou manual de alterações aplicadas pelo aplicativo.

## Plataforma e requisitos

| Item | Requisito ou limite |
|---|---|
| Sistema operacional | Android 8.0+ — API 26 ou superior |
| SDK de compilação | Android SDK 34 |
| Linguagem | Kotlin |
| JDK | JDK 17 |
| Acesso privilegiado | Shizuku ativo e autorizado; root é um método alternativo quando disponível |
| Permissões opcionais | Sobreposição, configurações de escrita e notificações |

Alguns recursos dependem de APIs privadas, comandos shell ou recursos adicionados em versões mais recentes do Android. O aplicativo não pode garantir que todos os ajustes funcionem em todos os modelos.

## Instalação

1. Acesse a página de [Releases](https://github.com/evrtzz7/GZI-TOOLS/releases).
2. Baixe um APK compatível com seu dispositivo a partir de uma release publicada pelo mantenedor.
3. Instale o aplicativo nas configurações do Android; permita instalação da fonte apenas se confiar nela.
4. Instale e inicie o [Shizuku](https://shizuku.rikka.app/guide/setup/) pelo método suportado pelo aparelho.
5. Abra o GZI TOOLS, autorize o Shizuku e conceda somente as permissões necessárias aos recursos utilizados.

Não use APKs modificados ou distribuídos por terceiros. Os nomes e valores exibidos podem variar conforme fabricante e idioma.

## Compilação

### Android Studio

1. Instale Android Studio com JDK 17.
2. Instale Android SDK Platform 34 e Android SDK Build Tools 34.
3. Abra a pasta raiz do projeto.
4. Execute `assembleDebug`, `assembleRelease`, `testDebugUnitTest` ou `lintDebug` pelo Gradle.

### Linha de comando

```bash
gradle testDebugUnitTest lintDebug assembleDebug assembleRelease --no-daemon
```

O projeto usa Gradle, mas atualmente não inclui o Gradle Wrapper. Para builds reproduzíveis em ambientes limpos, recomenda-se adicionar o wrapper na versão utilizada pelo projeto.

Os builds ficam em:

- Debug: `app/build/outputs/apk/debug/`
- Release: `app/build/outputs/apk/release/`

O build `release` utiliza minificação e redução de recursos, mas não configura uma chave de distribuição no repositório. Não coloque keystore, senhas ou credenciais no controle de versão.

## CI

O workflow [Android CI](.github/workflows/build.yml) executa build, testes e lint nos seguintes eventos:

- pushes na branch `main`
- pull requests para `main`
- tags iniciadas por `v`
- execução manual

As execuções publicam APK e relatórios como artefatos. O APK release produzido pelo workflow não deve ser distribuído publicamente como artefato assinado até que a assinatura de publicação seja configurada por uma chave privada controlada pelo mantenedor.

## Estrutura

```text
.
├── app/
│   ├── build.gradle.kts
│   └── src/main/
│       ├── AndroidManifest.xml
│       ├── assets/
│       ├── java/com/gzitools/
│       └── res/
├── .github/workflows/build.yml
├── build.gradle.kts
├── gradle.properties
├── settings.gradle.kts
├── build_apk.sh
├── CONTRIBUTING.md
├── LICENSE
└── docs/
```

## Segurança e privacidade

- O projeto não adiciona anúncios, gateways pagos ou telemetria própria conhecida no código atual.
- Configurações locais podem ser armazenadas nas SharedPreferences do aplicativo.
- Permissões privilegiadas são usadas apenas para recursos solicitados pelo usuário.
- APKs não devem ser assumidos como seguros apenas pelo nome do arquivo ou pela marca do repositório; confira a origem e a integridade antes da instalação.

Para reportar uma vulnerabilidade, não publique detalhes exploráveis em uma issue pública. Contate o mantenedor em privado ou use os recursos privados de segurança do repositório, quando habilitados.

## Contribuição

Leia [CONTRIBUTING.md](CONTRIBUTING.md) antes de enviar alterações. Pull requests devem explicar o problema, o comportamento esperado, as verificações realizadas e os dispositivos/versões do Android usados quando aplicável.

## Licença

O projeto é distribuído sob a [Licença MIT](LICENSE).
