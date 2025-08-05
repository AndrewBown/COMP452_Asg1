package game.catfreedom.asg1;

import javafx.scene.image.ImageView;

public class Projectile {
    private double x;
    private double y;
    private double velocityX;
    private double velocityY;
    public static final double SPEED = 3.5;
    private boolean active = true;

    private static final double GAME_AREA_X = 75;
    private static final double GAME_AREA_Y = 185;
    private static final double GAME_AREA_WIDTH = 1200;
    private static final double GAME_AREA_HEIGHT = 700;

    public Projectile(double startX, double startY, double playerX, double playerY, double playerVelocityX, double playerVelocityY) {
        this.x = startX;
        this.y = startY;

        // Calculate time to reach player's X position
        double distanceX = playerX - startX;
        double timeToReachX = Math.abs(distanceX / SPEED);

        // Predict where player will be when projectile reaches their X position
        double predictedPlayerX = playerX + (playerVelocityX * timeToReachX);
        double predictedPlayerY = playerY + (playerVelocityY * timeToReachX);

        // Constrain predicted position to game area
        predictedPlayerX = Math.max(GAME_AREA_X, Math.min(GAME_AREA_X + GAME_AREA_WIDTH, predictedPlayerX));
        predictedPlayerY = Math.max(GAME_AREA_Y, Math.min(GAME_AREA_Y + GAME_AREA_HEIGHT, predictedPlayerY));

        // Calculate angle to predicted position
        double dx = predictedPlayerX - startX;
        double dy = predictedPlayerY - startY;
        double distance = Math.sqrt(dx * dx + dy * dy);

        // Set velocity components
        if (distance > 0) {
            this.velocityX = (dx / distance) * SPEED;
            this.velocityY = (dy / distance) * SPEED;
        } else {
            // Fallback if distance is zero (unlikely)
            this.velocityX = -SPEED; // Move left
            this.velocityY = 0;
        }
    }

    public void update() {
        // Calculate new position
        double newX = x + velocityX;
        double newY = y + velocityY;

        // Constrain to game area boundaries
        x = Math.max(GAME_AREA_X, Math.min(GAME_AREA_X + GAME_AREA_WIDTH, newX));  // 30 is projectileSize
        y = Math.max(GAME_AREA_Y, Math.min(GAME_AREA_Y + GAME_AREA_HEIGHT, newY)); // 30 is projectileSize

        // Optionally, deactivate the projectile if it hits the boundaries
        if (x <= GAME_AREA_X || x >= GAME_AREA_X + GAME_AREA_WIDTH ||
            y <= GAME_AREA_Y || y >= GAME_AREA_Y + GAME_AREA_HEIGHT) {
        active = false;
        }
    }

    public boolean isColliding(ImageView player) {
        double projectileSize = 30;
        return x < player.getX() + player.getFitWidth() &&
               x + projectileSize > player.getX() &&
               y < player.getY() + player.getFitHeight() &&
               y + projectileSize > player.getY();
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }
}