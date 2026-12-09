# GZI TOOLS

Utilitário open source para Android, desenvolvido em Kotlin, destinado ao ajuste gráfico, monitoramento de desempenho e controles rápidos em ambiente de jogo.

## Novidades da versão 2.2.0

- Suporte a execução privilegiada via root/su em dispositivos compatíveis, com fallback para Shizuku.
- Melhorias no Modo Gráfico para Android 15 e compatibilidade com comandos mais antigos por meio de fallbacks.
- Workflow de integração contínua no GitHub Actions para compilar e publicar artefatos.
- Correções gerais de configuração e consistência entre build, manifesto e documentação.

## Funcionalidades

### Biblioteca de jogos
- Identifica aplicativos instalados configurados pelo usuário.
- Permite pesquisar, selecionar e abrir jogos diretamente.
- Gerencia ajustes gráficos e preferências individuais por pacote.

### Pixel Lab
- Ajustes para a biblioteca gráfica ANGLE em Android 15 ou versões compatíveis.
- Controle de filtragem próxima de texturas.
- Controle de mipmaps e offset de nível de detalhe.
- Presets Suave, Arcade, Block Max e configuração manual.

### Modo gráfico leve
- Reduz a escala de renderização por jogo quando o sistema suporta o recurso.
- Utiliza APIs modernas de configuração de jogos e fallbacks alternativos.
- Permite restaurar o perfil gráfico original.

### Painel flutuante
- Mostra métricas de FPS, uso de CPU e temperatura da bateria.
- Permite ajustar brilho manual ou automático.
- Permite controlar o volume de mídia.
- Oferece seleção de taxa de atualização disponível no dispositivo.
- Permite posicionar o painel em bordas da tela.

### Mira flutuante
- Inclui mira vetorial em múltiplos estilos.
- Suporta imagens PNG personalizadas.
- Ajusta tamanho, opacidade, eixo X, eixo Y e cor.
- Permite ativar, desativar e mudar estilos durante o uso.

### Sensibilidade
- Ajusta a velocidade do ponteiro do sistema.
- Permite configurar valores horizontal e vertical.
- Tenta restaurar o valor original ao encerrar ou revertê-lo.

### Resolução e DPI
- Permite aplicar resoluções em porcentagem ou manualmente.
- Inclui validação mínima e máxima da resolução nativa.
- Ajusta DPI dentro de limites seguros.
- Detecta orientação para evitar inversão incorreta de largura e altura.
- Permite restaurar tamanho e densidade originais.

### Segurança e reversão
- Reverte alterações aplicadas ao sair do jogo.
- Permite restaurar configurações de tela, sensibilidade e perfis gráficos.
- Preserva compatibilidade com Android sem interromper o sistema principal.

## Requisitos

- Android 8.0 ou superior, API 26+.
- Shizuku instalado e autorizado, ou acesso root em dispositivos compatíveis.
- Permissão de sobreposição para o painel flutuante.
- Permissão de escrita de configurações para ajustes de sensibilidade e DPI.

A disponibilidade de muitos recursos depende do fabricante, da versão do Android e das APIs expostas pelo sistema.

## Instalação

1. Instale o APK desta release.
2. Instale e configure o Shizuku ou confirme o acesso root.
3. Conceda as permissões solicitadas pelo aplicativo.
4. Abra o GZI TOOLS e configure os recursos desejados.

## Segurança

Baixe o APK somente da página oficial deste repositório. Alguns recursos modificam configurações do sistema e podem afetar o comportamento de jogos ou aplicativos. Use em dispositivos próprios ou autorizados e mantenha a opção de restauração disponível.

## Licença

Distribuído sob a licença MIT. Consulte o arquivo LICENSE no repositório.
