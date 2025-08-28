package org.example.dao;

import org.example.model.Maquina;
import org.example.model.Tecnico;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class TecnicoDAO {



    public boolean buscarTecnicoPorNome(String nome){
        String query = """
                SELECT nome
                FROM Tecnico
                WHERE nome = ?
               """;


        try(Connection conn = Conexao.conectar();
            PreparedStatement st = conn.prepareStatement(query)){
            st.setString(1, nome);

            ResultSet rt = st.executeQuery();

            if(rt.next()){
                return true;
            }

        }catch (SQLException e){
            e.printStackTrace();
        }

        return false;
    }

    public void inserirTecnico(Tecnico tecnico){
        String query = "INSERT INTO Tecnico (nome, especialidade) VALUES (?,?)";

        try(Connection conn = Conexao.conectar();
            PreparedStatement st = conn.prepareStatement(query)){
            st.setString(1, tecnico.getNome());
            st.setString(2,tecnico.getEspecialidade());

            st.executeUpdate();

            System.out.println("Técnico cadastrada com sucesso! ");

        }catch (SQLException e){
            e.printStackTrace();
        }

    }

    public List<Tecnico> listarTecnico(){
        List<Tecnico> tecnicos = new ArrayList<>();
        String query = """
                SELECT id
                    ,nome
                	,especialidade
                    FROM Tecnico
                    """;

        try(Connection conn = Conexao.conectar();
            PreparedStatement st = conn.prepareStatement(query)){
            ResultSet rt = st.executeQuery();


            while(rt.next()){
                int id = rt.getInt("id");
                String nome = rt.getString("nome");
                String especialidade = rt.getString("especialidade");


                var tecnico = new Tecnico(id,nome,especialidade);
                tecnicos.add(tecnico);
            }
        }catch (SQLException e){
            e.printStackTrace();
        }
        return tecnicos;
    }



}
