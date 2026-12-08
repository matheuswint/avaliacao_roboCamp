
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Scanner;

public class Main {

    private static final Scanner scanner = new Scanner(System.in);
    private static final RoboDAO dao = new RoboDAO();
    private static ArrayList<Robo> robos = new ArrayList<>();

    public static void main(String[] args) {
        try {
            dao.criarTabela();
            robos = dao.listar();

            System.out.println("Banco de dados conectado.");
            System.out.println("Robôs carregados: " + robos.size());

            int opcao;

            do {
                exibirMenu();
                opcao = lerInteiro("Escolha uma opção: ");

                try {
                    switch (opcao) {
                        case 0:
                            System.out.println("Encerrando o RoboCamp.");
                            break;

                        case 1:
                            cadastrarRobo();
                            break;

                        case 2:
                            buscarRobo();
                            break;

                        case 3:
                            listarRobos();
                            break;

                        case 4:
                            realizarCombateMenu();
                            break;

                        case 5:
                            recuperarEnergia();
                            break;

                        case 6:
                            excluirRobo();
                            break;

                        case 7:
                            realizarRodadaGeral();
                            break;

                        case 8:
                            exibirClassificacao();
                            break;

                        default:
                            System.out.println("Opção inválida.");
                    }
                } catch (SQLException e) {
                    System.out.println("Erro no banco de dados: " + e.getMessage());
                    recarregarRobos();
                }

            } while (opcao != 0);

        } catch (SQLException e) {
            System.out.println("Não foi possível iniciar o sistema.");
            System.out.println("Verifique o MySQL e a conexão: " + e.getMessage());
        } finally {
            scanner.close();
        }
    }

    private static void exibirMenu() {
        System.out.println("\n========== ROBOCAMP ==========");
        System.out.println("0. Sair");
        System.out.println("1. Cadastrar robô");
        System.out.println("2. Buscar robô por código");
        System.out.println("3. Listar robôs");
        System.out.println("4. Realizar combate");
        System.out.println("5. Recuperar energia");
        System.out.println("6. Excluir robô");
        System.out.println("7. Realizar rodada geral");
        System.out.println("8. Classificação e estatísticas");
        System.out.println("==============================");
    }

    private static int lerInteiro(String mensagem) {
        while (true) {
            System.out.print(mensagem);

            try {
                int valor = Integer.parseInt(scanner.nextLine().trim());
                return valor;
            } catch (NumberFormatException e) {
                System.out.println("Digite um número inteiro válido.");
            }
        }
    }

    private static String lerTexto(String mensagem) {
        while (true) {
            System.out.print(mensagem);
            String texto = scanner.nextLine().trim();

            if (!texto.isEmpty()) {
                return texto;
            }

            System.out.println("O texto não pode ficar vazio.");
        }
    }

    private static Robo buscarNaLista(int codigo) {
        for (Robo robo : robos) {
            if (robo.getCodigo() == codigo) {
                return robo;
            }
        }

        return null;
    }

    private static void cadastrarRobo() throws SQLException {
        System.out.println("\n--- Cadastro de robô ---");

        int codigo = lerInteiro("Código: ");

        if (codigo <= 0) {
            System.out.println("O código deve ser positivo.");
            return;
        }

        if (dao.buscarPorCodigo(codigo) != null) {
            System.out.println("Já existe um robô com esse código.");
            return;
        }

        String nome = lerTexto("Nome: ");

        int ataque = lerInteiro("Ataque (10 a 30): ");
        if (ataque < 10 || ataque > 30) {
            System.out.println("Ataque inválido.");
            return;
        }

        int defesa = lerInteiro("Defesa (0 a 20): ");
        if (defesa < 0 || defesa > 20) {
            System.out.println("Defesa inválida.");
            return;
        }

        System.out.println("Tipo de robô:");
        System.out.println("1. Ofensivo");
        System.out.println("2. Defensivo");
        System.out.println("3. Equilibrado");

        int tipo = lerInteiro("Escolha: ");

        Robo robo;

        switch (tipo) {
            case 1:
                robo = new RoboOfensivo(codigo, nome, ataque, defesa);
                break;
            case 2:
                robo = new RoboDefensivo(codigo, nome, ataque, defesa);
                break;
            case 3:
                robo = new RoboEquilibrado(codigo, nome, ataque, defesa);
                break;
            default:
                System.out.println("Tipo inválido.");
                return;
        }

        if (dao.inserir(robo)) {
            robos.add(robo);
            System.out.println("Robô cadastrado com sucesso!");
        } else {
            System.out.println("O robô não foi cadastrado.");
        }
    }

    private static void buscarRobo() throws SQLException {
        int codigo = lerInteiro("Código do robô: ");
        Robo robo = dao.buscarPorCodigo(codigo);

        if (robo == null) {
            System.out.println("Robô não encontrado.");
        } else {
            robo.exibirDados();
        }
    }

    private static void listarRobos() throws SQLException {
        robos = dao.listar();

        if (robos.isEmpty()) {
            System.out.println("Nenhum robô cadastrado.");
            return;
        }

        for (Robo robo : robos) {
            robo.exibirDados();
        }
    }

    private static void recuperarEnergia() throws SQLException {
        int codigo = lerInteiro("Código do robô: ");
        Robo robo = dao.buscarPorCodigo(codigo);

        if (robo == null) {
            System.out.println("Robô não encontrado.");
            return;
        }

        int quantidade = lerInteiro("Quantidade de energia para recuperar (múltiplo de 10): ");

        if (!robo.recuperarEnergia(quantidade)) {
            System.out.println("Não foi possível recuperar a energia.");
            return;
        }

        if (dao.atualizar(robo)) {
            atualizarNaLista(robo);
            System.out.println("Energia recuperada e salva no banco!");
            System.out.println("Energia atual: " + robo.getEnergia());
        } else {
            recarregarRobos();
            System.out.println("A recuperação não foi salva.");
        }
    }

    private static void excluirRobo() throws SQLException {
        int codigo = lerInteiro("Código do robô que deseja excluir: ");

        Robo robo = dao.buscarPorCodigo(codigo);

        if (robo == null) {
            System.out.println("Robô não encontrado.");
            return;
        }

        robo.exibirDados();

        String confirmacao = lerTexto("Confirma a exclusão? (S/N): ");

        if (confirmacao.equalsIgnoreCase("S")) {
            if (dao.excluir(codigo)) {
                robos.removeIf(r -> r.getCodigo() == codigo);
                System.out.println("Robô excluído com sucesso.");
            } else {
                System.out.println("Não foi possível excluir o robô.");
            }
        } else {
            System.out.println("Exclusão cancelada.");
        }
    }

    private static void realizarCombateMenu() throws SQLException {
        int codigo1 = lerInteiro("Código do primeiro robô: ");
        int codigo2 = lerInteiro("Código do segundo robô: ");

        if (codigo1 == codigo2) {
            System.out.println("Os robôs precisam ser diferentes.");
            return;
        }

        Robo robo1 = dao.buscarPorCodigo(codigo1);
        Robo robo2 = dao.buscarPorCodigo(codigo2);

        if (robo1 == null || robo2 == null) {
            System.out.println("Um ou ambos os robôs não foram encontrados.");
            return;
        }

        realizarCombate(robo1, robo2);
    }

    private static boolean realizarCombate(Robo robo1, Robo robo2) {
        if (!robo1.estaDisponivel() || !robo2.estaDisponivel()) {
            System.out.println("Os dois robôs precisam ter pelo menos 30 de energia.");
            return false;
        }

        Robo primeiro;
        Robo segundo;

        if (robo1.getPontos() < robo2.getPontos()) {
            primeiro = robo1;
            segundo = robo2;
        } else if (robo2.getPontos() < robo1.getPontos()) {
            primeiro = robo2;
            segundo = robo1;
        } else if (robo1.getCodigo() < robo2.getCodigo()) {
            primeiro = robo1;
            segundo = robo2;
        } else {
            primeiro = robo2;
            segundo = robo1;
        }

        System.out.println("\nComeça atacando: " + primeiro.getNome());

        for (int rodada = 1; rodada <= 5; rodada++) {
            System.out.println("\n--- Rodada " + rodada + " ---");

            int dano = primeiro.calcularDano(segundo, rodada);
            segundo.receberDano(dano);

            System.out.println(primeiro.getNome() + " causa " + dano
                    + " de dano em " + segundo.getNome());

            if (segundo.getEnergia() == 0) {
                break;
            }

            dano = segundo.calcularDano(primeiro, rodada);
            primeiro.receberDano(dano);

            System.out.println(segundo.getNome() + " causa " + dano
                    + " de dano em " + primeiro.getNome());

            if (primeiro.getEnergia() == 0) {
                break;
            }
        }

        System.out.println("\n--- Resultado final ---");

        if (primeiro.getEnergia() == 0) {
            segundo.registrarVitoria();
            primeiro.registrarDerrota();
            System.out.println("Vencedor: " + segundo.getNome());

        } else if (segundo.getEnergia() == 0) {
            primeiro.registrarVitoria();
            segundo.registrarDerrota();
            System.out.println("Vencedor: " + primeiro.getNome());

        } else if (primeiro.getEnergia() > segundo.getEnergia()) {
            primeiro.registrarVitoria();
            segundo.registrarDerrota();
            System.out.println("Vencedor: " + primeiro.getNome());

        } else if (segundo.getEnergia() > primeiro.getEnergia()) {
            segundo.registrarVitoria();
            primeiro.registrarDerrota();
            System.out.println("Vencedor: " + segundo.getNome());

        } else {
            primeiro.registrarEmpate();
            segundo.registrarEmpate();
            System.out.println("O combate terminou empatado.");
        }

        try {
            dao.atualizarCombate(primeiro, segundo);

            atualizarNaLista(primeiro);
            atualizarNaLista(segundo);

            System.out.println("Resultado salvo no banco de dados.");
            return true;

        } catch (SQLException e) {
            System.out.println("Falha ao salvar o combate: " + e.getMessage());
            System.out.println("As alterações em memória serão descartadas.");

            recarregarRobos();
            return false;
        }
    }

    private static void realizarRodadaGeral() throws SQLException {
        robos = dao.listar();

        if (robos.size() < 2) {
            System.out.println("São necessários pelo menos dois robôs.");
            return;
        }

        System.out.println("\n--- Rodada geral ---");

        boolean houveFolga = false;

        for (int i = 0; i < robos.size(); i++) {
            for (int j = i + 1; j < robos.size(); j++) {

                Robo robo1 = robos.get(i);
                Robo robo2 = robos.get(j);

                System.out.println("\nCombate: " + robo1.getNome()
                        + " x " + robo2.getNome());

                realizarCombate(robo1, robo2);

                // Cada combate é salvo em sua própria transação.
                robos = dao.listar();
            }
        }

        // Quando há quantidade ímpar, o último robô recebe a folga.
        if (robos.size() % 2 != 0) {
            Robo folguista = robos.get(robos.size() - 1);

            folguista.registrarPontoFolga();

            if (dao.atualizar(folguista)) {
                atualizarNaLista(folguista);
                houveFolga = true;
            } else {
                recarregarRobos();
                System.out.println("Não foi possível registrar o ponto de folga.");
                return;
            }
        }

        System.out.println("\nRodada geral finalizada.");

        if (houveFolga) {
            System.out.println("O robô que ficou de folga recebeu um ponto.");
        }
    }

    private static void exibirClassificacao() throws SQLException {
        robos = dao.listar();

        if (robos.isEmpty()) {
            System.out.println("Não há robôs cadastrados.");
            return;
        }

        robos.sort(
            Comparator.comparingInt(Robo::getPontos)
                      .reversed()
                      .thenComparing(Comparator.comparingInt(Robo::getVitorias).reversed())
                      .thenComparingInt(Robo::getCodigo)
        );

        System.out.println("\n========== CLASSIFICAÇÃO ==========");
        System.out.printf("%-8s %-20s %-12s %-10s %-10s %-10s %-8s%n",
                "Código", "Nome", "Tipo", "Vitórias",
                "Derrotas", "Empates", "Pontos");

        for (Robo robo : robos) {
            System.out.printf("%-8d %-20s %-12s %-10d %-10d %-10d %-8d%n",
                    robo.getCodigo(),
                    robo.getNome(),
                    robo.getTipo(),
                    robo.getVitorias(),
                    robo.getDerrotas(),
                    robo.getEmpate(),
                    robo.getPontos());
        }
    }

    private static void atualizarNaLista(Robo atualizado) {
        for (int i = 0; i < robos.size(); i++) {
            if (robos.get(i).getCodigo() == atualizado.getCodigo()) {
                robos.set(i, atualizado);
                return;
            }
        }

        robos.add(atualizado);
    }

    private static void recarregarRobos() {
        try {
            robos = dao.listar();
        } catch (SQLException e) {
            System.out.println("Não foi possível recarregar os robôs: "
                    + e.getMessage());
        }
    }
}
