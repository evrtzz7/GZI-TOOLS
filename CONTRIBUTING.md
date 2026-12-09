# Como contribuir

Obrigado por considerar uma contribuição para o GZI TOOLS. Este guia ajuda a manter alterações claras, seguras e revisáveis.

## Antes de começar

- Procure por issues existentes antes de abrir uma nova.
- Para mudanças grandes, abra uma issue descrevendo o problema e a abordagem antes de implementar.
- Use apenas dispositivos e ambientes nos quais você tenha autorização.
- Não inclua dados pessoais, credenciais, tokens, keystores ou arquivos locais de configuração.
- Não envie aplicativos, APIs ou documentação obtidos por engenharia reversa sem autorização.

## Ambiente recomendado

- Android Studio atualizado compatível com Gradle 8.7.
- JDK 17.
- Android SDK Platform 34.
- Android SDK Build Tools 34.
- Gradle 8.7 instalado localmente até que o Gradle Wrapper seja adicionado ao projeto.

## Preparar uma alteração

Crie uma branch descritiva a partir de `main`:

```bash
git switch main
git pull --ff-only
git switch -c fix/descricao-da-correcao
```

Faça alterações pequenas e relacionadas. Preserve compatibilidade com Android 8.0 (API 26) quando possível e documente qualquer elevação de requisito mínimo.

## Verificações locais

Execute os comandos disponíveis na raiz do projeto:

```bash
gradle testDebugUnitTest lintDebug assembleDebug --no-daemon
gradle assembleRelease --no-daemon
```

Não declare uma verificação como aprovada sem executá-la. Se não puder testar em um aparelho físico, informe as limitações do ambiente no pull request.

## Diretrizes de código

- Siga o estilo Kotlin oficial e mantenha classes pequenas e responsabilidades claras.
- Trate indisponibilidade de Shizuku, root, permissões e APIs específicas do fabricante como erros normais, não como exceções inesperadas.
- Não assume que uma alteração foi aplicada apenas por não haver erro; valide o estado quando possível.
- Evite comandos shell inválidos ou ambíguos e valide package names e parâmetros de entrada.
- Explique alterações que possam afetar configurações globais do sistema.
- Inclua uma forma segura de restaurar ou desfazer ajustes permanentes.
- Evite dependências sem justificativa clara.
- Não adicione telemetria, persistência secreta, redirecionamentos ou chamadas externas inesperadas.
- Para mudanças visuais, inclua capturas de tela e evite dados pessoais.

## Abrir um pull request

Inclua:

1. Resumo do problema ou recurso.
2. Comportamento anterior e novo comportamento.
3. Arquivos ou módulos alterados.
4. Comandos de validação executados.
5. Modelo e versão do Android usados em testes reais.
6. Limitações conhecidas ou riscos.

## Relato de vulnerabilidades

Não publique detalhes exploráveis de uma vulnerabilidade em uma issue pública. Entre em contato em privado com o mantenedor ou use os recursos privados de segurança do GitHub disponíveis para o repositório.
