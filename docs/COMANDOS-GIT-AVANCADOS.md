# Comandos avançados do Git

Este guia apresenta comandos úteis para organizar alterações e manter o histórico do projeto. Antes de executar comandos que reescrevem histórico ou descartam arquivos, confira `git status` e, se necessário, faça uma cópia ou stash.

```bash
git status --short
git log --oneline --decorate -10
```

## `git stash`: guardar trabalho temporariamente

Use quando precisar trocar de branch sem criar um commit com trabalho incompleto.

```bash
# Guarda alterações rastreadas com uma descrição
git stash push -m "WIP: atualizar documentação"

# Inclui também arquivos novos não rastreados
git stash push -u -m "WIP: adicionar guia"

# Lista os stashes
git stash list

# Reaplica o stash mais recente e o mantém na lista
git stash apply

# Reaplica o stash mais recente e o remove da lista
git stash pop

# Reaplica um stash específico
git stash apply stash@{1}
```

`apply` é uma opção prudente quando você quer confirmar que as alterações foram recuperadas antes de remover o stash. Use `git stash drop stash@{1}` para remover um stash específico depois de conferir o índice.

## `git cherry-pick`: aplicar commits selecionados

Use para trazer um commit específico de outra branch para a branch atual.

```bash
# Localiza o commit
git log --oneline outra-branch

# Troca para a branch que receberá a alteração
git switch minha-branch

# Aplica o commit
git cherry-pick a1b2c3d
```

Se houver conflitos, resolva-os nos arquivos e então execute:

```bash
git add arquivo-resolvido
git cherry-pick --continue
```

Para cancelar a operação em andamento, use `git cherry-pick --abort`. O cherry-pick cria um novo commit na branch atual; o commit original permanece na branch de origem.

## `git revert`: desfazer sem reescrever o histórico

`revert` cria um novo commit que inverte as alterações de um commit anterior. É normalmente a escolha adequada para commits já publicados ou compartilhados.

```bash
# Desfaz o commit mais recente
git revert HEAD

# Desfaz um commit específico
git revert a1b2c3d
```

Para reverter um commit de merge, é necessário escolher qual pai manter. Confirme a topologia do histórico antes de usar `-m`:

```bash
git show --no-patch --pretty=raw abc1234
git revert -m 1 abc1234
```

Se houver conflitos, resolva-os, execute `git add` nos arquivos e use `git revert --continue`; para cancelar, use `git revert --abort`.

## `git reset`: mover a branch e ajustar alterações locais

`reset` move a branch atual para outro commit. Use-o principalmente em histórico local que ainda não foi compartilhado.

```bash
# Remove o último commit, mantendo as alterações staged
git reset --soft HEAD~1

# Remove o último commit e deixa as alterações no diretório de trabalho
git reset --mixed HEAD~1

# Descarta o commit e as alterações locais associadas
git reset --hard HEAD~1
```

- `--soft`: preserva as alterações na área de staging.
- `--mixed` (padrão): preserva os arquivos alterados, mas remove-os da área de staging.
- `--hard`: redefine branch, staging e arquivos rastreados; alterações locais podem ser perdidas permanentemente.

**Atenção:** não use `git reset --hard` sem ter certeza de que não precisa das alterações. Evite reescrever commits já enviados para uma branch compartilhada; para desfazer uma alteração publicada, prefira `git revert`.

### Desfazer o staging de um arquivo sem alterar seu conteúdo

```bash
git restore --staged caminho/do/arquivo
```

### Descartar alterações locais de um arquivo

```bash
git restore caminho/do/arquivo
```

Este último comando descarta as alterações não commitadas daquele arquivo. Confira o caminho e `git diff -- caminho/do/arquivo` antes de executá-lo.
