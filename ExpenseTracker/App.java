package ExpenseTracker;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class App {
    private static final Scanner scanner = new Scanner(System.in);    

    private static List<Despesa> despesas = new ArrayList<>();

    private static void carregarDespesas() throws IOException {
        File file = new File("ExpenseTracker/despesas.json");
        if (!file.exists()) {
            file.getParentFile().mkdirs();
            file.createNewFile();
            Files.writeString(file.toPath(), "[]");
        } else {
            if (!file.exists()){
                return;      
            }

            String jsonContent = Files.readString(file.toPath());

            Pattern pattern = Pattern.compile(
                "\"id\"\\s*:\\s*(\\d+).*?\"description\"\\s*:\\s*\"(.*?)\".*?\"value\"\\s*:\\s*(\\d+\\.?\\d*).*?\"updatedAt\"\\s*:\\s*\"(.*?)\"",
                Pattern.DOTALL
            );
        
            Matcher matcher = pattern.matcher(jsonContent);

            while (matcher.find()) {
                int id = Integer.parseInt(matcher.group(1));
                String descricao = matcher.group(2);
                Double valor = Double.parseDouble(matcher.group(3));
                LocalDate agora = LocalDate.parse(matcher.group(4));
                
                despesas.add(new Despesa(id, descricao, valor, agora));                
            }
        }        
    }    

    private static void salvarDespesas() throws IOException {
        StringBuilder jsonBuilder = new StringBuilder("[");
        for (int i = 0; i < despesas.size(); i++) {
            Despesa despesa = despesas.get(i);
            jsonBuilder.append("{")
                    .append("\"id\":").append(despesa.getId()).append(",")
                    .append("\"description\":\"").append(despesa.getDescription()).append("\",")
                    .append("\"value\":").append(despesa.getValue()).append(",")
                    .append("\"updatedAt\":\"").append(despesa.getUpdatedAt()).append("\"")
                    .append("}");
            if (i < despesas.size() - 1) {
                jsonBuilder.append(",");
            }
        }
        jsonBuilder.append("]");

        String json = jsonBuilder.toString();
        Files.writeString(new File("ExpenseTracker/despesas.json").toPath(), json);
    }

    public static void main(String[] args) throws InterruptedException, IOException {
        carregarDespesas();
        while(true){
            Opcoes();
        }              
    }

    public static int gerarID(){
        int maxId = 0;
        for (Despesa despesa : despesas) {
            if (despesa.getId() > maxId) {
                maxId = despesa.getId();
            }
        }
        return maxId + 1;
    }
    
    public static void Opcoes() throws IOException{        
        File files = new File("ExpenseTracker/despesas.json");
        if (!files.exists()) {
            files.getParentFile().mkdirs();
            files.createNewFile();
            Files.writeString(files.toPath(), "[]");
        };
        
        System.out.println();
        System.out.println("+==========================================================+");
        System.out.println("|                    EXPENSE TRACKER CLI                   |");
        System.out.println("+==========================================================+");
        System.out.println("| SISTEMA DE GERENCIAMENTO DE DESPESAS                     |");
        System.out.println("+----------------------------------------------------------+");
        System.out.println("| [1] Cadastrar nova despesa                               |");
        System.out.println("| [2] Atualizar despesa                                    |");
        System.out.println("| [3] Excluir despesa                                      |");
        System.out.println("| [4] Listar todas as despesas                             |");
        System.out.println("| [5] Visualizar resumo de despesas                        |");
        System.out.println("| [6] Visualizar despesas de um mês específico             |");
        System.out.println("| [7] Exportar arquivo .CSV                                |");
        System.out.println("| [8] Encerrar sistema                                     |");
        System.out.println("+----------------------------------------------------------+");
        System.out.println("Selecione uma opção:");
        int opcao = scanner.nextInt();
        scanner.nextLine(); // Consome o Enter que ficou no buffer após nextInt().
        switch(opcao){
            case 1:
                adicionarDespesa();
                break;
            case 2:
                atualizarDespesa();
                break;
            case 3:
                excluirDespesa();
                break;
            case 4:
                listarDespesas();
                break;
            case 5:
                visualizarResumoDespesas();
                break;
            case 6:
                visualizarDespesasMes();
                break;
            case 7: 
                System.out.println("[INFO] Exportando despesas para arquivo .CSV...");
                exportarParaCSV();
                System.out.println("[INFO] Despesas exportadas com sucesso!");
                break;
            case 8:
                System.out.println("[INFO] Sistema encerrado. Até logo!");
                System.exit(0);
            default:
                System.out.println("[ERRO] Opção inválida. Selecione uma opção de 1 a 8.");
                break;        
        }        
    };

    public static void adicionarDespesa() throws IOException {
        System.out.println("[NOVA DESPESA] Informe o título/descrição:");
        String descricao = scanner.nextLine();
        
        System.out.println("[NOVA DESPESA] Informe o valor:");
        double valor = scanner.nextDouble();
        scanner.nextLine();

        LocalDate agora = LocalDate.now();
                
        despesas.add(new Despesa(gerarID(), descricao, valor, agora));
        salvarDespesas();
    }

    public static void atualizarDespesa() throws IOException {
        String novaDescricao = null;    
        Double novoValor = null;
        System.out.println("\n+---------------------- ATUALIZAR DESPESA -------------------+");
        listarDespesas();
        System.out.println("[BUSCA] Informe o ID da despesa que deseja atualizar:");        

        int id = Integer.parseInt(scanner.nextLine());

        System.out.println("[CONFIRMAÇÃO] Deseja atualizar a descrição? (S/N):");
        String resposta = scanner.nextLine();

        if (resposta.equalsIgnoreCase("S")) {
            System.out.println("[EDIÇÃO] Informe a nova descrição:");
            novaDescricao = scanner.nextLine();
        }

        System.out.println("[CONFIRMAÇÃO] Deseja atualizar o valor? (S/N):");
        resposta = scanner.nextLine();

        if (resposta.equalsIgnoreCase("S")) {
            System.out.println("[EDIÇÃO] Informe o novo valor:");
            novoValor = scanner.nextDouble();
            scanner.nextLine();
        } 
        
        if (novaDescricao != null || novoValor != null) {
            for (Despesa despesa : despesas) {
                if (despesa.getId() == id) {
                    if (novaDescricao != null) {
                        despesa.setDescription(novaDescricao);
                    }
                    if (novoValor != null) {
                        despesa.setValue(novoValor);
                    }

                    if (novaDescricao != null || novoValor != null) {
                        despesa.setUpdatedAt(LocalDate.now());                        
                        salvarDespesas();
                    }

                    System.out.println("[INFO] Despesa atualizada com sucesso!");
                    return;
                }
            }
            System.out.println("[ERRO] Despesa não encontrada.");
        } else {
            System.out.println("[INFO] Nenhuma alteração foi feita.");
        }
    }

    public static void excluirDespesa() throws IOException {
        System.out.println("\n+------------------------ EXCLUIR TAREFA -------------------+");
        listarDespesas();
        System.out.println("[EXCLUSÃO] Informe o ID da tarefa que deseja excluir:");
        int id = Integer.parseInt(scanner.nextLine());

        despesas.removeIf(despesa -> despesa.getId() == id);
        salvarDespesas();
        System.out.println("[INFO] Despesa excluída com sucesso!");        
    }

    public static void listarDespesas() throws IOException {
        if (despesas.isEmpty()) {
            System.out.println("[INFO] Nenhuma despesa cadastrada.");
            return;
        }

        System.out.printf(Locale.ROOT,
                "# %-3s  %-10s  %-16s  %s%n",
                "ID", "Date", "Description", "Amount");

        for (Despesa despesa : despesas) {
            System.out.printf(Locale.ROOT,
                    "# %-3d  %-10s  %-16s  R$ %.2f%n",
                    despesa.getId(),
                    despesa.getUpdatedAt(),
                    despesa.getDescription(),
                    despesa.getValue());
        }
    }

    public static void visualizarResumoDespesas() throws IOException {        
        double total = 0;
        for (Despesa despesa : despesas){
            total += despesa.getValue();
        }
        System.out.println("Total de despesas: R$ " + total);
    }

    public static void visualizarDespesasMes() throws IOException {
        int ano = LocalDate.now().getYear();
        double total = 0;

        for (int mes = 1; mes <= 12; mes++) {
            for (Despesa despesa : despesas) {
                if (despesa.getUpdatedAt().getMonthValue() == mes &&
                    despesa.getUpdatedAt().getYear() == ano) {
                    total += despesa.getValue();
                }
            }
            System.out.println("Total do mês " + LocalDate.of(ano, mes, 1).getMonth() + ": R$ " + total);
        }    
    }

    public static void exportarParaCSV() throws IOException {
        String cabecalho = "ID;Description;Value;UpdatedAt\n";
        StringBuilder conteudo = new StringBuilder(cabecalho);
        for (int i = 0; i < despesas.size(); i++) {
            Despesa despesa = despesas.get(i);
            conteudo.append(despesa.getId()).append(";")
                    .append("\"").append(despesa.getDescription()).append("\"").append(";")
                    .append(despesa.getValue()).append(";")
                    .append("\"").append(despesa.getUpdatedAt()).append("\"")
                    .append("\n");
        }
        Files.writeString(new File("ExpenseTracker/despesas.csv").toPath(), conteudo.toString());        
    }     
}
