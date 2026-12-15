package GitHubUserActivity;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class App {
    public static void main(String[] args) throws IOException, InterruptedException {
        
        Scanner scanner = new Scanner(System.in);
        System.out.print("Digite o nome de usuário do GitHub: ");
        String nomeUsuario = scanner.nextLine().trim();
        HttpClient client = HttpClient.newHttpClient();
        String url = "https://api.github.com/users/" + nomeUsuario + "/events";

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Accept", "application/vnd.github.v3+json")
                .header("User-Agent", "GitHubUserActivity")
                .GET()
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() == 404) {
            System.out.println("Usuario nao encontrado: " + nomeUsuario);
            return;
        }
        if (response.statusCode() < 200 || response.statusCode() >= 300) {
            System.out.println("Erro ao consultar a API do GitHub: HTTP " + response.statusCode());
            return;
        }

        List<String> events = extractTopLevelObjects(response.body());
        if (events.isEmpty()) {
            System.out.println("Nenhuma atividade recente encontrada.");
            return;
        }

        for (String event : events) {
            String type = extractString(event, "\"type\"");
            String repo = extractRepoName(event);
            if (type == null || repo == null) {
                continue;
            }

            switch (type) {
                case "PushEvent":
                    int commits = countPushCommits(event);
                    System.out.println("- Pushed " + commits + " "
                            + (commits == 1 ? "commit" : "commits") + " to " + repo);
                    break;
                case "IssuesEvent":
                    String action = extractPayloadString(event, "action");
                    System.out.println("- " + (action == null ? "Updated" : capitalize(action))
                            + " a new issue in " + repo);
                    break;
                case "WatchEvent":
                    System.out.println("- Starred " + repo);
                    break;
                case "ForkEvent":
                    System.out.println("- Forked " + repo);
                    break;
                case "PullRequestEvent":
                    String prAction = extractPayloadString(event, "action");
                    System.out.println("- " + (prAction == null ? "Updated" : capitalize(prAction))
                            + " a pull request in " + repo);
                    break;
                case "CreateEvent":
                    System.out.println("- Created a resource in " + repo);
                    break;
                case "DeleteEvent":
                    System.out.println("- Deleted a resource in " + repo);
                    break;
                default:
                    break;
            }
        }
    }

    private static List<String> extractTopLevelObjects(String json) {
        List<String> objects = new ArrayList<>();
        int start = -1;
        int depth = 0;
        boolean escaped = false;
        boolean inString = false;

        for (int i = 0; i < json.length(); i++) {
            char c = json.charAt(i);
            if (inString) {
                if (escaped) {
                    escaped = false;
                } else if (c == '\\') {
                    escaped = true;
                } else if (c == '"') {
                    inString = false;
                }
                continue;
            }

            if (c == '"') {
                inString = true;
            } else if (c == '{') {
                if (depth == 0) {
                    start = i;
                }
                depth++;
            } else if (c == '}' && depth > 0) {
                depth--;
                if (depth == 0 && start >= 0) {
                    objects.add(json.substring(start, i + 1));
                    start = -1;
                }
            }
        }
        return objects;
    }

    private static String extractRepoName(String event) {
        Pattern pattern = Pattern.compile(
                "\"repo\"\\s*:\\s*\\{.*?\"name\"\\s*:\\s*\"([^\"]+)\"",
                Pattern.DOTALL
        );
        Matcher matcher = pattern.matcher(event);
        return matcher.find() ? matcher.group(1) : null;
    }

    private static String extractString(String json, String fieldName) {
        Pattern pattern = Pattern.compile(fieldName + "\\s*:\\s*\"([^\"]+)\"");
        Matcher matcher = pattern.matcher(json);
        return matcher.find() ? matcher.group(1) : null;
    }

    private static String extractPayloadString(String event, String fieldName) {
        int payloadStart = event.indexOf("\"payload\"");
        if (payloadStart < 0) {
            return null;
        }
        String payload = event.substring(payloadStart);
        return extractString(payload, "\"" + fieldName + "\"");
    }

    private static int countPushCommits(String event) {
        int payloadStart = event.indexOf("\"payload\"");
        if (payloadStart < 0) {
            return 1;
        }

        String payload = event.substring(payloadStart);
        Matcher countMatcher = Pattern.compile("\"size\"\\s*:\\s*(\\d+)").matcher(payload);
        if (countMatcher.find()) {
            return Integer.parseInt(countMatcher.group(1));
        }

        Matcher commitsMatcher = Pattern.compile("\"commits\"\\s*:\\s*\\[(.*?)\\]",
                Pattern.DOTALL).matcher(payload);
        if (!commitsMatcher.find()) {
            return 1;
        }

        Matcher shaMatcher = Pattern.compile("\"sha\"\\s*:").matcher(commitsMatcher.group(1));
        int count = 0;
        while (shaMatcher.find()) {
            count++;
        }
        return count == 0 ? 1 : count;
    }

    private static String capitalize(String value) {
        if (value.isEmpty()) {
            return value;
        }
        return Character.toUpperCase(value.charAt(0)) + value.substring(1);
    }
}
