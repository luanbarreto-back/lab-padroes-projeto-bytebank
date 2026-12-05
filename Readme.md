# Lab Padrões de Projeto - ByteBank

Projeto em Java puro aplicando padrões de projeto no contexto de operações bancárias.

## Padrões aplicados
- **Singleton** (`AuditLog`): garante uma única instância do log de operações.
- **Strategy** (`TaxaStrategy`): taxa de saque diferente por tipo de conta, sem `if/else` espalhado.
- **Factory** (`ContaFactory`): centraliza a criação da conta com a estratégia correta.
- **Chain of Responsibility** (`Validador`): validações do saque encadeadas (valor positivo, limite e saldo).

## Como rodar
```bash
javac Main.java
java Main
```

## Tecnologias
Java 17+