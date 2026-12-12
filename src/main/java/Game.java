import org.jline.terminal.Terminal;
import org.jline.terminal.TerminalBuilder;
import java.io.IOException;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.awt.event.MouseListener;
import java.awt.event.MouseEvent;
import java.awt.MouseInfo;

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
    public static boolean hasBall = false;
    public static Mouse mouse = new Mouse(feild);
    // Tracks the last successful movement time separately for each player.
    private static final long[] playerLastMoveTime = new long[15];
    private static final long[] playerLastRegenTime = new long[15];
    private static int[] playerStamina = { 1000, 1000, 1000, 1000, 1000, 1000, 1000, 1000, 1000, 1000,
            1000, 1000, 1000, 1000, 1000, 1000, };
    public static Player player2 = new Player();

    // Each player keeps the terrain tile underneath them independently
    // All 15 starting player positions are placed on green turf.
    private static final String[] playerUnderlyingTiles = new String[15];
    public static final String greenColor = "\u001b[48;5;22m  \u001b[0m";
    public static final String whiteColor = "\u001b[47m  \u001b[0m";

    static {
        for (int i = 0; i < playerUnderlyingTiles.length; i++) {
            playerUnderlyingTiles[i] = Field.green[1];
        }
    }

    public static void main(String[] args) throws IOException, InterruptedException {
        player2.setSpeed(99);
        player2.setAgility(99);
        player2.setJumping(70);
        player2.setStamina(99);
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

    public static void move(String direction, int speedRating, int agilityRating,
            int[] playerPosition) throws InterruptedException, IOException {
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

        if (row < 0 || row >= board.length || board[row] == null || col < 0
                || col >= board[row].length) {
            return;
        }

        String playerTile = "BluePlayer" + playerIndex;

        // Ignore stale positions or positions that do not contain the selected player.
        if (!playerTile.equals(board[row][col])) {
            return;
        }
        int crossingSteps;
        int movementDelay;
        int crossingSteps2;
        int movementDelay2 = 0;
        int movementDelay3 = 0;
        long currentTime = 0;
        long delayNanos;

        int newRow = row;
        int newCol = col;
        if (playerStamina[playerIndex] >= 1) {
            if (direction.equals("left")) {
                crossingSteps = Math.max(1, board[row].length - 1);
                movementDelay = calculateSpeed(speedRating, crossingSteps);
                currentTime = System.nanoTime();
                delayNanos = movementDelay * 1_000_000L;
                if (playerLastMoveTime[playerIndex] != 0
                        && currentTime - playerLastMoveTime[playerIndex] < delayNanos) {
                    return;
                }

                newCol--;
                playerStamina[playerIndex] -= calculateStaminaDecrease(player2.getStamina());
            } else if (direction.equals("right")) {
                crossingSteps = Math.max(1, board[row].length - 1);
                movementDelay = calculateSpeed(speedRating, crossingSteps);
                currentTime = System.nanoTime();
                delayNanos = movementDelay * 1_000_000L;
                if (playerLastMoveTime[playerIndex] != 0
                        && currentTime - playerLastMoveTime[playerIndex] < delayNanos) {
                    return;
                }
                newCol++;
                playerStamina[playerIndex] -= calculateStaminaDecrease(player2.getStamina());
            } else if (direction.equals("up")) {
                crossingSteps = Math.max(1, board.length - 1);
                movementDelay = calculateAgility(agilityRating, crossingSteps);
                currentTime = System.nanoTime();
                delayNanos = movementDelay * 1_000_000L;
                if (playerLastMoveTime[playerIndex] != 0
                        && currentTime - playerLastMoveTime[playerIndex] < delayNanos) {
                    return;
                }
                newRow--;
                playerStamina[playerIndex] -= calculateStaminaDecrease(player2.getStamina());
            } else if (direction.equals("down")) {
                crossingSteps = Math.max(1, board.length - 1);
                movementDelay = calculateAgility(agilityRating, crossingSteps);
                currentTime = System.nanoTime();
                delayNanos = movementDelay * 1_000_000L;
                if (playerLastMoveTime[playerIndex] != 0
                        && currentTime - playerLastMoveTime[playerIndex] < delayNanos) {
                    return;
                }
                newRow++;
                playerStamina[playerIndex] -= calculateStaminaDecrease(player2.getStamina());
            } else if (direction.equals("leftUp")) {
                crossingSteps = Math.max(1, (int) ((board.length - 1) + (board[row].length - 1)) / 2);
                movementDelay = calculateAgility(agilityRating, crossingSteps);
                movementDelay2 = calculateSpeed(speedRating, crossingSteps);
                currentTime = System.nanoTime();

                movementDelay3 = (int) ((movementDelay + movementDelay2) / 4.5);
                delayNanos = movementDelay3 * 1_000_000L;
                if (playerLastMoveTime[playerIndex] != 0
                        && currentTime - playerLastMoveTime[playerIndex] < delayNanos) {
                    return;
                }
                newRow--;
                newCol--;
                playerStamina[playerIndex] -= calculateStaminaDecrease(player2.getStamina());
            } else if (direction.equals("leftDown")) {
                crossingSteps = Math.max(1, (int) ((board.length - 1) + (board[row].length - 1)) / 2);
                movementDelay = calculateAgility(agilityRating, crossingSteps);
                movementDelay2 = calculateSpeed(speedRating, crossingSteps);
                currentTime = System.nanoTime();

                movementDelay3 = (int) ((movementDelay + movementDelay2) / 4.5);
                delayNanos = movementDelay3 * 1_000_000L;
                if (playerLastMoveTime[playerIndex] != 0
                        && currentTime - playerLastMoveTime[playerIndex] < delayNanos) {
                    return;
                }
                newRow++;
                newCol--;
                playerStamina[playerIndex] -= calculateStaminaDecrease(player2.getStamina());
            } else if (direction.equals("rightUp")) {
                crossingSteps = Math.max(1, (int) ((board.length - 1) + (board[row].length - 1)) / 2);
                movementDelay = calculateAgility(agilityRating, crossingSteps);
                movementDelay2 = calculateSpeed(speedRating, crossingSteps);
                currentTime = System.nanoTime();

                movementDelay3 = (int) ((movementDelay + movementDelay2) / 4.5);
                delayNanos = movementDelay3 * 1_000_000L;
                if (playerLastMoveTime[playerIndex] != 0
                        && currentTime - playerLastMoveTime[playerIndex] < delayNanos) {
                    return;
                }
                newRow--;
                newCol++;
                playerStamina[playerIndex] -= calculateStaminaDecrease(player2.getStamina());
            } else if (direction.equals("rightDown")) {
                crossingSteps = Math.max(1, (int) ((board.length - 1) + (board[row].length - 1)) / 2);
                movementDelay = calculateAgility(agilityRating, crossingSteps);
                movementDelay2 = calculateSpeed(speedRating, crossingSteps);
                currentTime = System.nanoTime();
                movementDelay3 = (int) ((movementDelay + movementDelay2) / 4.5);
                delayNanos = movementDelay3 * 1_000_000L;
                if (playerLastMoveTime[playerIndex] != 0
                        && currentTime - playerLastMoveTime[playerIndex] < delayNanos) {
                    return;
                }
                newRow++;
                newCol++;
                playerStamina[playerIndex] -= calculateStaminaDecrease(player2.getStamina());
            } else {
                return;
            }
        } else if (playerStamina[playerIndex] <= 0) {
            while (playerStamina[playerIndex] < 1000) {
                if (playerStamina[playerIndex] < 1000) {
                    long movementDelay4 = calculateStaminaRegenSpeed(player2.getStamina());
                    long currentTime4 = System.nanoTime();
                    long delayNanos4 = movementDelay4 * 1_000_000L;

                    if (playerLastRegenTime[playerIndex] == 0
                            || currentTime4 - playerLastRegenTime[playerIndex] >= delayNanos4) {
                        playerStamina[playerIndex] += calculateStaminaRegen(player2.getStamina());
                        playerStamina[playerIndex] = Math.min(1000, playerStamina[playerIndex]); // Cap at 1000

                        feild.updateBar(testStamina(playerStamina[playerIndex]));
                        feild.printField("BluePlayer" + playerIndex, playerStamina[playerIndex], hasBall,
                                mouse.calculateMouseLocation());

                        playerLastRegenTime[playerIndex] = currentTime4;
                    }
                }
            }
        }

        if (newRow == row && newCol == col) {
            return;
        }

        // Only prevent movement outside the actual board.
        if (newRow < 0 || newRow >= board.length || board[newRow] == null || newCol < 0
                || newCol >= board[newRow].length) {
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
        return;
    }

    public static void clearTerminal() {
        System.out.print("\033[H\033[2J\033[3J");
        System.out.flush();
    }

    public static void callMovement() throws IOException, InterruptedException {
        try (Terminal terminal = TerminalBuilder.terminal()) {
            terminal.enterRawMode();
            feild.printField("BluePlayer" + selectedPlayerIndex, stamina, hasBall,
                    mouse.calculateMouseLocation());

            while (true) {

                int inputValue = terminal.reader().read();
                int playerIndex = selectedPlayerIndex;

                if (inputValue == 'a' || inputValue == '4') {
                    move("left", player2.getSpeed(), player2.getAgility(), findPlayer(player));
                    feild.updateBar(testStamina(playerStamina[playerIndex]));
                    feild.printField("BluePlayer" + selectedPlayerIndex, stamina, hasBall,
                            mouse.calculateMouseLocation());
                } else if (inputValue == 'd' || inputValue == '6') {
                    move("right", player2.getSpeed(), player2.getAgility(), findPlayer(player));
                    feild.updateBar(testStamina(playerStamina[playerIndex]));
                    feild.printField("BluePlayer" + selectedPlayerIndex, stamina, hasBall,
                            mouse.calculateMouseLocation());
                } else if (inputValue == 'w' || inputValue == '8') {
                    move("up", player2.getSpeed(), player2.getAgility(), findPlayer(player));
                    feild.updateBar(testStamina(playerStamina[playerIndex]));
                    feild.printField("BluePlayer" + selectedPlayerIndex, stamina, hasBall,
                            mouse.calculateMouseLocation());
                } else if (inputValue == 's' || inputValue == '2') {
                    move("down", player2.getSpeed(), player2.getAgility(), findPlayer(player));
                    feild.updateBar(testStamina(playerStamina[playerIndex]));
                    feild.printField("BluePlayer" + selectedPlayerIndex, stamina, hasBall,
                            mouse.calculateMouseLocation());
                } else if (inputValue == '7') {
                    move("leftUp", player2.getSpeed(), player2.getAgility(), findPlayer(player));
                    feild.updateBar(testStamina(playerStamina[playerIndex]));
                    feild.printField("BluePlayer" + selectedPlayerIndex, stamina, hasBall,
                            mouse.calculateMouseLocation());
                } else if (inputValue == '9') {
                    move("rightUp", player2.getSpeed(), player2.getAgility(), findPlayer(player));
                    feild.updateBar(testStamina(playerStamina[playerIndex]));
                    feild.printField("BluePlayer" + selectedPlayerIndex, stamina, hasBall,
                            mouse.calculateMouseLocation());
                } else if (inputValue == '3') {
                    move("rightDown", player2.getSpeed(), player2.getAgility(), findPlayer(player));
                    feild.updateBar(testStamina(playerStamina[playerIndex]));
                    feild.printField("BluePlayer" + selectedPlayerIndex, stamina, hasBall,
                            mouse.calculateMouseLocation());
                } else if (inputValue == '1') {
                    move("leftDown", player2.getSpeed(), player2.getAgility(), findPlayer(player));
                    feild.updateBar(testStamina(playerStamina[playerIndex]));
                    feild.printField("BluePlayer" + selectedPlayerIndex, stamina, hasBall,
                            mouse.calculateMouseLocation());
                } else if (inputValue == 'e') {
                    switchPlayer();
                    feild.updateBar(testStamina(playerStamina[playerIndex]));
                    feild.printField("BluePlayer" + selectedPlayerIndex, stamina, hasBall,
                            mouse.calculateMouseLocation());
                } else if (inputValue == ' ' || inputValue == '0') {
                    jump(player2.getJumping(), player2.getSpeed(), findPlayer(player));
                } else if (inputValue == 'q') {
                    feild.printField("BluePlayer" + selectedPlayerIndex, stamina, pickUpBall(),
                            mouse.calculateMouseLocation());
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

        hasBall = false;

        selectedPlayerIndex = (selectedPlayerIndex + 1) % team.length;
        player = team[selectedPlayerIndex];
        pastDirection = " ";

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
        int movementDelay = 85;
        int movementDelay2 = 85;
        int movementDelay3 = 85;
        long delayNanos = movementDelay * 1_000_000L;
        long delayNanos2 = movementDelay2 * 1_000_000L;
        long delayNanos3 = movementDelay3 * 1_000_000L;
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
                feild.updateBar(testStamina(playerStamina[playerIndex]));
                feild.printField("BluePlayer" + selectedPlayerIndex, stamina, hasBall,
                        mouse.calculateMouseLocation());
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
                feild.updateBar(testStamina(playerStamina[playerIndex]));
                feild.printField("BluePlayer" + selectedPlayerIndex, stamina, hasBall,
                        mouse.calculateMouseLocation());

            }

        } else if (pastDirection.equals("right")) {
            // side movemrnt will be length + 1 for the extra move figure out acutla dynamic
            // movement
            if (length == 0) {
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
                    feild.updateBar(testStamina(playerStamina[playerIndex]));
                    feild.printField("BluePlayer" + selectedPlayerIndex, stamina, hasBall,
                            mouse.calculateMouseLocation());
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
                    feild.updateBar(testStamina(playerStamina[playerIndex]));
                    feild.printField("BluePlayer" + selectedPlayerIndex, stamina, hasBall,
                            mouse.calculateMouseLocation());
                }
            } else {
                // JumpStatus = ground = player is on the ground needs to be moved up
                // JumpStatus = moveToSpot = move the player to a spot to fullfill height
                // JumpStatus = move = move player for length
                // JumpStatus = moveToSpot2 = move player to the second spot
                // JumpStatus = downToGround = move player back down to the ground
                // JumpStatus = done = finsiehd the jump motion
                if (height == 0) {
                    return;
                }
                String jumpStatus = "ground";
                int jump = height;
                int move = length - 1;
                while (true) {
                    if (jumpStatus.equals("ground")) {
                        int i = 0;
                        while (i < jump) {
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
                            feild.updateBar(testStamina(playerStamina[playerIndex]));
                            feild.printField("BluePlayer" + selectedPlayerIndex, stamina, hasBall,
                                    mouse.calculateMouseLocation());
                        }
                        jumpStatus = "moveToSpot";
                        continue;
                    } else if (jumpStatus.equals("moveToSpot")) {
                        while (true) {
                            currentTime = System.nanoTime();
                            if (playerLastMoveTime[playerIndex] != 0
                                    && currentTime - playerLastMoveTime[playerIndex] < delayNanos) {
                                continue;
                            }

                            newRow--;
                            newCol++;
                            String destination = board[newRow][newCol];

                            playerLastMoveTime[playerIndex] = currentTime;
                            board[row][col] = playerUnderlyingTiles[playerIndex];
                            playerUnderlyingTiles[playerIndex] = destination;
                            board[newRow][newCol] = playerTile;
                            row = newRow;
                            col = newCol;
                            break;
                        }
                        feild.updateBar(testStamina(playerStamina[playerIndex]));
                        feild.printField("BluePlayer" + selectedPlayerIndex, stamina, hasBall,
                                mouse.calculateMouseLocation());
                        jumpStatus = "move";
                        continue;
                    } else if (jumpStatus.equals("move")) {
                        int i = 0;
                        while (i < move) {
                            currentTime = System.nanoTime();
                            if (playerLastMoveTime[playerIndex] != 0
                                    && currentTime - playerLastMoveTime[playerIndex] < delayNanos3) {
                                continue;
                            }
                            newCol++;
                            String destination = board[newRow][newCol];

                            playerLastMoveTime[playerIndex] = currentTime;
                            board[row][col] = playerUnderlyingTiles[playerIndex];
                            playerUnderlyingTiles[playerIndex] = destination;
                            board[newRow][newCol] = playerTile;
                            col = newCol;
                            i++;
                            feild.updateBar(testStamina(playerStamina[playerIndex]));
                            feild.printField("BluePlayer" + selectedPlayerIndex, stamina, hasBall,
                                    mouse.calculateMouseLocation());

                        }
                        jumpStatus = "moveToSpot2";
                        continue;
                    } else if (jumpStatus.equals("moveToSpot2")) {
                        while (true) {
                            currentTime = System.nanoTime();
                            if (playerLastMoveTime[playerIndex] != 0
                                    && currentTime - playerLastMoveTime[playerIndex] < delayNanos2) {
                                continue;
                            }
                            newRow++;
                            newCol++;
                            String destination = board[newRow][newCol];

                            playerLastMoveTime[playerIndex] = currentTime;
                            board[row][col] = playerUnderlyingTiles[playerIndex];
                            playerUnderlyingTiles[playerIndex] = destination;
                            board[newRow][newCol] = playerTile;
                            row = newRow;
                            col = newCol;
                            break;
                        }
                        feild.updateBar(testStamina(playerStamina[playerIndex]));
                        feild.printField("BluePlayer" + selectedPlayerIndex, stamina, hasBall,
                                mouse.calculateMouseLocation());
                        jumpStatus = "downToGround";
                        continue;
                    } else if (jumpStatus.equals("downToGround")) {
                        int i = 0;
                        while (i < jump) {
                            currentTime = System.nanoTime();
                            if (playerLastMoveTime[playerIndex] != 0
                                    && currentTime - playerLastMoveTime[playerIndex] < delayNanos2) {
                                continue;
                            }
                            newRow++;
                            String destination = board[newRow][newCol];

                            playerLastMoveTime[playerIndex] = currentTime;
                            board[row][col] = playerUnderlyingTiles[playerIndex];
                            playerUnderlyingTiles[playerIndex] = destination;
                            board[newRow][newCol] = playerTile;
                            row = newRow;
                            i++;
                            feild.updateBar(testStamina(playerStamina[playerIndex]));
                            feild.printField("BluePlayer" + selectedPlayerIndex, stamina, hasBall,
                                    mouse.calculateMouseLocation());
                        }
                        jumpStatus = "done";
                        continue;
                    } else if (jumpStatus.equals("done")) {
                        break;
                    }
                }
            }
        } else if (pastDirection.equals("left")) {
            if (length == 0) {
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
                    feild.updateBar(testStamina(playerStamina[playerIndex]));
                    feild.printField("BluePlayer" + selectedPlayerIndex, stamina, hasBall,
                            mouse.calculateMouseLocation());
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
                    feild.updateBar(testStamina(playerStamina[playerIndex]));
                    feild.printField("BluePlayer" + selectedPlayerIndex, stamina, hasBall,
                            mouse.calculateMouseLocation());
                }
            } else {
                // JumpStatus = ground = player is on the ground needs to be moved up
                // JumpStatus = moveToSpot = move the player to a spot to fullfill height
                // JumpStatus = move = move player for length
                // JumpStatus = moveToSpot2 = move player to the second spot
                // JumpStatus = downToGround = move player back down to the ground
                // JumpStatus = done = finsiehd the jump motion
                if (height == 0) {
                    return;
                }
                String jumpStatus = "ground";
                int jump = height;
                int move = length - 1;
                while (true) {
                    if (jumpStatus.equals("ground")) {
                        int i = 0;
                        while (i < jump) {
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
                            feild.updateBar(testStamina(playerStamina[playerIndex]));
                            feild.printField("BluePlayer" + selectedPlayerIndex, stamina, hasBall,
                                    mouse.calculateMouseLocation());
                        }
                        jumpStatus = "moveToSpot";
                        continue;
                    } else if (jumpStatus.equals("moveToSpot")) {
                        while (true) {
                            currentTime = System.nanoTime();
                            if (playerLastMoveTime[playerIndex] != 0
                                    && currentTime - playerLastMoveTime[playerIndex] < delayNanos) {
                                continue;
                            }

                            newRow--;
                            newCol--;
                            String destination = board[newRow][newCol];

                            playerLastMoveTime[playerIndex] = currentTime;
                            board[row][col] = playerUnderlyingTiles[playerIndex];
                            playerUnderlyingTiles[playerIndex] = destination;
                            board[newRow][newCol] = playerTile;
                            row = newRow;
                            col = newCol;
                            break;
                        }
                        feild.updateBar(testStamina(playerStamina[playerIndex]));
                        feild.printField("BluePlayer" + selectedPlayerIndex, stamina, hasBall,
                                mouse.calculateMouseLocation());
                        jumpStatus = "move";
                        continue;
                    } else if (jumpStatus.equals("move")) {
                        int i = 0;
                        while (i < move) {
                            currentTime = System.nanoTime();
                            if (playerLastMoveTime[playerIndex] != 0
                                    && currentTime - playerLastMoveTime[playerIndex] < delayNanos3) {
                                continue;
                            }
                            newCol--;
                            String destination = board[newRow][newCol];

                            playerLastMoveTime[playerIndex] = currentTime;
                            board[row][col] = playerUnderlyingTiles[playerIndex];
                            playerUnderlyingTiles[playerIndex] = destination;
                            board[newRow][newCol] = playerTile;
                            col = newCol;
                            i++;
                            feild.updateBar(testStamina(playerStamina[playerIndex]));
                            feild.printField("BluePlayer" + selectedPlayerIndex, stamina, hasBall,
                                    mouse.calculateMouseLocation());

                        }
                        jumpStatus = "moveToSpot2";
                        continue;
                    } else if (jumpStatus.equals("moveToSpot2")) {
                        while (true) {
                            currentTime = System.nanoTime();
                            if (playerLastMoveTime[playerIndex] != 0
                                    && currentTime - playerLastMoveTime[playerIndex] < delayNanos2) {
                                continue;
                            }
                            newRow++;
                            newCol--;
                            String destination = board[newRow][newCol];

                            playerLastMoveTime[playerIndex] = currentTime;
                            board[row][col] = playerUnderlyingTiles[playerIndex];
                            playerUnderlyingTiles[playerIndex] = destination;
                            board[newRow][newCol] = playerTile;
                            row = newRow;
                            col = newCol;
                            break;
                        }
                        feild.updateBar(testStamina(playerStamina[playerIndex]));
                        feild.printField("BluePlayer" + selectedPlayerIndex, stamina, hasBall,
                                mouse.calculateMouseLocation());
                        jumpStatus = "downToGround";
                        continue;
                    } else if (jumpStatus.equals("downToGround")) {
                        int i = 0;
                        while (i < jump) {
                            currentTime = System.nanoTime();
                            if (playerLastMoveTime[playerIndex] != 0
                                    && currentTime - playerLastMoveTime[playerIndex] < delayNanos2) {
                                continue;
                            }
                            newRow++;
                            String destination = board[newRow][newCol];

                            playerLastMoveTime[playerIndex] = currentTime;
                            board[row][col] = playerUnderlyingTiles[playerIndex];
                            playerUnderlyingTiles[playerIndex] = destination;
                            board[newRow][newCol] = playerTile;
                            row = newRow;
                            i++;
                            feild.updateBar(testStamina(playerStamina[playerIndex]));
                            feild.printField("BluePlayer" + selectedPlayerIndex, stamina, hasBall,
                                    mouse.calculateMouseLocation());
                        }
                        jumpStatus = "done";
                        continue;
                    } else if (jumpStatus.equals("done")) {
                        break;
                    }
                }
            }

        } else if (pastDirection.equals("up")) {

        } else if (pastDirection.equals("down")) {

        }
        playerPosition[0] = row;
        playerPosition[1] = col;
        int jumpTax = (length + (height * 2)) * 3;
        playerStamina[playerIndex] -= calculateStaminaDecrease(player2.getStamina()) + jumpTax;
        return;
    }

    // Calculate Stamina speed deduction length here
    public static int calculateStaminaDecrease(int staminaRating) {
        double percentage = (staminaRating / 100.0);
        int range = 140;
        int min = 10;
        int number = (int) (range - (range * percentage));
        int finalNumber = (int) (number + min);
        return finalNumber;
    }

    // Calculate Stamine speed deduction speed here
    public static int calculateStaminaSpeed(int staminaRating) {
        int rating = Math.max(1, Math.min(99, staminaRating));
        double crossingTimeMillis = 10_000.0 * (99.0 / rating);
        return Math.max(1, (int) Math.round((crossingTimeMillis / 100) * 2));
    }

    // Calculate Stamina regen here
    public static int calculateStaminaRegen(int staminaRating) {
        double percentage = 1 - (staminaRating / 100.0);
        int range = 140;
        int min = 10;
        int number = (int) (range - (range * percentage));
        int finalNumber = (int) (number + min);
        return finalNumber;

    }

    public static int calculateStaminaRegenSpeed(int staminaRating) {
        int rating = Math.max(1, Math.min(99, staminaRating));
        // Example: 99 rating = 100ms delay, 1 rating = 9,900ms (9.9s) delay
        double delayMillis = 100.0 * (99.0 * 3 / rating * 2);
        return Math.max(1, (int) Math.round(delayMillis));
    }

    public static String[] testStamina(int stamina) {
        String[] array = new String[20];
        if (stamina > 950) {
            array[0] = greenColor;
            array[1] = greenColor;
            array[2] = greenColor;
            array[3] = greenColor;
            array[4] = greenColor;
            array[5] = greenColor;
            array[6] = greenColor;
            array[7] = greenColor;
            array[8] = greenColor;
            array[9] = greenColor;
            array[10] = greenColor;
            array[11] = greenColor;
            array[12] = greenColor;
            array[13] = greenColor;
            array[14] = greenColor;
            array[15] = greenColor;
            array[16] = greenColor;
            array[17] = greenColor;
            array[18] = greenColor;
            array[19] = greenColor;
            return array;
        } else if (stamina > 900 && stamina <= 950) {
            array[0] = greenColor;
            array[1] = greenColor;
            array[2] = greenColor;
            array[3] = greenColor;
            array[4] = greenColor;
            array[5] = greenColor;
            array[6] = greenColor;
            array[7] = greenColor;
            array[8] = greenColor;
            array[9] = greenColor;
            array[10] = greenColor;
            array[11] = greenColor;
            array[12] = greenColor;
            array[13] = greenColor;
            array[14] = greenColor;
            array[15] = greenColor;
            array[16] = greenColor;
            array[17] = greenColor;
            array[18] = greenColor;
            array[19] = whiteColor;
            return array;
        } else if (stamina > 850 && stamina <= 900) {
            array[0] = greenColor;
            array[1] = greenColor;
            array[2] = greenColor;
            array[3] = greenColor;
            array[4] = greenColor;
            array[5] = greenColor;
            array[6] = greenColor;
            array[7] = greenColor;
            array[8] = greenColor;
            array[9] = greenColor;
            array[10] = greenColor;
            array[11] = greenColor;
            array[12] = greenColor;
            array[13] = greenColor;
            array[14] = greenColor;
            array[15] = greenColor;
            array[16] = greenColor;
            array[17] = greenColor;
            array[18] = whiteColor;
            array[19] = whiteColor;
            return array;
        } else if (stamina > 800 && stamina <= 850) {
            array[0] = greenColor;
            array[1] = greenColor;
            array[2] = greenColor;
            array[3] = greenColor;
            array[4] = greenColor;
            array[5] = greenColor;
            array[6] = greenColor;
            array[7] = greenColor;
            array[8] = greenColor;
            array[9] = greenColor;
            array[10] = greenColor;
            array[11] = greenColor;
            array[12] = greenColor;
            array[13] = greenColor;
            array[14] = greenColor;
            array[15] = greenColor;
            array[16] = greenColor;
            array[17] = whiteColor;
            array[18] = whiteColor;
            array[19] = whiteColor;
            return array;
        } else if (stamina > 750 && stamina <= 800) {
            array[0] = greenColor;
            array[1] = greenColor;
            array[2] = greenColor;
            array[3] = greenColor;
            array[4] = greenColor;
            array[5] = greenColor;
            array[6] = greenColor;
            array[7] = greenColor;
            array[8] = greenColor;
            array[9] = greenColor;
            array[10] = greenColor;
            array[11] = greenColor;
            array[12] = greenColor;
            array[13] = greenColor;
            array[14] = greenColor;
            array[15] = greenColor;
            array[16] = whiteColor;
            array[17] = whiteColor;
            array[18] = whiteColor;
            array[19] = whiteColor;
            return array;
        } else if (stamina > 700 && stamina <= 750) {
            array[0] = greenColor;
            array[1] = greenColor;
            array[2] = greenColor;
            array[3] = greenColor;
            array[4] = greenColor;
            array[5] = greenColor;
            array[6] = greenColor;
            array[7] = greenColor;
            array[8] = greenColor;
            array[9] = greenColor;
            array[10] = greenColor;
            array[11] = greenColor;
            array[12] = greenColor;
            array[13] = greenColor;
            array[14] = greenColor;
            array[15] = whiteColor;
            array[16] = whiteColor;
            array[17] = whiteColor;
            array[18] = whiteColor;
            array[19] = whiteColor;
            return array;
        } else if (stamina > 650 && stamina <= 700) {
            array[0] = greenColor;
            array[1] = greenColor;
            array[2] = greenColor;
            array[3] = greenColor;
            array[4] = greenColor;
            array[5] = greenColor;
            array[6] = greenColor;
            array[7] = greenColor;
            array[8] = greenColor;
            array[9] = greenColor;
            array[10] = greenColor;
            array[11] = greenColor;
            array[12] = greenColor;
            array[13] = greenColor;
            array[14] = whiteColor;
            array[15] = whiteColor;
            array[16] = whiteColor;
            array[17] = whiteColor;
            array[18] = whiteColor;
            array[19] = whiteColor;
            return array;
        } else if (stamina > 600 && stamina <= 650) {
            array[0] = greenColor;
            array[1] = greenColor;
            array[2] = greenColor;
            array[3] = greenColor;
            array[4] = greenColor;
            array[5] = greenColor;
            array[6] = greenColor;
            array[7] = greenColor;
            array[8] = greenColor;
            array[9] = greenColor;
            array[10] = greenColor;
            array[11] = greenColor;
            array[12] = greenColor;
            array[13] = whiteColor;
            array[14] = whiteColor;
            array[15] = whiteColor;
            array[16] = whiteColor;
            array[17] = whiteColor;
            array[18] = whiteColor;
            array[19] = whiteColor;
            return array;
        } else if (stamina > 550 && stamina <= 600) {
            array[0] = greenColor;
            array[1] = greenColor;
            array[2] = greenColor;
            array[3] = greenColor;
            array[4] = greenColor;
            array[5] = greenColor;
            array[6] = greenColor;
            array[7] = greenColor;
            array[8] = greenColor;
            array[9] = greenColor;
            array[10] = greenColor;
            array[11] = greenColor;
            array[12] = whiteColor;
            array[13] = whiteColor;
            array[14] = whiteColor;
            array[15] = whiteColor;
            array[16] = whiteColor;
            array[17] = whiteColor;
            array[18] = whiteColor;
            array[19] = whiteColor;
            return array;
        } else if (stamina > 500 && stamina <= 550) {
            array[0] = greenColor;
            array[1] = greenColor;
            array[2] = greenColor;
            array[3] = greenColor;
            array[4] = greenColor;
            array[5] = greenColor;
            array[6] = greenColor;
            array[7] = greenColor;
            array[8] = greenColor;
            array[9] = greenColor;
            array[10] = greenColor;
            array[11] = whiteColor;
            array[12] = whiteColor;
            array[13] = whiteColor;
            array[14] = whiteColor;
            array[15] = whiteColor;
            array[16] = whiteColor;
            array[17] = whiteColor;
            array[18] = whiteColor;
            array[19] = whiteColor;
            return array;
        } else if (stamina > 450 && stamina <= 500) {
            array[0] = greenColor;
            array[1] = greenColor;
            array[2] = greenColor;
            array[3] = greenColor;
            array[4] = greenColor;
            array[5] = greenColor;
            array[6] = greenColor;
            array[7] = greenColor;
            array[8] = greenColor;
            array[9] = greenColor;
            array[10] = whiteColor;
            array[11] = whiteColor;
            array[12] = whiteColor;
            array[13] = whiteColor;
            array[14] = whiteColor;
            array[15] = whiteColor;
            array[16] = whiteColor;
            array[17] = whiteColor;
            array[18] = whiteColor;
            array[19] = whiteColor;
            return array;
        } else if (stamina > 400 && stamina <= 450) {
            array[0] = greenColor;
            array[1] = greenColor;
            array[2] = greenColor;
            array[3] = greenColor;
            array[4] = greenColor;
            array[5] = greenColor;
            array[6] = greenColor;
            array[7] = greenColor;
            array[8] = greenColor;
            array[9] = whiteColor;
            array[10] = whiteColor;
            array[11] = whiteColor;
            array[12] = whiteColor;
            array[13] = whiteColor;
            array[14] = whiteColor;
            array[15] = whiteColor;
            array[16] = whiteColor;
            array[17] = whiteColor;
            array[18] = whiteColor;
            array[19] = whiteColor;
            return array;
        } else if (stamina > 350 && stamina <= 400) {
            array[0] = greenColor;
            array[1] = greenColor;
            array[2] = greenColor;
            array[3] = greenColor;
            array[4] = greenColor;
            array[5] = greenColor;
            array[6] = greenColor;
            array[7] = greenColor;
            array[8] = whiteColor;
            array[9] = whiteColor;
            array[10] = whiteColor;
            array[11] = whiteColor;
            array[12] = whiteColor;
            array[13] = whiteColor;
            array[14] = whiteColor;
            array[15] = whiteColor;
            array[16] = whiteColor;
            array[17] = whiteColor;
            array[18] = whiteColor;
            array[19] = whiteColor;
            return array;
        } else if (stamina > 300 && stamina <= 350) {
            array[0] = greenColor;
            array[1] = greenColor;
            array[2] = greenColor;
            array[3] = greenColor;
            array[4] = greenColor;
            array[5] = greenColor;
            array[6] = greenColor;
            array[7] = whiteColor;
            array[8] = whiteColor;
            array[9] = whiteColor;
            array[10] = whiteColor;
            array[11] = whiteColor;
            array[12] = whiteColor;
            array[13] = whiteColor;
            array[14] = whiteColor;
            array[15] = whiteColor;
            array[16] = whiteColor;
            array[17] = whiteColor;
            array[18] = whiteColor;
            array[19] = whiteColor;
            return array;
        } else if (stamina > 250 && stamina <= 300) {
            array[0] = greenColor;
            array[1] = greenColor;
            array[2] = greenColor;
            array[3] = greenColor;
            array[4] = greenColor;
            array[5] = greenColor;
            array[6] = whiteColor;
            array[7] = whiteColor;
            array[8] = whiteColor;
            array[9] = whiteColor;
            array[10] = whiteColor;
            array[11] = whiteColor;
            array[12] = whiteColor;
            array[13] = whiteColor;
            array[14] = whiteColor;
            array[15] = whiteColor;
            array[16] = whiteColor;
            array[17] = whiteColor;
            array[18] = whiteColor;
            array[19] = whiteColor;
            return array;
        } else if (stamina > 200 && stamina <= 250) {
            array[0] = greenColor;
            array[1] = greenColor;
            array[2] = greenColor;
            array[3] = greenColor;
            array[4] = greenColor;
            array[5] = whiteColor;
            array[6] = whiteColor;
            array[7] = whiteColor;
            array[8] = whiteColor;
            array[9] = whiteColor;
            array[10] = whiteColor;
            array[11] = whiteColor;
            array[12] = whiteColor;
            array[13] = whiteColor;
            array[14] = whiteColor;
            array[15] = whiteColor;
            array[16] = whiteColor;
            array[17] = whiteColor;
            array[18] = whiteColor;
            array[19] = whiteColor;
            return array;
        } else if (stamina > 150 && stamina <= 200) {
            array[0] = greenColor;
            array[1] = greenColor;
            array[2] = greenColor;
            array[3] = greenColor;
            array[4] = whiteColor;
            array[5] = whiteColor;
            array[6] = whiteColor;
            array[7] = whiteColor;
            array[8] = whiteColor;
            array[9] = whiteColor;
            array[10] = whiteColor;
            array[11] = whiteColor;
            array[12] = whiteColor;
            array[13] = whiteColor;
            array[14] = whiteColor;
            array[15] = whiteColor;
            array[16] = whiteColor;
            array[17] = whiteColor;
            array[18] = whiteColor;
            array[19] = whiteColor;
            return array;
        } else if (stamina > 100 && stamina <= 150) {
            array[0] = greenColor;
            array[1] = greenColor;
            array[2] = greenColor;
            array[3] = whiteColor;
            array[4] = whiteColor;
            array[5] = whiteColor;
            array[6] = whiteColor;
            array[7] = whiteColor;
            array[8] = whiteColor;
            array[9] = whiteColor;
            array[10] = whiteColor;
            array[11] = whiteColor;
            array[12] = whiteColor;
            array[13] = whiteColor;
            array[14] = whiteColor;
            array[15] = whiteColor;
            array[16] = whiteColor;
            array[17] = whiteColor;
            array[18] = whiteColor;
            array[19] = whiteColor;
            return array;
        } else if (stamina > 50 && stamina <= 100) {
            array[0] = greenColor;
            array[1] = greenColor;
            array[2] = whiteColor;
            array[3] = whiteColor;
            array[4] = whiteColor;
            array[5] = whiteColor;
            array[6] = whiteColor;
            array[7] = whiteColor;
            array[8] = whiteColor;
            array[9] = whiteColor;
            array[10] = whiteColor;
            array[11] = whiteColor;
            array[12] = whiteColor;
            array[13] = whiteColor;
            array[14] = whiteColor;
            array[15] = whiteColor;
            array[16] = whiteColor;
            array[17] = whiteColor;
            array[18] = whiteColor;
            array[19] = whiteColor;
            return array;
        } else if (stamina > 0 && stamina <= 50) {
            array[0] = greenColor;
            array[1] = whiteColor;
            array[2] = whiteColor;
            array[3] = whiteColor;
            array[4] = whiteColor;
            array[5] = whiteColor;
            array[6] = whiteColor;
            array[7] = whiteColor;
            array[8] = whiteColor;
            array[9] = whiteColor;
            array[10] = whiteColor;
            array[11] = whiteColor;
            array[12] = whiteColor;
            array[13] = whiteColor;
            array[14] = whiteColor;
            array[15] = whiteColor;
            array[16] = whiteColor;
            array[17] = whiteColor;
            array[18] = whiteColor;
            array[19] = whiteColor;
            return array;
        } else if (stamina <= 0) {
            array[0] = whiteColor;
            array[1] = whiteColor;
            array[2] = whiteColor;
            array[3] = whiteColor;
            array[4] = whiteColor;
            array[5] = whiteColor;
            array[6] = whiteColor;
            array[7] = whiteColor;
            array[8] = whiteColor;
            array[9] = whiteColor;
            array[10] = whiteColor;
            array[11] = whiteColor;
            array[12] = whiteColor;
            array[13] = whiteColor;
            array[14] = whiteColor;
            array[15] = whiteColor;
            array[16] = whiteColor;
            array[17] = whiteColor;
            array[18] = whiteColor;
            array[19] = whiteColor;
            return array;
        }
        return array;
    }

    // allows defense to tackle offense if they have the ball
    public void tackle(Player firstPlayer, Player secondPlayer, String teamOnOffense) {

    }

    // allows the offense to block the defense
    public void block(Player firstPlayer, Player secondPlayer, String teamOnOffense) {

    }

    // allows any player to pick up ball
    // now make it to where it actually picks the ball up
    // set up a underlyign tile list thing that starts at white and changes
    public static boolean pickUpBall() {
        int playerIndex = selectedPlayerIndex;
        if (!hasBall) {
            if (playerUnderlyingTiles[playerIndex].equals("\u001b[48;5;94m  \u001b[0m")) {
                hasBall = true;
                return true;
            } else {
                hasBall = false;
                return false;
            }
        } else {
            return true;
        }
    }

    // drop the ball
    public static void dropBall() {

    }

    // allows the user to throw the ball and it follow the curve
    public void throwBall(Curve curve) {

    }

}