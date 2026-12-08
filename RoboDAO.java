
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

public class RoboDAO {

    public void criarTabela() throws SQLException {
        String sql = """
            CREATE TABLE IF NOT EXISTS robo (
                codigo INT PRIMARY KEY,
                nome VARCHAR(100) NOT NULL,
                ataque INT NOT NULL,
                defesa INT NOT NULL,
                energia INT NOT NULL DEFAULT 100,
                vitorias INT NOT NULL DEFAULT 0,
                derrotas INT NOT NULL DEFAULT 0,
                empate INT NOT NULL DEFAULT 0,
                pontos INT NOT NULL DEFAULT 0,
                tipo VARCHAR(20) NOT NULL,
                CHECK (codigo > 0),
                CHECK (ataque BETWEEN 10 AND 30),
                CHECK (defesa BETWEEN 0 AND 20),
                CHECK (energia BETWEEN 0 AND 100),
                CHECK (vitorias >= 0),
                CHECK (derrotas >= 0),
                CHECK (empate >= 0),
                CHECK (pontos >= 0),
                CHECK (tipo IN ('Ofensivo', 'Defensivo', 'Equilibrado'))
            )
            """;

        try (Connection con = Conexao.conectar();
             PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.executeUpdate();
        }
    }

    public boolean inserir(Robo robo) throws SQLException {
        String sql = """
            INSERT INTO robo
            (codigo, nome, ataque, defesa, energia, vitorias,
             derrotas, empate, pontos, tipo)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            """;

        try (Connection con = Conexao.conectar();
             PreparedStatement stmt = con.prepareStatement(sql)) {

            preencherParametros(stmt, robo);
            return stmt.executeUpdate() == 1;
        }
    }

    public Robo buscarPorCodigo(int codigo) throws SQLException {
        String sql = "SELECT * FROM robo WHERE codigo = ?";

        try (Connection con = Conexao.conectar();
             PreparedStatement stmt = con.prepareStatement(sql)) {

            stmt.setInt(1, codigo);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return reconstruirRobo(rs);
                }
            }
        }

        return null;
    }

    public ArrayList<Robo> listar() throws SQLException {
        ArrayList<Robo> robos = new ArrayList<>();
        String sql = "SELECT * FROM robo ORDER BY codigo";

        try (Connection con = Conexao.conectar();
             PreparedStatement stmt = con.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                robos.add(reconstruirRobo(rs));
            }
        }

        return robos;
    }

    public boolean atualizar(Robo robo) throws SQLException {
        String sql = """
            UPDATE robo
            SET nome = ?, ataque = ?, defesa = ?, energia = ?,
                vitorias = ?, derrotas = ?, empate = ?, pontos = ?, tipo = ?
            WHERE codigo = ?
            """;

        try (Connection con = Conexao.conectar();
             PreparedStatement stmt = con.prepareStatement(sql)) {

            stmt.setString(1, robo.getNome());
            stmt.setInt(2, robo.getAtaque());
            stmt.setInt(3, robo.getDefesa());
            stmt.setInt(4, robo.getEnergia());
            stmt.setInt(5, robo.getVitorias());
            stmt.setInt(6, robo.getDerrotas());
            stmt.setInt(7, robo.getEmpate());
            stmt.setInt(8, robo.getPontos());
            stmt.setString(9, robo.getTipo());
            stmt.setInt(10, robo.getCodigo());

            return stmt.executeUpdate() == 1;
        }
    }

    public boolean excluir(int codigo) throws SQLException {
        String sql = "DELETE FROM robo WHERE codigo = ?";

        try (Connection con = Conexao.conectar();
             PreparedStatement stmt = con.prepareStatement(sql)) {

            stmt.setInt(1, codigo);
            return stmt.executeUpdate() == 1;
        }
    }

    public void atualizarCombate(Robo robo1, Robo robo2)
            throws SQLException {

        String sql = """
            UPDATE robo
            SET energia = ?, vitorias = ?, derrotas = ?,
                empate = ?, pontos = ?
            WHERE codigo = ?
            """;

        try (Connection con = Conexao.conectar()) {
            con.setAutoCommit(false);

            try (PreparedStatement stmt = con.prepareStatement(sql)) {

                preencherEstadoCombate(stmt, robo1);
                int alterados1 = stmt.executeUpdate();

                if (alterados1 != 1) {
                    throw new SQLException(
                            "Não foi possível atualizar o primeiro robô."
                    );
                }

                preencherEstadoCombate(stmt, robo2);
                int alterados2 = stmt.executeUpdate();

                if (alterados2 != 1) {
                    throw new SQLException(
                            "Não foi possível atualizar o segundo robô."
                    );
                }

                con.commit();

            } catch (SQLException e) {
                try {
                    con.rollback();
                } catch (SQLException erroRollback) {
                    e.addSuppressed(erroRollback);
                }

                throw e;
            }
        }
    }

    private void preencherParametros(
            PreparedStatement stmt, Robo robo) throws SQLException {

        stmt.setInt(1, robo.getCodigo());
        stmt.setString(2, robo.getNome());
        stmt.setInt(3, robo.getAtaque());
        stmt.setInt(4, robo.getDefesa());
        stmt.setInt(5, robo.getEnergia());
        stmt.setInt(6, robo.getVitorias());
        stmt.setInt(7, robo.getDerrotas());
        stmt.setInt(8, robo.getEmpate());
        stmt.setInt(9, robo.getPontos());
        stmt.setString(10, robo.getTipo());
    }

    private void preencherEstadoCombate(
            PreparedStatement stmt, Robo robo) throws SQLException {

        stmt.setInt(1, robo.getEnergia());
        stmt.setInt(2, robo.getVitorias());
        stmt.setInt(3, robo.getDerrotas());
        stmt.setInt(4, robo.getEmpate());
        stmt.setInt(5, robo.getPontos());
        stmt.setInt(6, robo.getCodigo());
    }

    private Robo reconstruirRobo(ResultSet rs) throws SQLException {
        int codigo = rs.getInt("codigo");
        String nome = rs.getString("nome");
        int ataque = rs.getInt("ataque");
        int defesa = rs.getInt("defesa");
        int energia = rs.getInt("energia");
        int vitorias = rs.getInt("vitorias");
        int derrotas = rs.getInt("derrotas");
        int empate = rs.getInt("empate");
        int pontos = rs.getInt("pontos");
        String tipo = rs.getString("tipo");

        switch (tipo) {
            case "Ofensivo":
                return new RoboOfensivo(
                        codigo, nome, ataque, defesa, energia,
                        vitorias, derrotas, empate, pontos
                );

            case "Defensivo":
                return new RoboDefensivo(
                        codigo, nome, ataque, defesa, energia,
                        vitorias, derrotas, empate, pontos
                );

            case "Equilibrado":
                return new RoboEquilibrado(
                        codigo, nome, ataque, defesa, energia,
                        vitorias, derrotas, empate, pontos
                );

            default:
                throw new SQLException("Tipo de robô desconhecido: " + tipo);
        }
    }
}
