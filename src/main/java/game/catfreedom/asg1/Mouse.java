package game.catfreedom.asg1;

import java.util.Random;

public class Mouse {
    static final double SPEED = 1.5;
    private double x, y;           // Current position
    private double directionX = 1; // Direction vector
    private double directionY = 0;
    private static final double CIRCLE_DISTANCE = 1.0;  // Distance to the circle center
    private static final double CIRCLE_RADIUS = 0.5;    // Radius of the wander circle
    private static final double ANGLE_CHANGE = 0.3;     // Maximum angle change per update
    private double wanderAngle = 0;  // Current angle on the circle
    private static Random random = new Random();


    public void wander() {
        // Update wander angle
        wanderAngle += (random.nextDouble() * 2 - 1) * ANGLE_CHANGE;

        // Calculate the center of the circle
        double circleX = x + directionX * CIRCLE_DISTANCE;
        double circleY = y + directionY * CIRCLE_DISTANCE;

        // Calculate the displacement force
        double displacementX = Math.cos(wanderAngle) * CIRCLE_RADIUS;
        double displacementY = Math.sin(wanderAngle) * CIRCLE_RADIUS;

        // Calculate target position
        double targetX = circleX + displacementX;
        double targetY = circleY + displacementY;

        // Calculate steering force
        double steeringX = targetX - x;
        double steeringY = targetY - y;

        // Normalize and scale by speed
        double length = Math.sqrt(steeringX * steeringX + steeringY * steeringY);
        if (length > 0) {
            steeringX = (steeringX / length) * SPEED;
            steeringY = (steeringY / length) * SPEED;
        }

        // Update position
        x += steeringX;
        y += steeringY;

        // Update direction
        length = Math.sqrt(steeringX * steeringX + steeringY * steeringY);
        if (length > 0) {
            directionX = steeringX / length;
            directionY = steeringY / length;
        }
    }

    public static int[] spawn() {
        int[] spawn = new int[2];
        
        // Using the GameController constants
        final double GAME_AREA_X = 75;
        final double GAME_AREA_Y = 185;
        final double GAME_AREA_WIDTH = 1200;
        final double GAME_AREA_HEIGHT = 700;
        
        switch(random.nextInt(8)) {
            case 0: // Top left
                spawn[0] = (int) GAME_AREA_X;
                spawn[1] = (int) GAME_AREA_Y;
                break;
            case 1: // Top middle
                spawn[0] = (int) (GAME_AREA_X + GAME_AREA_WIDTH / 2);
                spawn[1] = (int) GAME_AREA_Y;
                break;
            case 2: // Top right
                spawn[0] = (int) (GAME_AREA_X + GAME_AREA_WIDTH);
                spawn[1] = (int) GAME_AREA_Y;
                break;
            case 3: // Middle right
                spawn[0] = (int) (GAME_AREA_X + GAME_AREA_WIDTH);
                spawn[1] = (int) (GAME_AREA_Y + GAME_AREA_HEIGHT / 2);
                break;
            case 4: // Bottom right
                spawn[0] = (int) (GAME_AREA_X + GAME_AREA_WIDTH);
                spawn[1] = (int) (GAME_AREA_Y + GAME_AREA_HEIGHT);
                break;
            case 5: // Bottom middle
                spawn[0] = (int) (GAME_AREA_X + GAME_AREA_WIDTH / 2);
                spawn[1] = (int) (GAME_AREA_Y + GAME_AREA_HEIGHT);
                break;
            case 6: // Bottom left
                spawn[0] = (int) GAME_AREA_X;
                spawn[1] = (int) (GAME_AREA_Y + GAME_AREA_HEIGHT);
                break;
            case 7: // Middle left
                spawn[0] = (int) GAME_AREA_X;
                spawn[1] = (int) (GAME_AREA_Y + GAME_AREA_HEIGHT / 2);
                break;
        }
        return spawn;
    }

    // Getters and setters for position
    public double getX() { return x; }
    public double getY() { return y; }
    public void setX(double x) { this.x = x; }
    public void setY(double y) { this.y = y; }
}