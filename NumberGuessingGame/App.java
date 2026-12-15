package NumberGuessingGame;

import java.util.Scanner;

public class App {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        System.out.println("Bem-vindo ao Jogo de Adivinhação de Números!");
        System.out.println("Estou pensando em um número entre 1 e 100.");
        System.out.println("Você pode escolher um nível e tentar adivinhar o número correto.");
        System.out.println("Por favor, selecione o nível de dificuldade:");
        System.out.println("1. Fácil (10 chances)");
        System.out.println("2. Médio (5 chances)");
        System.out.println("3. Difícil (3 chances)");
        System.out.print("Digite sua escolha: ");
        int nivel = scanner.nextInt();

        int dificuldade = 0;
        if (nivel == 1) {
            System.out.println("Ótimo! Você selecionou o nível de dificuldade Fácil.");
            dificuldade = 10;
        } else if (nivel == 2) {
            System.out.println("Ótimo! Você selecionou o nível de dificuldade Médio.");
            dificuldade = 5;
        } else if (nivel == 3) {
            System.out.println("Ótimo! Você selecionou o nível de dificuldade Difícil.");
            dificuldade = 3;
        } else {
            System.out.println("Escolha inválida. Usando o nível de dificuldade Médio por padrão.");
            nivel = 2;
            dificuldade = 5;
        }

        System.out.println("Vamos começar o jogo!");

        int randomizador = (int) (Math.random() * 100) + 1;
        int tentativas = 0;
        while (true) {
            System.out.print("Digite seu palpite: ");
            int escolha = scanner.nextInt();
            tentativas++;

            if (escolha == randomizador) {
                String tentativaTexto = tentativas == 1 ? "tentativa" : "tentativas";
                System.out.println("Parabéns! Você acertou o número correto em "
                        + tentativas + " " + tentativaTexto + ".");
                break;
            } else if (escolha < randomizador) {
                System.out.println("Incorreto! O número é maior que " + escolha + ".");
            } else {
                System.out.println("Incorreto! O número é menor que " + escolha + ".");
            }

            if (tentativas >= dificuldade) {
                System.out.println("Que pena, você usou todas as suas chances. "
                        + "O número correto era " + randomizador + ".");
                break;
            }
        }
    }
}
