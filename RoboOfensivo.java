
public class RoboOfensivo extends Robo {

    public RoboOfensivo(int codigo, String nome, int ataque, int defesa) {
        super(codigo, nome, ataque, defesa);
    }

    public RoboOfensivo(int codigo, String nome, int ataque, int defesa,
                        int energia, int vitorias, int derrotas,
                        int empate, int pontos) {
        super(codigo, nome, ataque, defesa, energia,
              vitorias, derrotas, empate, pontos);
    }

    @Override
    public String getTipo() {
        return "Ofensivo";
    }

    @Override
    public int getAtaqueEfetivo() {
        return getAtaque() + 5;
    }
}
