package org.example.dao;

import org.example.model.*;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PecaDAO {

    public boolean buscarPecaPorNome(String nome){
        String query = """
                SELECT nome\s
                FROM Peca
                WHERE nome = ?
                 """;

        try(Connection conn = Conexao.conectar();
            PreparedStatement st = conn.prepareStatement(query)){
            st.setString(1,nome);
            ResultSet rt = st.executeQuery();

            if(rt.next()){
                return true;
            }

        }catch (SQLException e){
            e.printStackTrace();
        }

        return false;
    }


    public void inserirPeca(Peca peca){
        String query = "INSERT INTO Peca (nome, estoque) VALUES (?,?)";

        try(Connection conn = Conexao.conectar();
            PreparedStatement st = conn.prepareStatement(query)){
            st.setString(1, peca.getNome());
            st.setDouble(2,peca.getEstoque());

            st.executeUpdate();

            System.out.println("Peça cadastrada com sucesso! ");

        }catch (SQLException e){
            e.printStackTrace();
        }

    }



    public List<Peca> listarPeca(){
        List<Peca> peca = new ArrayList<>();
        String query = """
                SELECT id
                		,nome
                		, estoque
             
                FROM Peca
               """;

        try(Connection conn =Conexao.conectar();
            PreparedStatement st = conn.prepareStatement(query)){
            ResultSet rt = st.executeQuery();

            while(rt.next()){
                int id = rt.getInt("id");
                String nome = rt.getNString("nome");
                int  estoque = rt.getInt("estoque");


                var pecas = new Peca(id,nome,estoque);
                peca.add(pecas);

            }

        }catch (SQLException e){
            e.printStackTrace();
        }

        return peca;
    }


    public double buscarEstoquePorId(int id){
        String query = "  SELECT estoque  FROM Peca WHERE id = ?  ";


        double quantidade = 0;
        try(Connection conn = Conexao.conectar();
        PreparedStatement st = conn.prepareStatement(query)){
            st.setInt(1,id);


            ResultSet rt = st.executeQuery();

            if(rt.next()){

              quantidade = rt.getDouble("estoque");

            }

        }catch (SQLException e){
            e.printStackTrace();
        }
        return quantidade;
    }


    public void atualizarEstoque(int id , double estoque){
        String query = """
                UPDATE Peca
                SET estoque = ?
                WHERE id = ?""";


        try(Connection conn = Conexao.conectar();
        PreparedStatement st  = conn.prepareStatement(query)){
            st.setDouble(1,estoque);
            st.setInt(2,id);
            st.executeUpdate();


            System.out.println("Estoque da peça ID: " +  id + " atualizado com sucesso!");


        }catch (SQLException e){
            e.printStackTrace();
        }
    }
}
