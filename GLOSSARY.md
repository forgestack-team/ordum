# Ordum

Aplicação de controle financeiro pessoal: contas, lançamentos e transferências, com visão do que já aconteceu e do que ainda vai acontecer no mês.

## Linguagem

**Conta**:
Lugar onde o dinheiro da pessoa está guardado (banco, poupança ou dinheiro em mãos). Tem nome, instituição, tipo, saldo inicial e data de referência.
_Avoid_: Carteira (como sinônimo de qualquer conta), patrimônio

**Tipo de conta**:
Classificação da conta em Corrente, Poupança ou Dinheiro.
_Avoid_: Categoria (reservado para classificar lançamentos), Investimento (fora do MVP)

**Instituição**:
Nome do banco ou emissor onde a conta existe (ex.: Nubank, Inter).
_Avoid_: Banco

**Saldo inicial**:
Quanto a conta tinha na data de referência. Não é receita nem despesa.
_Avoid_: Lançamento inicial, depósito inicial

**Data de referência**:
Dia a partir do qual a conta passa a aceitar lançamentos.
_Avoid_: Data de abertura

**Saldo atual**:
Saldo inicial da conta somado aos lançamentos confirmados e aos efeitos das transferências realizadas.
_Avoid_: Saldo real

**Lançamento de ajuste**:
Lançamento que corrige o saldo atual de uma conta para o valor que a pessoa informa. É a única forma de mudar o saldo atual: o saldo inicial e a data de referência não são editados depois do cadastro.
_Avoid_: Editar saldo, correção de saldo inicial

**Saldo geral**:
Soma dos saldos atuais de todas as contas, inclusive as ocultas do Dashboard.
_Avoid_: Patrimônio, patrimônio total

**Saldo previsto**:
Saldo atual acrescido dos lançamentos pendentes (receitas somam, despesas subtraem) até uma data escolhida.
_Avoid_: Projeção

**Visível no Dashboard**:
Escolha da pessoa por conta que define se ela aparece no Dashboard. Não altera o saldo geral.
_Avoid_: Fora do total, somar no patrimônio

## Relações

- Uma **Conta** tem um **Saldo inicial** e uma **Data de referência**
- O **Saldo geral** soma o **Saldo atual** de todas as **Contas**
- Ocultar uma **Conta** do Dashboard não a remove do **Saldo geral**
