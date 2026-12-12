public class Curve {
    private Mouse mouseLocation;
    private Player player;

    public Curve(Mouse mouseLocation, Player player) {
        this.mouseLocation = mouseLocation;
        this.player = player;
    }
    /*
     * -calculateCurve
     * -findDropZone
     * -calculateDropZone
     * -displayCurve
     * -findCurvePoints
     * Farthest throw would be 80 yards
     * to make the curve bascially think about solving the curve then imagining it
     * snd seeing what squares it lies on and change them to a different color
     * representing the line
     * 
     * y = y0 + x * tan(theta) - (g * x^2) / (2 * v0^2 * cos(theta)^2)
     * (highest point of the trajectory) = (height of the player) + (distance
     * bewteen player and mouse) * (gravity * (distance bewteen player and mouse)^2)
     * / (2 * (intial velocity based off the players throw power)^2 * cos(launch
     * angle)^2)
     * 
     * y = Vertical height (the height of the object at distance x)
     * y0 = Initial height (starting height off the ground; use 0 if starting on
     * the ground)
     * x = Horizontal distance (how far forward the object has traveled)
     * theta = Launch angle (the angle at which the object is launched; check if
     * your tool uses degrees or radians)
     * g = Gravity (9.8 if using meters and seconds, or 32.2 if using feet and
     * seconds)
     * v0 = Initial velocity (the starting speed of the object).
     * 
     * 
     * Use this to find launch angle if you know the initial velocity and the
     * desired range.
     * theta = 0.5 * asin((g * R) / v0^2)
     * (angle the player throws it at) = 0.5 * asin(((gravity * (distance bewteen
     * player and mouse)) / (intial velocity based off the players throw power)^2))
     * 
     * 
     * Variables Spelled Out
     * 
     * • theta = Launch angle (output will be in radians or degrees depending on
     * your calculator's settings)
     * • g = Gravity (9.8 for meters/seconds, or 32.2 for feet/seconds)
     * • R = Total horizontal distance (the range, or how far it goes before hitting
     * the ground)
     * • v0 = Initial velocity (the starting speed of the object)
     * 
     * 
     * Equation to get second angle:theta_high = 90 - theta
     * 
     * 
     * Impossible distances: If the number inside asin(...) is greater than 1, the
     * target is too far away for that initial speed to reach, and your calculator
     * will give a domain error.
     * Use the throw power to calculate initial velocity
     * The curve would use the height and the landing spot and starting spot. There
     * would be 9 points. Landing spot-point-point-point-highest
     * spot-point-point-point-starting spot
     * 
     * 
     * It will calculate a spot bewteen the landing spot and highest spot and the
     * highest spot and starting spot. Then it will calculate points bewteen the
     * landing spot and middle point, middle point and highest spot, then highest
     * apot abd middle point, then middle point and starting spot. It would
     * calculate to make sure that the line is on these points
     * 
     * 
     * It would use a rounding grid system to make sure that the spots on the feild
     * can accurately display the curve.
     * 
     * 
     * Then you will make a landing zone which the size is based off the throwers
     * accuracy.
     */

}