# Ordum

Controle de finanças pessoais. Este glossário fixa os termos do negócio; entre parênteses, o nome usado no código.

## Contas e saldos

**Conta** (`Account`):
Um lugar onde a pessoa guarda dinheiro, como uma conta bancária, uma poupança ou a carteira.
_Evitar_: banco, usuário, login

**Instituição**:
Onde o dinheiro da **Conta** está. Para dinheiro em espécie, é a carteira ou o dinheiro físico.
_Evitar_: banco

**Tipo de conta** (`AccountType`):
Classificação da **Conta**: corrente, poupança ou dinheiro.

**Saldo inicial**:
Quanto havia na **Conta** quando ela passou a ser controlada pelo Ordum. Não é receita.

**Data de referência**:
O dia ao qual o **Saldo inicial** se refere.

**Saldo atual**:
O **Saldo inicial** de uma **Conta** somado aos efeitos do que já foi realizado nela.
_Evitar_: saldo real

**Saldo previsto**:
O **Saldo atual** considerando também as pendências até uma data escolhida.

**Saldo geral**:
A soma dos saldos de todas as **Contas**. Aparece nos relatórios.
_Evitar_: saldo consolidado

**Saldo do painel**:
A soma dos saldos apenas das **Contas** marcadas como visíveis. Aparece no dashboard.
_Evitar_: saldo geral, saldo total

## Lançamentos

**Lançamento** (`Transaction`):
Uma **Receita** ou uma **Despesa** de uma **Conta**, classificada em uma **Categoria**.
_Evitar_: transação, movimentação

**Receita** (`INCOME`):
Dinheiro que entra em uma **Conta** vindo de fora.
_Evitar_: entrada, ganho

**Despesa** (`EXPENSE`):
Dinheiro que sai de uma **Conta** para fora.
_Evitar_: saída, gasto

**Categoria** (`Category`):
Classificação de um **Lançamento**, própria de receitas ou de despesas, como Salário ou Moradia.

**Pendente** (`PENDING`):
**Lançamento** ainda não pago ou não recebido.
_Evitar_: previsto, em aberto

**Confirmado** (`CONFIRMED`):
**Lançamento** que a pessoa declarou como pago ou recebido.
_Evitar_: concluído, realizado, quitado

**Atrasado**:
**Lançamento** **Pendente** cuja **Data prevista** já passou. É uma leitura do pendente, não uma situação à parte.

**Data prevista**:
O dia em que se espera pagar ou receber.
_Evitar_: vencimento

**Data efetiva**:
O dia em que o pagamento ou o recebimento aconteceu.

**Meio de pagamento** (`PaymentMethod`):
Como o dinheiro foi pago ou recebido: dinheiro, Pix ou cartão.

**Remetente ou destinatário** (`counterparty`):
Quem paga uma **Receita** ou quem recebe uma **Despesa**.

## Transferências e recorrências

**Transferência** (`Transfer`):
Dinheiro que sai de uma **Conta** e entra em outra da mesma pessoa. Não é **Receita** nem **Despesa**.

**Série** (`Recurrence`):
Um **Lançamento** que se repete todo mês, continuamente ou por uma quantidade definida de vezes.
_Evitar_: parcelamento

**Ocorrência**:
Cada **Lançamento** gerado por uma **Série**.
_Evitar_: parcela
