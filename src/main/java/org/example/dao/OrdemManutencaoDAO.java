package org.example.dao;

import org.example.model.Maquina;
import org.example.model.OrdemManutencao;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class OrdemManutencaoDAO {

    public void inserirOrdem(OrdemManutencao ordem){
        String query = """
                    INSERT INTO OrdemManutencao
                    (idMaquina, idTecnico, dataSolicitacao, status) 
                    VALUES (?,?,?,?)""";

        try(Connection conn = Conexao.conectar();
            PreparedStatement st = conn.prepareStatement(query)){
            st.setInt(1, ordem.getIdMaquina());
            st.setInt(2, ordem.getIdTecnico());
            st.setDate(3, Date.valueOf(ordem.getDataSolicitacao()));
            st.setString(4, ordem.getStatus());
            st.executeUpdate();

            System.out.println("ordem cadastrada com sucesso! ");

        }catch (SQLException e){
            e.printStackTrace();

            throw  new RuntimeException();
        }

    }


    public List<OrdemManutencao> listarOrdensManutencaoPendente(){
        List<OrdemManutencao> ordens = new ArrayList<>();
        String query = """
                SELECT id
                		,idMaquina
                		, idTecnico
                       , dataSolicitacao
                        ,status
                FROM OrdemManutencao
                WHERE status = 'PENDENTE'""";

        try(Connection conn =Conexao.conectar();
        PreparedStatement st = conn.prepareStatement(query)){
            ResultSet rt = st.executeQuery();

            while(rt.next()){
                int id = rt.getInt("id");
                int idMaquina = rt.getInt("idMaquina");
                int idTecnico = rt.getInt("idTecnico");
                Date dataSolicitacao = rt.getDate("dataSolicitacao");
                String status = rt.getString("status");


                var  ordem = new OrdemManutencao(id,idMaquina,idTecnico, dataSolicitacao.toLocalDate(),status);
                ordens.add(ordem);

            }

        }catch (SQLException e){
            e.printStackTrace();
        }

        return ordens;
    }

    public void atualizarStatusOrdem(int idOrdem){
        String query = """
                UPDATE OrdemManutencao
                SET status = 'EXECUTADA'
                WHERE id = ?
                 """;

        try(Connection conn = Conexao.conectar();
        PreparedStatement st = conn.prepareStatement(query)){

            st.setInt(1,idOrdem);
            st.executeUpdate();

            System.out.println("Ordem de manutenção "  + idOrdem + " atualizado para ");

        }catch (SQLException e){
            e.printStackTrace();
        }
    }

}
