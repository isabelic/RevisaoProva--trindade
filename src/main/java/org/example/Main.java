package org.example;

import org.example.dao.*;
import org.example.model.*;

import java.sql.SQLException;
import java.sql.SQLOutput;
import java.time.LocalDate;
import java.util.*;


//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main {
    static Scanner SC = new Scanner(System.in);

    public static void main(String[] args) {
     inicio();
    }
    static boolean sair = false;
    public  static void inicio(){
        System.out.println("======SISTEMA DE MANUTENÇÃO INDUSTRIAL======");
        System.out.println("1- Cadastrar Máquina");
        System.out.println("2- Cadastrar Técnico");
        System.out.println("3- Cadastrar Peça");
        System.out.println("4- Criar Ordem de Manutenção");
        System.out.println("5- Associar ordem a peça");
        System.out.println("6- Executar manutenção");
        System.out.println("0- Sair");
        System.out.println("Selecione a opção desejada: ");

        int opcao = SC.nextInt();
        SC.nextLine();


        switch(opcao){
            case 1 -> {
                cadastrarMaquina();
            }

            case 2 -> {
                cadastrarTecnico();
            }

            case 3 -> {
                cadastrarPeca();
            }
            case 4 -> {
                criarOrdemManutencao();
            }
            case 5 ->{
                associarPecaOrdem();
            }

            case 6 -> {
                executarManutencao();
            }
            case 0 -> {
                sair = true;
            }
        }

        if(!sair){
            inicio();
        }
    }



    public static void cadastrarMaquina(){

        System.out.println("Digite o nome da Máquina: ");
        String nomeM = SC.nextLine();

        System.out.println("Digite o nome do Setor: ");
        String nomeSetor= SC.nextLine();

         //Validação - Nome e setor obrigatórios
        if(!nomeM.isEmpty() && !nomeSetor.isEmpty()){
            var maquina = new Maquina(nomeM,nomeSetor, "OPERACIONAL");

            var maquinaDAO = new MaquinaDAO();
            boolean maquinaExiste = maquinaDAO.buscarMaquinaPorSetor(maquina);

        //duplicada
            if(!maquinaExiste){
                maquinaDAO.inserirMaquina(maquina);
            } else{
                System.out.println("Máquina já cadastrada no setor!");
            }
        }else{
            System.out.println("Nome da máquina ou setor no informados");
        }

    }

    public static void cadastrarTecnico(){

        System.out.println("Digite o nome do Técnico: ");
        String nomeT = SC.nextLine();

        System.out.println("Digite o nome da Especialidade: ");
        String especialidadeT = SC.nextLine();

        //Validação
        if(!nomeT.isEmpty() && !especialidadeT.isEmpty()){
            var tecnico = new Tecnico(nomeT,especialidadeT);

            var TecnicoDAO = new TecnicoDAO();
            boolean TecnicoExiste = TecnicoDAO.buscarTecnicoPorNome(nomeT);

            //duplicada
            if(!TecnicoExiste){
               TecnicoDAO.inserirTecnico(tecnico);
            } else{
                System.out.println("Técnico já cadastrado! ");
            }
        }else{
            System.out.println("Nome do técnico ou especialidade não informados! ");
        }

    }

    public static void cadastrarPeca(){

        System.out.println("Digite o nome da Peça: ");
        String nomeP = SC.nextLine();

        System.out.println("Digite a quantidade inicial de peças: ");
        int quantPeca = SC.nextInt();
        SC.nextLine();

        //Validação
        if(!nomeP.isEmpty() && quantPeca >= 0 ){
            var peca = new Peca(nomeP,quantPeca);

            var PecaDAO = new PecaDAO();
            boolean pecaExiste = PecaDAO.buscarPecaPorNome(nomeP);

            //duplicada
            if(!pecaExiste){
                PecaDAO.inserirPeca(peca);
            } else{
                System.out.println("Peça já cadastrada! ");
            }
        }else{
            System.out.println("Peça ou estoque insuficiente! ");
        }
    }



    public static void criarOrdemManutencao(){
    List<Integer> opcoesMaquina = new ArrayList<>();
        var maquinaDAO = new MaquinaDAO();


        List<Maquina> maquinas = maquinaDAO.listarMaquinasOperacional();


        for(Maquina maquina: maquinas){
            System.out.println("--- MÁQUINAS ---\n");
            System.out.println("ID: " + maquina.getId());
            System.out.println("NOME MÁQUINA: " + maquina.getNome());
            System.out.println("NOME SETOR: " + maquina.getSetor());
            System.out.println("STATUS: " + maquina.getStatus());
            System.out.println("--------------------\n");

            opcoesMaquina.add(maquina.getId());
        }

        System.out.println("--> Digite o id da máquina para selecionar: ");

        int idMaquina = SC.nextInt();
        SC.nextLine();

        if(opcoesMaquina.contains(idMaquina)){
            List<Integer> opcaoTecnico = new ArrayList<>();

            var TecnicoDAO = new TecnicoDAO();
            List<Tecnico> tecnicos = TecnicoDAO.listarTecnico();

            for(Tecnico tecnico: tecnicos){
                System.out.println("\n--- TÉCNICOS ---\n");
                System.out.println("ID: " + tecnico.getId());
                System.out.println("NOME TÉCNICO: " + tecnico.getNome());
                System.out.println("ESPECIALIDADE: " + tecnico.getEspecialidade());
                System.out.println("--------------------\n");

                opcaoTecnico.add(tecnico.getId());
            }


            System.out.println("--> Digite o id do técnico para selecionar: ");

            int idTecnico = SC.nextInt();
            SC.nextLine();

            if(opcaoTecnico.contains(idTecnico)){
                var ordemDAO = new OrdemManutencaoDAO();
                var ordem = new OrdemManutencao(idMaquina,idTecnico, LocalDate.now(),"PENDENTE");


                try{
                    ordemDAO.inserirOrdem(ordem);
                    maquinaDAO.atualizarStatus(idMaquina, "EM_MANUTENCAO");
                }catch (RuntimeException e){
                    e.printStackTrace();
                }
            }else{
                System.out.println("Opção inválida!");
                criarOrdemManutencao();
            }


        }else{
            System.out.println("Opção inválida!");
            criarOrdemManutencao();
        }



    }


    public static void associarPecaOrdem(){
        var ordemDao = new OrdemManutencaoDAO();
        List<Integer> opcoesMaquinas = new ArrayList<>();
        List<OrdemManutencao> ordens = ordemDao.listarOrdensManutencaoPendente();


        for(OrdemManutencao ordem : ordens){
            System.out.println("\n--- ORDENS ---\n");
            System.out.println("ID ORDEM: " + ordem.getId());
            System.out.println("ID MAQUINA: " + ordem.getIdMaquina());
            System.out.println("ID TECNICO: " + ordem.getIdTecnico());
            System.out.println("DATA SOLICITAÇÃO: " + ordem.getDataSolicitacao());
            System.out.println("STATUS: " + ordem.getStatus());
            System.out.println("--------------------\n");

            opcoesMaquinas.add(ordem.getId());
        }

        System.out.println("Digite o id da ordem pra selecionar: ");
        int idOrdem = SC.nextInt();
        SC.nextLine();


        if(opcoesMaquinas.contains(idOrdem)){
             boolean sair = false;

             while(!sair){
                 var pecaDao = new PecaDAO();
                 List<Integer> opcoesPecas = new ArrayList<>();
                 List<Peca> pecas = pecaDao.listarPeca();

                 var  ordemPecaDAO = new OrdemPecaDAO();

                 for(Peca peca : pecas){

                     if(OrdemPecaDAO.verificarOrdemEPeca(idOrdem,peca.getId()))
                     System.out.println("\n--- PEÇAS ---\n");
                     System.out.println("ID ORDEM: " + peca.getId());
                     System.out.println("NOME: " + peca.getNome());
                     System.out.println("ESTOQUE: " + peca.getEstoque());
                     System.out.println("--------------------\n");

                     opcoesPecas.add(peca.getId());
                 }

                 System.out.println("Digite o id da peca para selecionar: ");
                 int idPeca = SC.nextInt();
                 SC.nextLine();


                 if(opcoesPecas.contains(idPeca)){
                     System.out.println("Digite a quantidade da peça que sera utilizada: ");
                     double quantPeca = SC.nextDouble();
                     SC.nextLine();

                     double quantidadeEstoque = 0;

                     for(Peca peca : pecas){
                         if(idPeca == peca.getId()){
                             quantidadeEstoque = peca.getEstoque();

                         }
                     }

                     if(quantidadeEstoque >= quantPeca){
                         System.out.println("DEU boa!");

                         var ordemPeca = new OrdemPeca(idOrdem, idPeca, quantPeca) ;
                         ordemPecaDAO.inserirOrdem(ordemPeca);


                         System.out.println("Deseja selecionar outra peça? ");
                         System.out.println("1 - Sim ");
                         System.out.println("2 - Não ");
                         int opcaoSair = SC.nextInt();
                         SC.nextLine();

                         if(opcaoSair == 2 ){
                             sair = true;
                         }
                     }else{
                         System.out.println("Estoque insuficiente! ");
                     }

                 }
             }
             }
                  else{
                     System.out.println("Opção Inválida");
                   associarPecaOrdem();
        }

    }
    private static void executarManutencao() {
        var ordemDao = new OrdemManutencaoDAO();
        List<Integer> opcoes = new ArrayList<>();
        // CORRIGIDO: buscar ordens pendentes no DAO
        List<OrdemManutencao> ordens = ordemDao.listarOrdensManutencaoPendente();

        for (OrdemManutencao ordem : ordens) {
            System.out.println("\n--- ORDENS ---\n");
            System.out.println("ID ORDEM: " + ordem.getId());
            System.out.println("ID MAQUINA: " + ordem.getIdMaquina());
            System.out.println("ID TECNICO: " + ordem.getIdTecnico());
            System.out.println("DATA SOLICITAÇÃO: " + ordem.getDataSolicitacao());
            System.out.println("STATUS: " + ordem.getStatus());
            System.out.println("--------------------\n");

            opcoes.add(ordem.getId());
        }

        System.out.println("Digite o id da ordem para selecionar: ");
        int idOrdem = SC.nextInt();
        SC.nextLine();
        Map<Integer, Double> atualizacoes = new HashMap<>();

        var ordemPecaDao = new OrdemPecaDAO();
        var pecaDao = new PecaDAO();

        if (opcoes.contains(idOrdem)) {
            List<OrdemPeca> ordensDePeca = ordemPecaDao.buscarOrdemPecaPorIdOrdemManutencao(idOrdem);

            for (OrdemPeca ordemPeca : ordensDePeca) {
                double estoque = pecaDao.buscarEstoquePorId(ordemPeca.getIdPeca());

                if (estoque >= ordemPeca.getQuantidade()) {
                    atualizacoes.put(ordemPeca.getIdPeca(), estoque - ordemPeca.getQuantidade());
                } else {
                    System.out.println("Estoque insuficiente!");
                    executarManutencao();
                    return;
                }
            }

            for (Map.Entry<Integer, Double> entrada : atualizacoes.entrySet()) {
                pecaDao.atualizarEstoque(entrada.getKey(), entrada.getValue());
            }

            ordemDao.atualizarStatusOrdem(idOrdem);
            var maquinaDao = new MaquinaDAO();

            int idMaquina = 0;
            for (OrdemManutencao ordem : ordens) {
                if (ordem.getId() == idOrdem) {
                    idMaquina = ordem.getIdMaquina();
                }
            }
            maquinaDao.atualizarStatus(idMaquina, "OPERACIONAL");

        } else {
            System.out.println("ID Inválido! ");
            executarManutencao();
        }
    }


}





