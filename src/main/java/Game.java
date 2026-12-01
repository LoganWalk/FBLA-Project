import org.jline.terminal.Terminal;
import org.jline.terminal.TerminalBuilder;
import java.io.IOException;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.OutputStreamWriter;

public class Game {
    public static String[] player = Field.getTeam()[0];
    public static Player[] team = new Player[8];
    public static Field feild = new Field(team);
    private static int selectedPlayerIndex = 0;
    public static String purple = Field.orange;
    public static String blue = Field.blue[1];
    public static String pastDirection = " ";
    public static int count = 0;
    public static int stamina = 100;
    // Tracks the last successful movement time separately for each player.
    private static final long[] playerLastMoveTime = new long[15];
    public static Player player2 = new Player();

    // Each player keeps the terrain tile underneath them independently.
    // All 15 starting player positions are placed on green turf.
    private static final String[] playerUnderlyingTiles = new String[15];

    static {
        for (int i = 0; i < playerUnderlyingTiles.length; i++) {
            playerUnderlyingTiles[i] = Field.green[1];
        }
    }

    public static void main(String[] args) throws IOException, InterruptedException {
        player2.setSpeed(99);
        player2.setAgility(99);
        player2.setJumping(99);
        callMovement();
    }

    // The active team contains players 0-10. Players 11-14 remain on the bench.
    public static int getPlayerIndex(String[] selectedPlayer) {
        String[][] team = Field.getTeam();

        for (int i = 0; i < team.length; i++) {
            if (team[i] == selectedPlayer) {
                return i;
            }
        }

        return -1;
    }

    public static int[] findPlayer(String[] selectedPlayer) {
        int playerIndex = getPlayerIndex(selectedPlayer);

        if (playerIndex == -1) {
            return null;
        }

        String playerTile = "BluePlayer" + playerIndex;
        String[][] board = feild.getField();

        for (int row = 0; row < board.length; row++) {
            for (int col = 0; col < board[row].length; col++) {
                if (playerTile.equals(board[row][col])) {
                    return new int[] { row, col };
                }
            }
        }

        return null;
    }

    public static void move(String direction, int speedRating, int agilityRating, int[] playerPosition)
            throws InterruptedException {
        if (playerPosition == null || playerPosition.length < 2 || direction == null) {
            return;
        }

        int playerIndex = selectedPlayerIndex;
        if (playerIndex < 0 || playerIndex >= playerUnderlyingTiles.length) {
            return;
        }

        String[][] board = feild.getField();
        int row = playerPosition[0];
        int col = playerPosition[1];

        if (row < 0 || row >= board.length || board[row] == null
                || col < 0 || col >= board[row].length) {
            return;
        }

        String playerTile = "BluePlayer" + playerIndex;

        // Ignore stale positions or positions that do not contain the selected player.
        if (!playerTile.equals(board[row][col])) {
            return;
        }
        int crossingSteps;
        int movementDelay;
        long currentTime = 0;
        long delayNanos;

        int newRow = row;
        int newCol = col;
        if (direction.equals("left")) {
            crossingSteps = Math.max(1, board[row].length - 1);
            movementDelay = calculateSpeed(speedRating, crossingSteps);
            currentTime = System.nanoTime();
            delayNanos = movementDelay * 1_000_000L;
            if (playerLastMoveTime[playerIndex] != 0 && currentTime - playerLastMoveTime[playerIndex] < delayNanos) {
                return;
            }

            newCol--;
            stamina -= calculateStaminaDecrease(player2.getStamina());
        } else if (direction.equals("right")) {
            crossingSteps = Math.max(1, board[row].length - 1);
            movementDelay = calculateSpeed(speedRating, crossingSteps);
            currentTime = System.nanoTime();
            delayNanos = movementDelay * 1_000_000L;
            if (playerLastMoveTime[playerIndex] != 0 && currentTime - playerLastMoveTime[playerIndex] < delayNanos) {
                return;
            }
            newCol++;
            stamina -= calculateStaminaDecrease(player2.getStamina());
        } else if (direction.equals("up")) {
            crossingSteps = Math.max(1, board.length - 1);
            movementDelay = calculateAgility(agilityRating, crossingSteps);
            currentTime = System.nanoTime();
            delayNanos = movementDelay * 1_000_000L;
            if (playerLastMoveTime[playerIndex] != 0 && currentTime - playerLastMoveTime[playerIndex] < delayNanos) {
                return;
            }
            newRow--;
            stamina -= calculateStaminaDecrease(player2.getStamina());
        } else if (direction.equals("down")) {
            crossingSteps = Math.max(1, board.length - 1);
            movementDelay = calculateAgility(agilityRating, crossingSteps);
            currentTime = System.nanoTime();
            delayNanos = movementDelay * 1_000_000L;
            if (playerLastMoveTime[playerIndex] != 0 && currentTime - playerLastMoveTime[playerIndex] < delayNanos) {
                return;
            }
            newRow++;
            stamina -= calculateStaminaDecrease(player2.getStamina());
        } else if (direction.equals("leftUp")) {
            newRow--;
            newCol--;
            stamina -= calculateStaminaDecrease(player2.getStamina());
        } else if (direction.equals("leftDown")) {
            newRow++;
            newCol--;
            stamina -= calculateStaminaDecrease(player2.getStamina());
        } else if (direction.equals("rightUp")) {
            newRow--;
            newCol++;
            stamina -= calculateStaminaDecrease(player2.getStamina());
        } else if (direction.equals("rightDown")) {
            newRow++;
            newCol++;
            stamina -= calculateStaminaDecrease(player2.getStamina());
        } else {
            return;
        }

        if (newRow == row && newCol == col) {
            return;
        }

        // Only prevent movement outside the actual board.
        if (newRow < 0 || newRow >= board.length || board[newRow] == null
                || newCol < 0 || newCol >= board[newRow].length) {
            return;
        }

        String destination = board[newRow][newCol];

        // Do not move onto another blue player.
        if (destination == null) {
            return;
        }
        // Restore this player's previous terrain and remember the destination terrain.
        playerLastMoveTime[playerIndex] = currentTime;
        board[row][col] = playerUnderlyingTiles[playerIndex];
        playerUnderlyingTiles[playerIndex] = destination;
        board[newRow][newCol] = playerTile;

        pastDirection = direction;

    }

    public static void clearTerminal() {
        System.out.print("\033[H\033[2J\033[3J");
        System.out.flush();
    }

    public static void callMovement() throws IOException, InterruptedException {
        try (Terminal terminal = TerminalBuilder.terminal()) {
            terminal.enterRawMode();
            feild.printField("BluePlayer" + selectedPlayerIndex);

            while (true) {
                int inputValue = terminal.reader().read();

                if (inputValue == 'a' || inputValue == '4') {
                    move("left", player2.getSpeed(), player2.getAgility(), findPlayer(player));
                    feild.printField("BluePlayer" + selectedPlayerIndex);
                } else if (inputValue == 'd' || inputValue == '6') {
                    move("right", player2.getSpeed(), player2.getAgility(), findPlayer(player));
                    feild.printField("BluePlayer" + selectedPlayerIndex);
                } else if (inputValue == 'w' || inputValue == '8') {
                    move("up", player2.getSpeed(), player2.getAgility(), findPlayer(player));
                    feild.printField("BluePlayer" + selectedPlayerIndex);
                } else if (inputValue == 's' || inputValue == '2') {
                    move("down", player2.getSpeed(), player2.getAgility(), findPlayer(player));
                    feild.printField("BluePlayer" + selectedPlayerIndex);
                } else if (inputValue == '7') {
                    move("leftUp", player2.getSpeed(), player2.getAgility(), findPlayer(player));
                    feild.printField("BluePlayer" + selectedPlayerIndex);
                } else if (inputValue == '9') {
                    move("rightUp", player2.getSpeed(), player2.getAgility(), findPlayer(player));
                    feild.printField("BluePlayer" + selectedPlayerIndex);
                } else if (inputValue == '3') {
                    move("rightDown", player2.getSpeed(), player2.getAgility(), findPlayer(player));
                    feild.printField("BluePlayer" + selectedPlayerIndex);
                } else if (inputValue == '1') {
                    move("leftDown", player2.getSpeed(), player2.getAgility(), findPlayer(player));
                    feild.printField("BluePlayer" + selectedPlayerIndex);
                } else if (inputValue == 'e') {
                    switchPlayer();
                    feild.printField("BluePlayer" + selectedPlayerIndex);
                } else if (inputValue == ' ') {
                    jump(player2.getJumping(), player2.getSpeed(), findPlayer(player));
                }
            }
        }
    }

    public static void switchPlayer() throws InterruptedException {
        Thread.sleep(50);
        String[][] team = Field.getTeam();

        if (team == null || team.length == 0) {
            return;
        }

        selectedPlayerIndex = (selectedPlayerIndex + 1) % team.length;
        player = team[selectedPlayerIndex];

        // Do not reset terrain tracking: every player keeps their own saved tile.
        Thread.sleep(50);
    }

    // Returns the delay between successful moves, in milliseconds.
    // A rating of 99 crosses the row in approximately 10 seconds.
    public static int calculateSpeed(int speedRating, int crossingSteps) {
        int rating = Math.max(1, Math.min(99, speedRating));
        double crossingTimeMillis = 10_000.0 * (99.0 / rating);
        return Math.max(1, (int) Math.round(crossingTimeMillis / crossingSteps));
    }

    // 99 rating agility means going across short length of the feild in 8 seconds
    public static int calculateAgility(int agilityRating, int crossingSteps) {
        int rating = Math.max(1, Math.min(99, agilityRating));
        double crossingTimeMillis = 8_000.0 * (99.0 / rating);
        return Math.max(1, (int) Math.round(crossingTimeMillis / crossingSteps));
    }

    // Calculate Jump height here
    public static int calculateJumpHeight(int jumpRating) {
        int height = 0;
        if (jumpRating <= 30) {
            height = 0;
        } else if (jumpRating <= 65) {
            height = 1;
        } else if (jumpRating <= 98) {
            height = 2;
        } else if (jumpRating == 99) {
            height = 3;
        }
        return height;
    }

    // Calculate Jump distance here
    public static int calculateJumpDistance(int speedRating) {
        int length = 0;
        if (speedRating <= 30) {
            length = 0;
        } else if (speedRating <= 65) {
            length = 1;
        } else if (speedRating <= 98) {
            length = 2;
        } else if (speedRating == 99) {
            length = 3;
        }
        return length;
    }

    public static void jump(int jumpRating, int speedRating, int[] playerPosition)
            throws IOException, InterruptedException {
        int length = calculateJumpDistance(speedRating);
        int height = calculateJumpHeight(jumpRating);
        String[][] board = feild.getField();
        int row = playerPosition[0];
        int col = playerPosition[1];
        int newRow = row;
        int newCol = col;
        long currentTime = 0;
        int movementDelay = 150;
        int movementDelay2 = 100;
        long delayNanos = movementDelay * 1_000_000L;
        long delayNanos2 = movementDelay2 * 1_000_000L;
        int playerIndex = selectedPlayerIndex;
        if (playerIndex < 0 || playerIndex >= playerUnderlyingTiles.length) {
            return;
        }
        String playerTile = "BluePlayer" + playerIndex;
        if (pastDirection.equals(" ")) {
            int i = 0;
            while (i < height) {

                currentTime = System.nanoTime();
                if (playerLastMoveTime[playerIndex] != 0
                        && currentTime - playerLastMoveTime[playerIndex] < delayNanos) {
                    continue;
                }
                newRow--;
                String destination = board[newRow][newCol];

                playerLastMoveTime[playerIndex] = currentTime;
                board[row][col] = playerUnderlyingTiles[playerIndex];
                playerUnderlyingTiles[playerIndex] = destination;
                board[newRow][newCol] = playerTile;
                row = newRow;
                i++;
                feild.printField("BluePlayer" + selectedPlayerIndex);
            }
            i = 0;
            while (i < height) {
                currentTime = System.nanoTime();
                if (playerLastMoveTime[playerIndex] != 0
                        && currentTime - playerLastMoveTime[playerIndex] < delayNanos2) {
                    continue;
                }
                newRow++;
                String destination = board[newRow][newCol];

                // Do not move onto another blue player.
                playerLastMoveTime[playerIndex] = currentTime;
                board[row][col] = playerUnderlyingTiles[playerIndex];
                playerUnderlyingTiles[playerIndex] = destination;
                board[newRow][newCol] = playerTile;
                row = newRow;
                i++;
                feild.printField("BluePlayer" + selectedPlayerIndex);
            }

        } else if (pastDirection.equals("right")) {
            // side movemrnt will be length + 1 for the extra move figure out acutla dynamic
            // movement

        } else if (pastDirection.equals("left")) {

        } else if (pastDirection.equals("up")) {

        } else if (pastDirection.equals("down")) {

        }
        playerPosition[0] = row;
        playerPosition[1] = col;
    }

    // Calculate Stamina speed deduction length here
    public static int calculateStaminaDecrease(int staminaRating) {
        return (int) (100 - staminaRating);
    }

    // Calculate Stamine speed deduction speed here
    public static int calculateStaminaSpeed(int staminaRating) {
        int rating = Math.max(1, Math.min(99, staminaRating));
        double crossingTimeMillis = 10_000.0 * (99.0 / rating);
        return Math.max(1, (int) Math.round(crossingTimeMillis / 100));
    }

    // Calculate Stamina regen here
    public static int calculateStaminaRegen(int staminaRating) {

        return (int) (staminaRating / 20);
    }
}
