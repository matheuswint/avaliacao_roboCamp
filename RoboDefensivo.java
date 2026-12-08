
public class RoboDefensivo extends Robo {

    public RoboDefensivo(int codigo, String nome, int ataque, int defesa) {
        super(codigo, nome, ataque, defesa);
    }

    public RoboDefensivo(int codigo, String nome, int ataque, int defesa,
                         int energia, int vitorias, int derrotas,
                         int empate, int pontos) {
        super(codigo, nome, ataque, defesa, energia,
              vitorias, derrotas, empate, pontos);
    }

    @Override
    public String getTipo() {
        return "Defensivo";
    }

    @Override
    public int ajustarDanoRecebido(int dano) {
        int reduzido = dano - 3;

        if (reduzido < 2) {
            reduzido = 2;
        }

        return reduzido;
    }
}
