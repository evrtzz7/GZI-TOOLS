# Como contribuir

Obrigado por considerar uma contribuição para o GZI TOOLS! Este guia ajuda a manter as alterações claras, seguras e fáceis de revisar.

## Antes de começar

- Confira se já existe uma issue ou discussão sobre o problema.
- Para uma mudança grande, abra uma issue primeiro para alinhar a proposta.
- Faça alterações somente em dispositivos e ambientes que você tem autorização para usar.
- Não inclua dados pessoais, credenciais, tokens, keystores ou arquivos de configuração locais.

## Preparar o ambiente

- Android Studio ou Gradle 8.7 instalado.
- JDK 17.
- Android SDK Platform 34 e componentes de build correspondentes.
- Para compilar pela linha de comando, execute os comandos na raiz do repositório. O projeto não inclui Gradle Wrapper.

```bash
gradle testDebugUnitTest lintDebug assembleDebug --no-daemon
```

## Fluxo sugerido

1. Crie uma branch a partir de `main` com um nome descritivo, por exemplo `docs/melhorar-instalacao` ou `fix/restaurar-dpi`.
2. Faça uma alteração focada e siga o estilo existente do projeto.
3. Execute testes, lint e build relevantes.
4. Revise `git diff` e confirme que não há arquivos gerados, segredos ou mudanças não relacionadas.
5. Abra um pull request descrevendo o motivo, as alterações, os testes executados e eventuais limitações/dispositivos usados.

## Diretrizes para código Android

- Preserve a compatibilidade com Android 8.0 (API 26), salvo se a mudança justificar explicitamente outra versão mínima.
- Trate permissões, indisponibilidade do Shizuku e diferenças entre fabricantes sem assumir que um comando funciona em todos os aparelhos.
- Explique qualquer alteração que possa afetar configurações do sistema e forneça uma forma segura de desfazê-la sempre que possível.
- Não introduza dependências sem necessidade; explique a motivação no pull request.
- Para alterações visuais, inclua capturas de tela quando forem úteis e não expuserem informações pessoais.

## Verificações

O workflow de CI executa `testDebugUnitTest`, `lintDebug`, `assembleDebug` e `assembleRelease`. Se alguma verificação não puder ser executada localmente, informe isso no pull request; não declare testes como aprovados sem tê-los executado.

## Relato de vulnerabilidades

Não publique detalhes de uma vulnerabilidade explorável em uma issue pública. Use os recursos privados de segurança do GitHub para este repositório, se estiverem habilitados; caso contrário, contate o mantenedor em privado antes de divulgar os detalhes.
