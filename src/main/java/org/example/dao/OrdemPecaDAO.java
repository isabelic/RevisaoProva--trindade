package org.example.dao;

import org.example.model.OrdemManutencao;
import org.example.model.OrdemPeca;
import org.example.model.Peca;

import java.awt.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class OrdemPecaDAO {

    public void inserirOrdem(OrdemPeca ordemPeca) {
        String sql = "INSERT INTO OrdemPeca (idOrdem, idPeca, quantidade) VALUES (?, ?, ?)";

        try (Connection conn = Conexao.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, ordemPeca.getIdOrdem());
            stmt.setInt(2, ordemPeca.getIdPeca());
            stmt.setDouble(3, ordemPeca.getQuantidade());

            stmt.executeUpdate();
            System.out.println("Peça associada à ordem com sucesso!");

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }



    public static boolean verificarOrdemEPeca(int idOrdem, int idPeca){
        String query = """
                SELECT COUNT(0) as contagem
                FROM OrdemPeca
                WHERE idOrdem = ?
                AND idPeca = ?""";


        try(Connection conn = Conexao.conectar();
            PreparedStatement st = conn.prepareStatement(query)){


            st.setInt(1,idOrdem);
            st.setInt(2,idPeca);


            ResultSet rt = st.executeQuery();

            if(rt.next()){
                int contagem = rt.getInt("contagem");
                if(contagem >= 0){
                    return  true;
                }

            }

        }catch (SQLException e){
             e.printStackTrace();
        }
        return false;

    }


    public List<OrdemPeca> buscarOrdemPecaPorIdOrdemManutencao(int idOrdem){
            List<OrdemPeca> ordens = new ArrayList<>();
            String query = """
                SELECT idOrdem
                		,idPeca
                		, quantidade
                FROM OrdemPeca
                WHERE idOrdem = ? """;

            try(Connection conn =Conexao.conectar();
                PreparedStatement st = conn.prepareStatement(query)){

                st.setInt(1,idOrdem);
                ResultSet rt = st.executeQuery();

                while(rt.next()){
                    int idOrdemNew = rt.getInt("idOrdem");
                    int  idPeca = rt.getInt("idPeca");
                   Double quantidade = rt.getDouble("quantidade");

                    var  ordem = new OrdemPeca(idOrdemNew, idPeca, quantidade);
                    ordens.add(ordem);

                }

            }catch (SQLException e){
                e.printStackTrace();
            }

            return ordens;
        }


}
