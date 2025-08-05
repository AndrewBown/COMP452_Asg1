package game.catfreedom.asg1;

import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.animation.AnimationTimer;
import java.util.HashSet;
import java.util.Set;

public class Player {
    static final double SPEED = 2.7;
    private static final Set<KeyCode> activeKeys = new HashSet<>();
    private static AnimationTimer movementTimer;
    
    public static void startMovementHandler(ImageView player, double areaX, double areaY, double areaWidth, double areaHeight) {
        // Stop any existing movement timer before creating a new one
        if (movementTimer != null) {
            movementTimer.stop();
        }

        movementTimer = new AnimationTimer() {
            @Override
            public void handle(long now) {
                if (player.getParent() == null) return;

                // Use the provided game area boundaries
                double minX = areaX;
                double maxX = areaX + areaWidth - player.getFitWidth();
                double minY = areaY;
                double maxY = areaY + areaHeight - player.getFitHeight();

                // Store current position
                double newX = player.getX();
                double newY = player.getY();

                // Calculate new position
                if (activeKeys.contains(KeyCode.W)) {
                    newY -= SPEED;
                }
                if (activeKeys.contains(KeyCode.S)) {
                    newY += SPEED;
                }
                if (activeKeys.contains(KeyCode.A)) {
                    newX -= SPEED;
                    player.setScaleX(1);
                }
                if (activeKeys.contains(KeyCode.D)) {
                    newX += SPEED;
                    player.setScaleX(-1);
                }

                // Apply bounds checking before setting new position
                player.setX(Math.min(Math.max(newX, minX), maxX));
                player.setY(Math.min(Math.max(newY, minY), maxY));
            }
        };
        movementTimer.start();
    }

    public static void handleKeyPress(KeyCode key) {
        activeKeys.add(key);
    }

    public static void handleKeyRelease(KeyCode key) {
        activeKeys.remove(key);
    }

    public static void stopMovement() {
        if (movementTimer != null) {
            movementTimer.stop();
        }
        activeKeys.clear();
    }

    public static Set<KeyCode> getActiveKeys() {
        return activeKeys;
    }
}