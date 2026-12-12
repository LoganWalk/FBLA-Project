
import java.io.Console;
import java.awt.*;
import org.jline.terminal.Terminal;
import org.jline.terminal.TerminalBuilder;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;

public class Mouse {
    public int[] location = new int[2];
    private Field field;
    public final int minX = 238;
    public final int minY = 287;
    public final int maxX = 1130;
    public final int maxY = 775;
    public final int xVariable = ((maxX - minX) / 140);
    public final int yVariable = ((maxY - minY) / 55);
    public int count = 0;

    public Mouse(Field field) {
        this.field = field;
    }

    public static void main(String[] args) throws InterruptedException {

    }

    public int[] calculateMouseLocation() throws InterruptedException, IOException {
        // mouse start position: (698,625)

        // terminal 442x63
        // zoom -4

        int number1 = 0;
        int number2 = 0;
        int middleX = (int) ((minX + maxX) / 2);
        int middleY = (int) ((minY + maxY) / 2);
        int xStart = 698;
        int yStart = 625;

        myLoop: while (true) {
            PointerInfo pointer = MouseInfo.getPointerInfo();
            if (pointer != null) {
                Point p = pointer.getLocation();
                if (count == 0) {
                    int n1 = p.x - xStart;
                    int n2 = p.y - yStart;
                    try {
                        Robot robot = new Robot();
                        int x = n1;
                        int y = n2;
                        robot.mouseMove(x, y);

                    } catch (AWTException e) {
                        e.printStackTrace();
                    }

                    count++;
                }
                if (p.x < maxX && p.x > minX && p.y < maxY && p.y > minY) {
                    location[0] = p.x;
                    location[1] = p.y;
                    System.out.printf("(%d,%d)", location[0], location[1]);
                    break;
                } else {

                    if (p.x < minX) {

                        number1 = middleX;
                    } else if (p.x > maxX) {

                        number1 = middleX;
                    }
                    if (p.y < minY) {

                        number2 = middleY;
                    } else if (p.y > maxY) {

                        number2 = middleY;
                    }
                    try {
                        Robot robot = new Robot();
                        int x = number1;
                        int y = number2;
                        robot.mouseMove(x, y);

                    } catch (AWTException e) {
                        e.printStackTrace();
                    }
                    location[0] = number1;
                    location[1] = number2;
                    continue;

                }
            } else {
                continue;
            }

        }
        int[] array = getGridPosition();
        return array;
    }

    public int[] getLocation() {
        return location;
    }

    public int[] getGridPosition() {
        // l40 yards long
        // 55 yards height
        // 6xVariable10
        // 140 * 55 = xVariable,xVariable00 - (20 * 55(white lines)) = 6,600
        // 1216 - 316 = yVariable00 length
        // xVariablexVariable4 - 284 = 4yVariable0 height
        // field[3][3] = mouse(316,284);
        // yVariable00/ 140 = xVariable;
        // 4yVariable0 / 55 = yVariable;
        // field[3][4] = mouse(323,284);
        // field[4][3] = mouse(316,2yVariable3);
        // if closer to 316 than 323 then box would be field[3][3];

        int xValue = location[0];
        int yValue = location[1];
        ArrayList<Integer> xValues = new ArrayList<>();
        ArrayList<Integer> yValues = new ArrayList<>();
        int count = minX;
        int count2 = minY;
        while (count < maxX) {
            xValues.add(count);
            count += xVariable;
        }
        while (count2 < maxY) {
            yValues.add(count2);
            count2 += yVariable;
        }

        int[] answer = new int[2];
        int number1 = 0;
        int number2 = 0;
        int increment = 1;
        boolean testX = true;
        boolean testY = false;
        int gridXValue = 0;
        int gridYValue = 0;

        while (true) {
            if (testX) {
                if (increment == xValues.size()) {
                    increment = 1;
                }

                if (xValues.get(increment - 1) == xValue) {
                    gridXValue = xValue;
                    testX = false;
                    testY = true;
                    increment = 1;
                    continue;
                } else if (xValues.get(increment - 1) < xValues.get(increment)) {
                    number1 = xValue - xValues.get(increment - 1);
                    number2 = xValue - xValues.get(increment);
                    if (number1 < 0) {
                        number1 *= -1;
                    }
                    if (number2 < 0) {
                        number2 *= -1;
                    }
                    if (number1 >= xVariable + 1 && number2 >= xVariable + 1) {
                        increment++;
                        continue;
                    } else if (number1 >= xVariable + 1) {
                        gridXValue = number2;
                        testX = false;
                        testY = true;
                        increment = 1;
                        continue;
                    } else if (number2 >= xVariable + 1) {
                        gridXValue = number1;
                        testX = false;
                        testY = true;
                        increment = 1;
                        continue;
                    }
                    if (number1 < number2) {
                        gridXValue = number1;
                        testX = false;
                        testY = true;
                        increment = 1;
                        continue;
                    } else {
                        gridXValue = number2;
                        testX = false;
                        testY = true;
                        increment = 1;
                        continue;
                    }
                }
                increment++;
                continue;
            } else if (testY) {
                if (increment == yValues.size()) {
                    increment = 1;
                }

                if (yValues.get(increment - 1) == yValue) {
                    gridYValue = yValue;
                    break;
                } else if (yValues.get(increment - 1) < yValues.get(increment)) {
                    number1 = yValue - yValues.get(increment - 1);
                    number2 = yValue - yValues.get(increment);
                    if (number1 < 0) {
                        number1 *= -1;
                    }
                    if (number2 < 0) {
                        number2 *= -1;
                    }
                    if (number1 >= yVariable + 1 && number2 >= yVariable + 1) {
                        increment++;
                        continue;
                    } else if (number1 >= yVariable + 1) {
                        gridXValue = number2;
                        break;
                    } else if (number2 >= yVariable + 1) {
                        gridXValue = number1;
                        break;
                    }
                    if (number1 < number2) {
                        gridYValue = number1;
                        break;
                    } else {
                        gridYValue = number2;
                        break;
                    }
                }
                increment++;
                continue;
            }

        }
        int xGrid = ((gridXValue - minX) / xVariable) + 3;
        int yGrid = ((gridYValue - minY) / yVariable) + 3;

        answer[0] = xGrid;
        answer[1] = yGrid;

        return answer;
    }
}
