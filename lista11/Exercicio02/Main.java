import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Lista 11 - Questão 2: Demonstração experimental de avaliação tardia (lazy evaluation) em Streams.
 *
 * Respostas às perguntas da questão:
 *
 * a) O que acontece quando não existe uma operação terminal?
 *    Nada é impresso pelo filter() e nenhum elemento da Stream é processado.
 *    O pipeline apenas define a cadeia de operações intermediárias, mas não inicia a execução.
 *
 * b) O que acontece quando uma operação terminal é acrescentada?
 *    A Stream passa a ser consumida: cada elemento da lista percorre o pipeline,
 *    imprimindo "Filtrando: <número>" dentro do filter() e, para os elementos que
 *    atendem ao predicado (n > 20), imprimindo o resultado no forEach(System.out::println).
 *
 * c) Quantas vezes o código dentro do filter() é executado em cada situação?
 *    - Sem operação terminal: 0 vezes.
 *    - Com operação terminal (.forEach): 5 vezes (uma vez para cada um dos 5 elementos da lista).
 *
 * d) Por que isso acontece?
 *    Operações intermediárias em Java Streams (como filter(), map(), etc.) utilizam
 *    avaliação tardia (lazy evaluation). Elas apenas constroem e encadeiam a descrição do
 *    pipeline, retornando uma nova Stream sem percorrer a fonte de dados.
 *    A execução real só é disparada quando uma operação terminal (como forEach(), collect(),
 *    count(), etc.) é invocada, momento em que os elementos são puxados sob demanda pelo pipeline.
 */
public class Main {
    public static void main(String[] args) {
        List<Integer> numeros = List.of(10, 20, 30, 40, 50);

        // =====================================================================
        // SITUAÇÃO 1: Pipeline SEM operação terminal
        // =====================================================================
        System.out.println("=== Situação 1: Sem operação terminal ===");
        AtomicInteger execucoesSemTerminal = new AtomicInteger(0);

        // Apenas cria a Stream com filter(), sem invocar nenhuma operação terminal.
        // Por causa da avaliação tardia (lazy evaluation), o lambda do filter() NÃO executa.
        numeros.stream()
                .filter(n -> {
                    execucoesSemTerminal.incrementAndGet();
                    System.out.println("Filtrando: " + n);
                    return n > 20;
                });

        System.out.println("Execuções do filter() sem operação terminal: " + execucoesSemTerminal.get());

        // =====================================================================
        // SITUAÇÃO 2: Pipeline COM operação terminal (.forEach)
        // =====================================================================
        System.out.println("\n=== Situação 2: Com operação terminal (.forEach) ===");
        AtomicInteger execucoesComTerminal = new AtomicInteger(0);

        // Ao acrescentar a operação terminal forEach(), o pipeline é efetivamente executado.
        // Cada elemento é processado sob demanda: filter() roda 5 vezes (10, 20, 30, 40, 50)
        // e apenas os que passam no filtro (30, 40, 50) chegam ao System.out::println.
        numeros.stream()
                .filter(n -> {
                    execucoesComTerminal.incrementAndGet();
                    System.out.println("Filtrando: " + n);
                    return n > 20;
                })
                .forEach(System.out::println);

        System.out.println("Execuções do filter() com operação terminal: " + execucoesComTerminal.get());
    }
}
