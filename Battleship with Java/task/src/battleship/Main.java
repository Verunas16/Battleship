package battleship;

import java.util.Arrays;
import java.util.Scanner;

public class Main {
    private static boolean victory = false;

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        Ship[] ships = new Ship[]{new AircraftCarrier(), new Battleship(),
                new Submarine(), new Cruiser(), new Destroyer()};
        char[][] player1Board = CreateNewBoard();
        char[][] player1FoggyBoard = CreateNewBoard();
        char[][] player2Board = CreateNewBoard();
        char[][] player2FoggyBoard = CreateNewBoard();
        PlaceAllShips(scanner, player1Board, ships, Player.Player1);
        PlaceAllShips(scanner, player2Board, ships, Player.Player2);
        while (!victory) {
            ShootCannon(scanner, player1Board, player2Board, player2FoggyBoard, Player.Player1);
            ShootCannon(scanner, player2Board, player1Board, player1FoggyBoard, Player.Player2);
        }
        scanner.close();
    }

    public static void PlaceAllShips(Scanner scanner, char[][] board, Ship[] ships, Player player) {
        System.out.printf("Player %d, place your ships on the game field\n", player.ordinal());
        PrintBoard(board);
        for (Ship ship : ships) {
            PlaceShip(scanner, board, ship);
        }
        SwitchPlayer(scanner);

    }

    private static char[][] CreateNewBoard() {
        char[][] board = new char[10][10];
        for(int i = 0; i < 10; i++) {
            Arrays.fill(board[i], '~');
        }
        return board;
    }

    private static void PlaceShip(Scanner scanner, char[][] field, Ship ship) {
        boolean shipPlaced = false;
        String shipName = ship.getName();
        int shipLength = ship.getLength();
        System.out.printf("Enter the coordinates of the %s (%d cells): %n", shipName, shipLength);
        while(!shipPlaced){
            String input = scanner.nextLine();
            try{
                String[] inputCoordinates = input.split(" ");
                String[][] coordinates = ProcessCoordinates(inputCoordinates);
                assert coordinates != null;
                int[] xCoordinates = GetXCoordinates(coordinates[0][0], coordinates[1][0]);
                int[] yCoordinates = GetYCoordinates(coordinates[0][1], coordinates[1][1]);
                assert xCoordinates != null;
                assert yCoordinates != null;
                if (xCoordinates[0] == xCoordinates[1]){
                    int length = GetLength(yCoordinates[0], yCoordinates[1]);
                    if (length == shipLength){
                        boolean coastClear = true;
                        for(int i = yCoordinates[0]; i <= yCoordinates[1]; i++){
                            coastClear = CheckCell(field, xCoordinates[0], i);
                            if(!coastClear){
                                break;
                            }
                        }
                        if (coastClear){
                            for(int i = yCoordinates[0]; i <= yCoordinates[1]; i++){
                                field[xCoordinates[0]][i] = 'O';
                            }
                            shipPlaced = true;
                        }
                        else {
                            System.out.println("Error! You placed it too close to another one! Try again: ");
                        }
                    }
                    else {
                        System.out.printf("Error! Wrong length of the %s! Try again: %n", shipName);
                    }
                }
                else if (yCoordinates[0] == yCoordinates[1]){
                    int length = GetLength(xCoordinates[0], xCoordinates[1]);
                    if (length == shipLength){
                        boolean coastClear = true;
                        for(int i = xCoordinates[0]; i <= xCoordinates[1]; i++){
                            coastClear = CheckCell(field, i, yCoordinates[0]);
                            if(!coastClear){
                                break;
                            }
                        }
                        if (coastClear){
                            for(int i = xCoordinates[0]; i <= xCoordinates[1]; i++){
                                field[i][yCoordinates[0]] = 'O';
                            }
                            shipPlaced = true;
                        }
                        else {
                            System.out.println("Error! You placed it too close to another one! Try again: ");
                        }
                    }
                    else {
                        System.out.println("Error! Wrong length of the " + shipName + "! Try again: ");
                    }
                }
                else {
                    System.out.println("Error! Wrong ship location! Try again: ");
                }
            } catch (NullPointerException e){
                System.out.println("Error! You entered the wrong coordinates! Try again: ");
            }
        }
        PrintBoard(field);
    }

    private static void ShootCannon(Scanner scanner, char[][] yourBoard, char[][] enemyBoard, char[][] fog, Player player) {
        boolean shotFired = false;
        PrintBothBoards(yourBoard, fog);
        System.out.printf("Player %d, it's your turn:\n",  player.ordinal());
        while(!shotFired){
            String input = scanner.nextLine();
            try{
                String[] coordinates = ProcessCoordinates(input);
                assert coordinates != null;
                try {
                    int x = (int) coordinates[0].charAt(0) - 'A';
                    int y = Integer.parseInt(coordinates[1]) - 1;
                    if ((x >= 0) && (y >= 0) && (x < enemyBoard[0].length) && (y < enemyBoard.length)){
                        char target = enemyBoard[x][y];
                        switch (target) {
                            case 'O' -> {
                                enemyBoard[x][y] = 'X';
                                fog[x][y] = 'X';
                                boolean shipSunken = CheckCell(enemyBoard, x, y);
                                if (shipSunken) {
                                    boolean fieldClear = CheckField(enemyBoard);
                                    if (fieldClear) {
                                        System.out.println("You sank the last ship. You won. Congratulations!");
                                        victory = true;
                                    }
                                    else{
                                        System.out.println("You sank a ship! Specify a new target: ");
                                    }
                                } else {
                                    System.out.println("You hit a ship! Try again: ");
                                }
                            }
                            case 'X' -> System.out.println("You hit a ship! Try again: ");
                            case '~', 'M' -> {
                                if (target == '~') {
                                    enemyBoard[x][y] = 'M';
                                    fog[x][y] = 'M';
                                }
                                System.out.println("You missed! Try again: ");
                            }
                            default -> throw new IllegalStateException("Unexpected value: " + target);
                        }
                        shotFired = true;
                    }
                    else {
                        System.out.println("Error! You entered the wrong coordinates! Try again: ");
                    }
                } catch (NumberFormatException e) {
                    System.out.println("Error! You entered the wrong coordinates! Try again: ");
                }

            } catch (NullPointerException e){
                System.out.println("Error! You entered the wrong coordinates! Try again: ");
            }
        }
        SwitchPlayer(scanner);
    }

    private static boolean CheckCell(char[][] field, int x, int y){
        boolean clear = true;
        for (int i = x - 1; i <= x + 1; i++){
            for (int j = y - 1; j <= y + 1; j++){
                if (i  < 0 || i  >= field[0].length || j < 0 || j >= field.length) continue;
                char currentCell = field[i][j];
                if (currentCell == 'O') {
                    clear = false;
                    break;
                }
            }
            if (!clear) break;
        }
        return clear;
    }

    private static boolean CheckField(char[][] field){
        boolean clear = true;
        for (int i = 0; i < field[0].length; i++){
            for (int j = 0; j < field.length; j++){
                char currentCell = field[i][j];
                if (currentCell == 'O') {
                    clear = false;
                    break;
                }
            }
            if (!clear) break;
        }
        return clear;
    }


    private static String [][] ProcessCoordinates(String[] inputCoordinates) {
        return inputCoordinates.length == 2 ? new String[][]{ProcessCoordinates(inputCoordinates[0]),
                ProcessCoordinates(inputCoordinates[1])} : null;
    }

    private static String[] ProcessCoordinates(String inputCoordinates) {
        String[] coordinates = inputCoordinates.split("(?<=\\D)(?=\\d)|(?<=\\d)(?=\\D)");

        return coordinates.length == 2 ? coordinates : null;
    }

    private static int  [] GetXCoordinates(String coordinate1, String coordinate2) {
        try {
            int min = Math.min(coordinate1.charAt(0), coordinate2.charAt(0));
            int max = Math.max(coordinate1.charAt(0), coordinate2.charAt(0));
            return ((char) max >= 'A') && ((char) min <= 'J') ? new int[]{min - 'A', max - 'A'} : null;
        }
        catch (NumberFormatException e) {
            return null;
        }
    }

    private static int  [] GetYCoordinates(String coordinate1, String coordinate2) {
        try {
            int min = Math.min(Integer.parseInt(coordinate1), Integer.parseInt(coordinate2));
            int max = Math.max(Integer.parseInt(coordinate1), Integer.parseInt(coordinate2));
            return (min >= 1) && (max <= 10) ? new int[]{min - 1, max - 1} : null;
        }
        catch (NumberFormatException e) {
            return null;
        }
    }

    private static int GetLength(int coordinate1, int coordinate2){
        return Math.abs(coordinate1 - coordinate2) + 1;
    }

    private static void PrintBoard(char[][] field) {
        System.out.print("  ");
        for(int i = 1; i <= field.length; i++) {
            System.out.print(i + " ");
        }
        System.out.print("\n");
        for(int i = 0; i < field.length; i++) {
            char row = (char) ('A' + i);
            System.out.print(row + " ");
            for (int j = 0; j < field[0].length; j++) {
                System.out.print(field[i][j] + " ");
            }
            System.out.print("\n");
        }
    }

    private static void PrintBothBoards(char[][] field, char[][] fog) {
        PrintBoard(fog);
        for (int i = 0; i < (field.length * 2) + 1; i++) {
            System.out.print("-");
        }
        System.out.print("\n");
        PrintBoard(field);
    }

    private static void SwitchPlayer(Scanner scanner) {
        System.out.println("Press Enter and pass te move to another player");
        scanner.nextLine();
        System.out.println("\033[H\033[2J");
        System.out.flush();
    }
}
