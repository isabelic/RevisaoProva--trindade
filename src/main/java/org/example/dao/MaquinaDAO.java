package org.example.dao;

import org.example.model.Maquina;


import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class MaquinaDAO {

    public boolean buscarMaquinaPorSetor(Maquina maquina){
        String query = """
                SELECT nome\s
                FROM Maquina
                WHERE nome = ?
                AND setor = ? """;

        try(Connection conn = Conexao.conectar();
            PreparedStatement st = conn.prepareStatement(query)){
            st.setString(1,maquina.getNome());
            st.setString(2, maquina.getSetor());


            ResultSet rt = st.executeQuery();

            if(rt.next()){
                return true;
            }

        }catch (SQLException e){
            e.printStackTrace();
        }

        return false;
    }





    public void inserirMaquina(Maquina maquina){
        String query = "INSERT INTO Maquina (nome, setor, status) VALUES (?,?,?)";

        try(Connection conn = Conexao.conectar();
        PreparedStatement st = conn.prepareStatement(query)){
            st.setString(1, maquina.getNome());
            st.setString(2, maquina.getSetor());
            st.setString(3, maquina.getStatus());
            st.executeUpdate();

            System.out.println("Máquina cadastrada com sucesso! ");

        }catch (SQLException e){
            e.printStackTrace();
        }

    }


    public List<Maquina> listarMaquinasOperacional(){
        List<Maquina> maquinas = new ArrayList<>();
        //listar maquinas com status operacional
        String query = """
                SELECT id
                    ,nome
                	,setor
                    ,status
                    FROM Maquina
                    WHERE status = 'OPERACIONAL'""";

        try(Connection conn = Conexao.conectar();
        PreparedStatement st = conn.prepareStatement(query)){
            ResultSet rt = st.executeQuery();


            while(rt.next()){
                int id = rt.getInt("id");
                String nome = rt.getString("nome");
                String setor = rt.getString("setor");
                String status = rt.getString("status");

                var maquina = new Maquina(id,nome,setor,status);
                maquinas.add(maquina);
            }
        }catch (SQLException e){
            e.printStackTrace();
        }
        return maquinas;
    }


    public void atualizarStatus(int id, String status){
        String query = """
                UPDATE Maquina
                SET status = ?
                WHERE id = ? 
                """;


        try(Connection conn = Conexao.conectar();
        PreparedStatement st = conn.prepareStatement(query)){

           st.setString(1,status);
           st.setInt(2,id);
            st.executeUpdate();
            System.out.println("Status da máquina atualizado EM_MANUTENCAO");
        }catch (SQLException e){
            System.out.println("ERRO ao atualizar status da máquina! ");
            e.printStackTrace();
        }
    }

}
