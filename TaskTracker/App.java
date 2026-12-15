import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.util.Scanner;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class App {    
    private static final Scanner scanner = new Scanner(System.in);    

    public enum Status {
        PENDENTE,
        EM_ANDAMENTO,
        CONCLUIDA
    }
    public static void main(String[] args) throws Exception {
/*
Inicialize um sistema de controle de versão (por exemplo, Git) para gerenciar seu projeto.

Implementando Recursos
Comece criando uma estrutura básica de CLI para lidar com as entradas do usuário.

Implemente cada funcionalidade uma de cada vez, garantindo que os testes sejam feitos minuciosamente antes de passar para a próxima. Por exemplo, implemente primeiro a funcionalidade de adicionar tarefas, depois a de listar, em seguida a de atualizar, a de marcar como em andamento, etc.

Teste e depuração
Teste cada funcionalidade individualmente para garantir que funcionem conforme o esperado. Verifique o arquivo JSON para confirmar se as tarefas estão sendo armazenadas corretamente.

Corrija quaisquer problemas que surjam durante o desenvolvimento.

Finalizando o Projeto
Garantir que todas as funcionalidades sejam implementadas e testadas.

Limpe seu código e adicione comentários onde necessário.

Escreva um bom arquivo readme sobre como usar a sua CLI do Task Tracker.
*/  
        for (int i = 1; i > 0; i++) {
            Thread.sleep(100);
            Opcoes();
        }
        
    }

    public static void Opcoes() throws IOException{        
       File files = new File("TaskTracker/tarefas.json");
       if (!files.exists()) {
            files.getParentFile().mkdirs();
            files.createNewFile();
            Files.writeString(files.toPath(), "[]");
       };
    System.out.println();
    System.out.println("+==========================================================+");
    System.out.println("|                    TASK TRACKER CLI                     |");
    System.out.println("+==========================================================+");
    System.out.println("| SISTEMA DE GERENCIAMENTO DE TAREFAS                      |");
    System.out.println("+----------------------------------------------------------+");
    System.out.println("| [1] Cadastrar nova tarefa                                |");
    System.out.println("| [2] Atualizar tarefa                                     |");
    System.out.println("| [3] Excluir tarefa                                       |");
    System.out.println("| [4] Listar todas as tarefas                              |");
    System.out.println("| [5] Listar tarefas concluídas                            |");
    System.out.println("| [6] Listar tarefas pendentes                             |");
    System.out.println("| [7] Listar tarefas em andamento                          |");
    System.out.println("| [8] Encerrar sistema                                     |");
    System.out.println("+----------------------------------------------------------+");
    System.out.println("Selecione uma opção:");
    int opcao = scanner.nextInt();
    scanner.nextLine(); // Consome o Enter que ficou no buffer após nextInt().
       switch(opcao){
        case 1:
            adicionarTarefa();
            break;
        case 2:
            atualizarTarefa();
            break;
        case 3:
            excluirTarefa();
            break;
        case 4:
            listarTarefas();
            break;
        case 5:
            listarTarefasConcluidas();
            break;
        case 6:
            listarTarefasPendentes();
            break;
        case 7:
            listarTarefasFinalizadas();
            break;
        case 8:
            System.out.println("[INFO] Sistema encerrado. Até logo!");
            System.exit(0);
        default:
            System.out.println("[ERRO] Opção inválida. Selecione uma opção de 1 a 8.");
            break;        
       }
    };

    public static void adicionarTarefa() throws IOException{
        File files = new File("TaskTracker/tarefas.json");
        long maxId = 0;
        
        String jsonContent = Files.readString(files.toPath());
        Pattern pattern = Pattern.compile("\"id\"\\s*:\\s*(\\d+)");
        Matcher matcher = pattern.matcher(jsonContent);
        while (matcher.find()) {
            long id = Long.parseLong(matcher.group(1));
            if (id > maxId) {
                maxId = id;
            };
        };

        if (jsonContent.isBlank()) {
            jsonContent = "[]";
        };

        jsonContent = jsonContent.trim();
        jsonContent = jsonContent.substring(0, jsonContent.length() - 1);
        boolean possuiTarefas = !jsonContent.trim().equals("[");

        System.out.println("[NOVA TAREFA] Informe o título/descrição:");
        String descricao = scanner.nextLine();
        
        long agora = System.currentTimeMillis();
        String tarefa = """
                {
                    "id": %d,
                    "description": "%s",
                    "status": "%s",
                    "createdAt": %d,
                    "updatedAt": %d
                }
                """.formatted(
                    maxId + 1,
                    descricao,
                    Status.PENDENTE,
                    agora,
                    agora
                );        
        
        if (possuiTarefas) {
            jsonContent += ",";
        }

        jsonContent += tarefa;
        jsonContent += "]";
        
        try(FileWriter file = new FileWriter(files, false)){
            file.write(jsonContent);
            System.out.println("[SUCESSO] Tarefa cadastrada com sucesso.");
        } catch (IOException e) {
            System.out.println("[ERRO] Não foi possível cadastrar a tarefa: " + e.getMessage());
        }
    }
    
    public static void atualizarTarefa() throws IOException {
        String novaDescricao = null;
        String novoStatus = null;

        System.out.println("\n+---------------------- ATUALIZAR TAREFA -------------------+");
        listarTarefas();
        System.out.println("[BUSCA] Informe o ID da tarefa que deseja atualizar:");
        
        long id = Long.parseLong(scanner.nextLine());

        System.out.println("[CONFIRMAÇÃO] Deseja atualizar a descrição? (S/N):");
        String resposta = scanner.nextLine();

        if (resposta.equalsIgnoreCase("S")) {
            System.out.println("[EDIÇÃO] Informe a nova descrição:");
            novaDescricao = scanner.nextLine();
        }

        System.out.println("[CONFIRMAÇÃO] Deseja atualizar o status? (S/N):");
        resposta = scanner.nextLine();

        if (resposta.equalsIgnoreCase("S")) {
            System.out.println("[EDIÇÃO] Informe o status (P = Pendente, E = Em andamento, C = Concluída):");
            String opcao = scanner.nextLine();

            switch (opcao.toUpperCase()) {
                case "P":
                    novoStatus = Status.PENDENTE.name();
                    break;
                case "E":
                    novoStatus = Status.EM_ANDAMENTO.name();
                    break;
                case "C":
                    novoStatus = Status.CONCLUIDA.name();
                    break;
                default:
                    System.out.println("[ERRO] Status inválido. Nenhuma alteração foi aplicada.");
                    return;
            }
        }

        File files = new File("TaskTracker/tarefas.json");
        String jsonContent = Files.readString(files.toPath());

        Pattern objetoPattern = Pattern.compile("\\{[^{}]*}", Pattern.DOTALL);
        Matcher matcher = objetoPattern.matcher(jsonContent);

        StringBuilder novoJson = new StringBuilder("[");
        boolean primeiro = true;
        boolean encontrouTarefa = false;

        while (matcher.find()) {
            String objeto = matcher.group();

            Pattern idPattern = Pattern.compile("\"id\"\\s*:\\s*(\\d+)");
            Matcher idMatcher = idPattern.matcher(objeto);

            if (idMatcher.find()) {
                long idEncontrado = Long.parseLong(idMatcher.group(1));

                if (idEncontrado == id) {
                    encontrouTarefa = true;

                    if (novaDescricao != null) {
                        Pattern descricaoPattern = Pattern.compile(
                            "\"description\"\\s*:\\s*\"(?:\\\\.|[^\"\\\\])*\""
                        );

                        Matcher descricaoMatcher = descricaoPattern.matcher(objeto);

                        if (descricaoMatcher.find()) {
                            objeto = descricaoMatcher.replaceFirst(
                                Matcher.quoteReplacement(
                                    "\"description\": \"" + novaDescricao + "\""
                                )
                            );
                        }
                    }

                    if (novoStatus != null) {
                        Pattern statusPattern = Pattern.compile(
                            "\"status\"\\s*:\\s*\"(?:\\\\.|[^\"\\\\])*\""
                        );

                        Matcher statusMatcher = statusPattern.matcher(objeto);

                        if (statusMatcher.find()) {
                            objeto = statusMatcher.replaceFirst(
                                Matcher.quoteReplacement(
                                    "\"status\": \"" + novoStatus + "\""
                                )
                            );
                        }
                    }

                    Pattern dataPattern = Pattern.compile(
                        "\"updatedAt\"\\s*:\\s*\\d+"
                    );

                    Matcher dataMatcher = dataPattern.matcher(objeto);

                    if (dataMatcher.find()) {
                        objeto = dataMatcher.replaceFirst(
                            "\"updatedAt\": " + System.currentTimeMillis()
                        );
                    }
                }
            }

            if (!primeiro) {
                novoJson.append(",");
            }

            novoJson.append(objeto);
            primeiro = false;
        }

        novoJson.append("]");

        if (!encontrouTarefa) {
            System.out.println("[AVISO] Nenhuma tarefa encontrada com esse ID.");
            return;
        }

        Files.writeString(files.toPath(), novoJson.toString());

        System.out.println("[SUCESSO] Tarefa atualizada com sucesso.");
    }

    public static void excluirTarefa()throws IOException {        
        System.out.println("\n+------------------------ EXCLUIR TAREFA -------------------+");
        System.out.println("[EXCLUSÃO] Informe o ID da tarefa que deseja excluir:");
        listarTarefas();

        long id = Long.parseLong(scanner.nextLine());
        
        File files = new File("TaskTracker/tarefas.json");
        String jsonContent = Files.readString(files.toPath());

        Pattern objetoPattern = Pattern.compile("\\{[^{}]*}", Pattern.DOTALL);
        Matcher matcher = objetoPattern.matcher(jsonContent);

        StringBuilder novoJson = new StringBuilder("[");
        boolean primeiro = true;
        boolean encontrouTarefa = false;

        while (matcher.find()) {
            String objeto = matcher.group();

            Pattern idPattern = Pattern.compile("\"id\"\\s*:\\s*(\\d+)");
            Matcher idMatcher = idPattern.matcher(objeto);

            if (idMatcher.find()) {
                long idEncontrado = Long.parseLong(idMatcher.group(1));

                if (idEncontrado == id) {
                    encontrouTarefa = true;
                    continue;
                }
            }

            if (!primeiro) {
                novoJson.append(",");
            }

            novoJson.append(objeto);
            primeiro = false;
        }

        novoJson.append("]");

        if (!encontrouTarefa) {
            System.out.println("[AVISO] Nenhuma tarefa encontrada com esse ID.");
            return;
        }

        Files.writeString(files.toPath(), novoJson.toString());

        System.out.println("[SUCESSO] Tarefa excluída com sucesso.");
    }

    public static void listarTarefas() throws IOException{
        File files = new File("TaskTracker/tarefas.json");
        if (!files.exists()){
            System.out.println("[INFO] Nenhuma tarefa cadastrada no sistema.");
            return;      
        }

        String jsonContent = Files.readString(files.toPath());

        Pattern pattern = Pattern.compile(
            "\"id\"\\s*:\\s*(\\d+).*?\"description\"\\s*:\\s*\"(.*?)\".*?\"status\"\\s*:\\s*\"(.*?)\"",
            Pattern.DOTALL
        );
      
        Matcher matcher = pattern.matcher(jsonContent);

        while (matcher.find()) {
            long id = Long.parseLong(matcher.group(1));
            String descricao = matcher.group(2);
            String status = matcher.group(3);

            imprimirTarefa(id, descricao, status);
        }
    }

    public static void listarTarefasConcluidas() throws IOException{        
        File files = new File("TaskTracker/tarefas.json");
        if (!files.exists()){           
            System.out.println("[INFO] Nenhuma tarefa cadastrada no sistema.");
            return;      
        }

        String jsonContent = Files.readString(files.toPath());

        Pattern pattern = Pattern.compile(
            "\"id\"\\s*:\\s*(\\d+).*?\"description\"\\s*:\\s*\"(.*?)\".*?\"status\"\\s*:\\s*\"(.*?)\"",
            Pattern.DOTALL
        );
      
        Matcher matcher = pattern.matcher(jsonContent);
        int count = 0;
        while (matcher.find()) {
            if (matcher.group(3).equals(Status.CONCLUIDA.name())) {
                count ++;
                long id = Long.parseLong(matcher.group(1));
                String descricao = matcher.group(2);
                String status = matcher.group(3);

                imprimirTarefa(id, descricao, status);
            }
        }

        System.out.println("[RESUMO] Total de tarefas concluídas: " + count);
        if (count == 0) {
            System.out.println("[INFO] Nenhuma tarefa concluída encontrada.");
        }        
    }
    public static void listarTarefasPendentes() throws IOException{
        File files = new File("TaskTracker/tarefas.json");
        if (!files.exists()){
            System.out.println("[INFO] Nenhuma tarefa cadastrada no sistema.");
            return;      
        }

        String jsonContent = Files.readString(files.toPath());

        Pattern pattern = Pattern.compile(
            "\"id\"\\s*:\\s*(\\d+).*?\"description\"\\s*:\\s*\"(.*?)\".*?\"status\"\\s*:\\s*\"(.*?)\"",
            Pattern.DOTALL
        );
      
        Matcher matcher = pattern.matcher(jsonContent);
        int count = 0;
        while (matcher.find()) {
            if (matcher.group(3).equals(Status.PENDENTE.name())) {
                count ++;
                long id = Long.parseLong(matcher.group(1));
                String descricao = matcher.group(2);
                String status = matcher.group(3);

                imprimirTarefa(id, descricao, status);
            }
        }

        System.out.println("[RESUMO] Total de tarefas pendentes: " + count);
        if (count == 0) {
            System.out.println("[INFO] Nenhuma tarefa pendente encontrada.");
        }        
    }

    public static void listarTarefasFinalizadas() throws IOException{   
        File files = new File("TaskTracker/tarefas.json");
        if (!files.exists()){
            System.out.println("[INFO] Nenhuma tarefa cadastrada no sistema.");
            return;      
        }

        String jsonContent = Files.readString(files.toPath());

        Pattern pattern = Pattern.compile(
            "\"id\"\\s*:\\s*(\\d+).*?\"description\"\\s*:\\s*\"(.*?)\".*?\"status\"\\s*:\\s*\"(.*?)\"",
            Pattern.DOTALL
        );
      
        Matcher matcher = pattern.matcher(jsonContent);
        int count = 0;
        while (matcher.find()) {
            if (matcher.group(3).equals(Status.PENDENTE.name())) {
                count ++;
                long id = Long.parseLong(matcher.group(1));
                String descricao = matcher.group(2);
                String status = matcher.group(3);

                imprimirTarefa(id, descricao, status);
            }
        }

        System.out.println("[RESUMO] Total de tarefas concluídas: " + count);
        if (count == 0) {
            System.out.println("[INFO] Nenhuma tarefa concluída encontrada.");
        }        
    }

    private static void imprimirTarefa(long id, String descricao, String status) {
        System.out.println("+----------------------------------------------------------+");
        System.out.println("| TAREFA Nº " + id);
        System.out.println("| Descrição : " + descricao);
        System.out.println("| Status    : " + status);
        System.out.println("+----------------------------------------------------------+");
    }
}