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
        Opcoes();
    }

    public static void Opcoes() throws IOException{        
       File files = new File("TaskTracker/tarefas.json");
       if (!files.exists()) {
            files.getParentFile().mkdirs();
            files.createNewFile();
            Files.writeString(files.toPath(), "[]");
       };

       System.out.println("Bem-vindo ao Task Tracker CLI!"); 
       System.out.println("Digite a opção desejada:");
       System.out.println("1. Adicionar tarefa");
       System.out.println("2. Atualizar tarefa");
       System.out.println("3. Excluir tarefa");
       System.out.println("4. Listar tarefas");
       System.out.println("5. Listar tarefas concluídas");
       System.out.println("6. Listar tarefas pendentes");
       System.out.println("7. Listar tarefas em andamento");
       System.out.println("8. Marcar tarefa como em andamento");
       System.out.println("9. Marcar tarefa como concluída");
       System.out.println("10. Sair");       

       int opcao = scanner.nextInt();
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
            System.out.println("Listar tarefas concluídas selecionada.");
            break;
        case 6:
            System.out.println("Listar tarefas pendentes selecionada.");
            break;
        case 7:
            System.out.println("Listar tarefas em andamento selecionada.");
            break;
        case 8:
            System.out.println("Marcar tarefa como em andamento selecionada.");
            break;
        case 9:
            System.out.println("Marcar tarefa como concluída selecionada.");
            break;
        case 10:
            System.out.println("Saindo do Task Tracker CLI. Até logo!");
            System.exit(0);
        default:
            System.out.println("Opção inválida. Por favor, tente novamente.");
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

        System.out.println("Digite o título da tarefa:");
        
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
                    scanner.nextLine(),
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
            System.out.println("Tarefa adicionada com sucesso!");
        } catch (IOException e) {
            System.out.println("Ocorreu um erro ao adicionar a tarefa: " + e.getMessage());
        }
    }

    
    public static void atualizarTarefa() throws IOException {
        String novaDescricao = null;
        String novoStatus = null;

        System.out.println("Qual tarefa você deseja atualizar? (Digite o ID)");
        listarTarefas();

        long id = Long.parseLong(scanner.nextLine());

        System.out.println("Deseja atualizar a descrição? Sim (S) ou Não (N)");
        String resposta = scanner.nextLine();

        if (resposta.equalsIgnoreCase("S")) {
            System.out.println("Digite a nova descrição:");
            novaDescricao = scanner.nextLine();
        }

        System.out.println("Deseja atualizar o status? Sim (S) ou Não (N)");
        resposta = scanner.nextLine();

        if (resposta.equalsIgnoreCase("S")) {
            System.out.println("Digite o novo status (P, E ou C):");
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
                    System.out.println("Status inválido.");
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
            System.out.println("Tarefa não encontrada.");
            return;
        }

        Files.writeString(files.toPath(), novoJson.toString());

        System.out.println("Tarefa atualizada com sucesso!");
    }

    public static void excluirTarefa()throws IOException {        
        System.out.println("Qual tarefa você deseja excluir? (Digite o ID)");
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
            System.out.println("Tarefa não encontrada.");
            return;
        }

        Files.writeString(files.toPath(), novoJson.toString());

        System.out.println("Tarefa excluída com sucesso!");
    }

    public static void listarTarefas() throws IOException{
        File files = new File("TaskTracker/tarefas.json");
        if (!files.exists()){
            System.out.println("Nenhuma tarefa encontrada.");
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

            System.out.println("ID: " + id);
            System.out.println("Descrição: " + descricao);
            System.out.println("Status: " + status);
            System.out.println("----------------------");
        }
    }

}