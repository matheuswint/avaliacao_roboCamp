
public class RoboEquilibrado extends Robo {

    public RoboEquilibrado(int codigo, String nome, int ataque, int defesa) {
        super(codigo, nome, ataque, defesa);
    }

    public RoboEquilibrado(int codigo, String nome, int ataque, int defesa,
                           int energia, int vitorias, int derrotas,
                           int empate, int pontos) {
        super(codigo, nome, ataque, defesa, energia,
              vitorias, derrotas, empate, pontos);
    }

    @Override
    public String getTipo() {
        return "Equilibrado";
    }
}
