import java.util.ArrayList;
import java.util.List;

public class Main {

  
    static class AuditLog {
        private static AuditLog instance;
        private final List<String> registros = new ArrayList<>();

        private AuditLog() {}

        static synchronized AuditLog getInstance() {
            if (instance == null) {
                instance = new AuditLog();
            }
            return instance;
        }

        void registrar(String mensagem) {
            registros.add(mensagem);
            System.out.println("[LOG] " + mensagem);
        }
    }

   
    interface TaxaStrategy {
        double calcular(double valor);
    }

    static class TaxaCorrente implements TaxaStrategy {
        public double calcular(double valor) {
            return valor * 0.01; // 1% por saque
        }
    }

    static class TaxaPoupanca implements TaxaStrategy {
        public double calcular(double valor) {
            return 0; // sem taxa
        }
    }

   
    static class Conta {
        private double saldo;
        private final String tipo;
        private final TaxaStrategy taxa;

        Conta(String tipo, double saldo, TaxaStrategy taxa) {
            this.tipo = tipo;
            this.saldo = saldo;
            this.taxa = taxa;
        }

        double getSaldo() { return saldo; }
        String getTipo() { return tipo; }
        double calcularTaxa(double valor) { return taxa.calcular(valor); }

        void sacar(double valor) {
            saldo -= valor + calcularTaxa(valor);
        }
    }

    static class ContaFactory {
        static Conta criar(String tipo, double saldoInicial) {
            switch (tipo.toUpperCase()) {
                case "CORRENTE":
                    return new Conta("CORRENTE", saldoInicial, new TaxaCorrente());
                case "POUPANCA":
                    return new Conta("POUPANCA", saldoInicial, new TaxaPoupanca());
                default:
                    throw new IllegalArgumentException("Tipo de conta invalido: " + tipo);
            }
        }
    }

 
    static abstract class Validador {
        private Validador proximo;

        Validador setProximo(Validador proximo) {
            this.proximo = proximo;
            return proximo;
        }

        void validar(Conta conta, double valor) {
            verificar(conta, valor);
            if (proximo != null) {
                proximo.validar(conta, valor);
            }
        }

        protected abstract void verificar(Conta conta, double valor);
    }

    static class ValidadorValorPositivo extends Validador {
        protected void verificar(Conta conta, double valor) {
            if (valor <= 0) {
                throw new IllegalArgumentException("Valor invalido");
            }
        }
    }

    static class ValidadorLimite extends Validador {
        protected void verificar(Conta conta, double valor) {
            if (valor > 5000) {
                throw new IllegalArgumentException("Valor acima do limite por saque");
            }
        }
    }

    static class ValidadorSaldo extends Validador {
        protected void verificar(Conta conta, double valor) {
            if (valor + conta.calcularTaxa(valor) > conta.getSaldo()) {
                throw new IllegalArgumentException("Saldo insuficiente");
            }
        }
    }


    static void sacar(Conta conta, double valor) {
        Validador cadeia = new ValidadorValorPositivo();
        cadeia.setProximo(new ValidadorLimite()).setProximo(new ValidadorSaldo());

        AuditLog log = AuditLog.getInstance();
        try {
            cadeia.validar(conta, valor);
            conta.sacar(valor);
            log.registrar(conta.getTipo() + ": saque de " + valor + " OK. Saldo: " + conta.getSaldo());
        } catch (IllegalArgumentException e) {
            log.registrar(conta.getTipo() + ": saque de " + valor + " negado (" + e.getMessage() + ")");
        }
    }

    public static void main(String[] args) {
        Conta corrente = ContaFactory.criar("CORRENTE", 1000);
        Conta poupanca = ContaFactory.criar("POUPANCA", 1000);

        sacar(corrente, 100);   // taxa de 1%
        sacar(poupanca, 100);   // sem taxa
        sacar(corrente, -5);    // valor invalido
        sacar(corrente, 6000);  // acima do limite
        sacar(poupanca, 2000);  // saldo insuficiente
    }
}