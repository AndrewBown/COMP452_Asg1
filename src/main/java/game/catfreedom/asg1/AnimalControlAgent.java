package game.catfreedom.asg1;

import javafx.scene.image.ImageView;

import java.util.List;
import java.util.Random;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.image.PixelReader;

public class AnimalControlAgent {
    static final double SPEED = 1.0;
    private double x, y;           // Current position
    private double velocityX = 1;  // Current velocity
    private double velocityY = 0;
    private static Random random = new Random();
    private boolean active = true;

    // Using the same game area constants as Mouse
    private static final double GAME_AREA_X = 75;
    private static final double GAME_AREA_Y = 185;
    private static final double GAME_AREA_WIDTH = 1200;
    private static final double GAME_AREA_HEIGHT = 700;

    // Flocking behavior weights
    private static final double MIN_SEPARATION = 151.0; // Minimum distance between agents
    private static final double SEPARATION_WEIGHT = 3.0; // Increased from 1.5 to make separation stronger
    private static final double ALIGNMENT_WEIGHT = 1.0;
    private static final double COHESION_WEIGHT = 1.0;
    private static final double PURSUIT_WEIGHT = 2.0;   // Weight for pursuing the player
    private static final double NEIGHBOR_RADIUS = 100;  // Radius to consider neighbors
    private boolean returningToSpawn = false;
    private double spawnX;
    private double spawnY;
    private static final double RETURN_SPEED = 2.0; // Faster speed when returning to spawn
    private double originalSpawnX;
    private double originalSpawnY;

    // Add these new fields
    private double lastX = -1;
    private double lastY = -1;
    private int stuckCounter = 0;
    private static final int STUCK_THRESHOLD = 30;
    private static final double STUCK_DISTANCE = 0.1;

    // Add a method to set the original spawn point
    public void setOriginalSpawn(double x, double y) {
        this.originalSpawnX = x;
        this.originalSpawnY = y;
    }
    public void flock(List<AnimalControlAgent> agents, double playerX, double playerY) {
        if (returningToSpawn) {
            moveToSpawn();
            return;  // Skip all flocking behavior when returning to spawn
        }

        // Normal flocking behavior (only executed when not returning to spawn)
        double[] separation = separate(agents);
        double[] alignment = align(agents);
        double[] cohesion = cohere(agents);
        double[] pursuit = pursue(playerX, playerY);

        // Combine all forces
        double forceX = separation[0] * SEPARATION_WEIGHT +
                       alignment[0] * ALIGNMENT_WEIGHT +
                       cohesion[0] * COHESION_WEIGHT +
                       pursuit[0] * PURSUIT_WEIGHT;
        double forceY = separation[1] * SEPARATION_WEIGHT +
                       alignment[1] * ALIGNMENT_WEIGHT +
                       cohesion[1] * COHESION_WEIGHT +
                       pursuit[1] * PURSUIT_WEIGHT;

        // Update velocity
        velocityX += forceX;
        velocityY += forceY;

        // Normalize and scale velocity
        double length = Math.sqrt(velocityX * velocityX + velocityY * velocityY);
        if (length > 0) {
            velocityX = (velocityX / length) * SPEED;
            velocityY = (velocityY / length) * SPEED;
        }

        // Update position
        x += velocityX;
        y += velocityY;
    }

    private void moveToSpawn() {
        // Calculate direction to spawn point
        double dx = originalSpawnX - x;
        double dy = originalSpawnY - y;
        double distance = Math.sqrt(dx * dx + dy * dy);

        if (distance < 20) {
            x = originalSpawnX;
            y = originalSpawnY;
            velocityX = 0;
            velocityY = 0;
            shouldBeRemoved = true;  // Mark for removal
            return;
        }

        // Calculate direct movement to spawn point
        x += (dx / distance) * RETURN_SPEED;
        y += (dy / distance) * RETURN_SPEED;
    }

    public void setReturnToSpawn(boolean returning, double spawnX, double spawnY) {
        this.returningToSpawn = returning;
        this.spawnX = spawnX;
        this.spawnY = spawnY;
        if (returning) {
            // Reset velocities when starting to return
            velocityX = 0;
            velocityY = 0;
        }
    }

    private double[] pursue(double targetX, double targetY) {
        double[] force = {0, 0};

        // Calculate direction to player
        double dx = targetX - x;
        double dy = targetY - y;

        // Normalize the direction
        double distance = Math.sqrt(dx * dx + dy * dy);
        if (distance > 0) {
            force[0] = dx / distance;
            force[1] = dy / distance;
        }

        return force;
    }

    private double[] separate(List<AnimalControlAgent> animals) {
        double[] force = {0, 0};
        int count = 0;

        for (AnimalControlAgent other : animals) {
            if (other != this) {
                double dx = x - other.getX();
                double dy = y - other.getY();
                double distance = Math.sqrt(dx * dx + dy * dy);

            if (distance < MIN_SEPARATION) {
                // Calculate repulsion force that increases as agents get closer
                double repulsionStrength = 1.0 - (distance / MIN_SEPARATION);
                // Add force away from neighbor, stronger when very close
                force[0] += (dx / distance) * repulsionStrength;
                force[1] += (dy / distance) * repulsionStrength;
                count++;
            }
        }
    }

    if (count > 0) {
        force[0] /= count;
        force[1] /= count;

        // Normalize the force
        double magnitude = Math.sqrt(force[0] * force[0] + force[1] * force[1]);
        if (magnitude > 0) {
            force[0] /= magnitude;
            force[1] /= magnitude;
        }
    }
    return force;
}

    private double[] align(List<AnimalControlAgent> animals) {
        double[] averageVelocity = {0, 0};
        int count = 0;

        for (AnimalControlAgent other : animals) {
            if (other != this) {
                double dx = other.getX() - x;
                double dy = other.getY() - y;
                double distance = Math.sqrt(dx * dx + dy * dy);

                if (distance < NEIGHBOR_RADIUS) {
                    averageVelocity[0] += other.velocityX;
                    averageVelocity[1] += other.velocityY;
                    count++;
                }
            }
        }

        if (count > 0) {
            averageVelocity[0] /= count;
            averageVelocity[1] /= count;
        }
        return averageVelocity;
    }

    private double[] cohere(List<AnimalControlAgent> animals) {
        double[] centerOfMass = {0, 0};
        int count = 0;

        for (AnimalControlAgent other : animals) {
            if (other != this) {
                double dx = other.getX() - x;
                double dy = other.getY() - y;
                double distance = Math.sqrt(dx * dx + dy * dy);

                if (distance < NEIGHBOR_RADIUS) {
                    centerOfMass[0] += other.getX();
                    centerOfMass[1] += other.getY();
                    count++;
                }
            }
        }

        if (count > 0) {
            centerOfMass[0] /= count;
            centerOfMass[1] /= count;
            // Calculate steering force towards center of mass
            centerOfMass[0] = (centerOfMass[0] - x);
            centerOfMass[1] = (centerOfMass[1] - y);
        }
        return centerOfMass;
    }

    public static int[] spawn() {
        int[] spawn = new int[2];

        // Using the same game area constants as Mouse
        final double GAME_AREA_X = 75;
        final double GAME_AREA_Y = 185;
        final double GAME_AREA_WIDTH = 1200;
        final double GAME_AREA_HEIGHT = 700;

        switch(random.nextInt(2)) {
            case 0: // Top left
                spawn[0] = (int) GAME_AREA_X;
                spawn[1] = (int) GAME_AREA_HEIGHT / 3;
                break;
            case 1: // Top middle
                spawn[0] = (int) (GAME_AREA_X);
                spawn[1] = (int) GAME_AREA_HEIGHT * 2 / 3;
                break;
        }
        return spawn;
    }

    // Getters and setters
    public double getX() { return x; }
    public double getY() { return y; }
    public void setX(double x) { this.x = x; }
    public void setY(double y) { this.y = y; }
    public double getOriginalSpawnX() { return originalSpawnX; }
    public double getOriginalSpawnY() { return originalSpawnY; }
    private boolean shouldBeRemoved = false;

    // Add a getter for the flag
    public boolean shouldBeRemoved() {
        return shouldBeRemoved;
    }
    public boolean isReturningToSpawn() {
    return returningToSpawn;
    }
    

    public boolean isColliding(ImageView player) {
        double horizontalMargin = 30; // Margin for left/right sides
        double verticalMargin = 20;   // Larger margin for top/bottom since sprite is taller

        double agentX = x + horizontalMargin;
        double agentY = y + verticalMargin;
        double agentWidth = 150 - (horizontalMargin * 2);
        double agentHeight = 150 - (verticalMargin * 2);

        double playerX = player.getX() + (player.getFitWidth() * 0.2); // 20% margin from edges
        double playerY = player.getY() + (player.getFitHeight() * 0.2);
        double playerWidth = player.getFitWidth() * 0.6;  // 60% of original width
        double playerHeight = player.getFitHeight() * 0.6; // 60% of original height

        return agentX < playerX + playerWidth &&
               agentX + agentWidth > playerX &&
               agentY < playerY + playerHeight &&
               agentY + agentHeight > playerY;
    }


    public void setActive(boolean active) {
        this.active = active;
    }


    public boolean isActive() {
        return active;
    }
}