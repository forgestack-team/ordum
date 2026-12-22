# Regras de negócio

Comportamento planejado para o MVP. Os termos usados aqui estão no [Glossário](../GLOSSARY.md).

## Escopo do MVP

Permitir que uma pessoa acompanhe receitas, despesas e saldos, incluindo movimentações futuras, enquanto o grupo aprende Java, Angular, PostgreSQL e Docker. A primeira versão tem um único contexto financeiro, sem autenticação, executado localmente com dados de exemplo.

**Dentro do MVP:** contas, categorias, receitas e despesas com confirmação manual, saldos atual e previsto, recorrência mensal e transferências entre contas.

**Depois do MVP:** usuários, autenticação e privacidade; investimentos; cartões, parcelamentos, metas e planejamento. Importação bancária, publicação pública e moedas diferentes do real estão fora.

## Contas e saldo inicial

Cada conta tem nome, instituição, tipo (corrente, poupança ou dinheiro), saldo inicial, data de referência e a marcação de visível no painel. A instituição é obrigatória; para dinheiro em espécie, informar a carteira ou o dinheiro físico.

O saldo inicial é zero por padrão e pode ser alterado. Alterá-lo recalcula os saldos derivados, sem criar receita ou despesa artificial.

Não são aceitos lançamentos anteriores à data de referência da conta. Alterar essa data não pode tornar registros existentes incompatíveis.

A desativação de contas fica para depois.

## Receitas e despesas

Cada lançamento tem descrição, valor positivo, tipo (receita ou despesa), categoria, conta e data prevista. Meio de pagamento (dinheiro, Pix ou cartão) e remetente/destinatário são opcionais.

O lançamento começa pendente. A passagem da data prevista não o confirma; ele apenas passa a ser exibido como atrasado.

A confirmação é manual e registra a data efetiva. Desfazê-la remove o efeito sobre o saldo atual e devolve o lançamento às pendências. Editar ou excluir um lançamento confirmado atualiza os saldos.

Valores são em reais, com duas casas decimais.

## Saldos

- **Saldo atual** da conta: saldo inicial + receitas confirmadas − despesas confirmadas, com os efeitos das transferências.
- **Saldo previsto:** saldo atual + receitas pendentes − despesas pendentes até a data escolhida, incluindo as atrasadas. Um lançamento confirmado não é contado de novo como pendente.
- **Saldo geral:** soma de todas as contas; aparece nos relatórios.
- **Saldo do painel:** soma apenas das contas visíveis; aparece no dashboard.

Exemplo: saldo inicial de R$ 100 e despesa pendente de R$ 30 resultam em saldo atual de R$ 100 e previsto de R$ 70. Após confirmar a despesa, ambos passam a R$ 70.

## Recorrência mensal

A repetição mensal pode ser contínua ou ter uma quantidade total de ocorrências, incluindo a primeira. Doze ocorrências são doze lançamentos mensais.

Séries finitas geram todas as ocorrências na criação. Séries contínuas mantêm uma janela de doze meses futuros, atualizada na inicialização e diariamente. Gerar novamente não pode duplicar ocorrências.

Para vencimentos em dias inexistentes, usa-se o último dia do mês, mantendo o dia original como referência: uma série iniciada em 31 de janeiro vence no último dia de fevereiro e em 31 de março.

Editar uma ocorrência afeta apenas ela. Uma ocorrência excluída não pode reaparecer. Encerrar uma série remove as ocorrências futuras pendentes e preserva o histórico confirmado. Para alterações gerais, encerra-se a série e cria-se outra.

## Transferências

Informar conta de origem, conta de destino (diferentes), valor positivo e data efetiva. Débito e crédito ocorrem juntos: ou os dois efeitos são aplicados, ou nenhum.

Transferências não são receitas nem despesas e não alteram o saldo geral. Excluir uma transferência reverte os efeitos nas duas contas. Saldos negativos são permitidos.

## Cenários de aceite

| Cenário | Resultado esperado |
|---|---|
| Criar conta sem informar saldo inicial | Saldo inicial zero |
| Alterar saldo inicial | Recalcular saldo da conta e geral |
| Despesa prevista de R$ 30 em conta com R$ 100 | Atual R$ 100; previsto R$ 70 se incluída na projeção |
| Confirmar essa despesa | Atual R$ 70, sem duplicar o efeito na projeção |
| Desfazer a confirmação | Atual volta a R$ 100; despesa volta a pendente |
| Receita futura pendente | Afeta apenas a projeção até a confirmação |
| Pendência atrasada | Continua pendente e entra na projeção |
| Lançamento anterior à data de referência | Rejeitar sem salvar |
| Transferir R$ 40 entre duas contas | Debita uma, credita outra e mantém o saldo geral |
| Transferir para a mesma conta | Rejeitar sem alterar saldo |
| Falha no meio de uma transferência | Nenhum efeito parcial |
| Excluir transferência | Reverte os efeitos nas duas contas |
| Recorrência de 31 de janeiro | Último dia de fevereiro (29 em ano bissexto) e 31 de março |
| Série com 12 ocorrências | Exatamente 12, incluindo a primeira |
| Gerar de novo a mesma série, ou reiniciar a aplicação | Sem duplicação; a janela futura é completada |
| Editar uma ocorrência | As demais não mudam |
| Excluir uma ocorrência e gerar de novo | A excluída não é recriada |
| Encerrar série | Remove futuras pendentes e preserva confirmadas |
| Filtrar por período, conta, tipo e situação | Somente os registros correspondentes |
| Enviar valor inválido à API | Erro uniforme e compreensível |
