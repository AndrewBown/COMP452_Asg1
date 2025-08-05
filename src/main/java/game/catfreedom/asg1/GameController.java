package game.catfreedom.asg1;

import javafx.fxml.FXML;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.AnchorPane;
import javafx.scene.image.ImageView;
import javafx.scene.image.Image;
import javafx.animation.AnimationTimer;
import javafx.scene.input.KeyCode;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import javafx.scene.control.Button;
import javafx.scene.layout.VBox;

public class GameController {
    @FXML
    private Label gameIntro;
    @FXML
    private AnchorPane gameRoot;
    private ImageView cat;
    private ImageView evilWizard;
    private int mouseCount = 0;
    private ImageView gameArea;
    private ImageView fenceTop;
    private ImageView fenceBottom;

    private int score = 0;
    private int numSpawned;
    private int spawnDelay = 0;
    private boolean gameStarted = false;
    private double spawnTimer = 0;

    // Game area dimensions
    private static final double GAME_AREA_WIDTH = 1200;
    private static final double GAME_AREA_HEIGHT = 700;
    private static final double GAME_AREA_X = 75; // Offset from left
    private static final double GAME_AREA_Y = 185; // Offset from top

    private AnimationTimer gameLoop;
    private long lastUpdate = 0;

    private List<Mouse> mice = new ArrayList<>();
    private List<ImageView> mouseViews = new ArrayList<>();
    private List<AnimalControlAgent> agents = new ArrayList<>();
    private List<ImageView> animalControlViews = new ArrayList<>();

private List<Projectile> projectiles = new ArrayList<>();
private List<ImageView> projectileViews = new ArrayList<>();

@FXML
private VBox gameOverScreen;
@FXML
private Label gameOverText;
@FXML
private Label finalScoreText;
@FXML
private Button restartButton;

@FXML
private Label currentScoreLabel;
@FXML
private Label highScoreLabel;

private int highScore = 0;

private void showGameOver(String reason) {
    // Stop all game movement
    stopGame();

    // Set the game over message
    gameOverText.setText("Game Over!");
    finalScoreText.setText("Final Score: " + score + "\n" + reason);

    // Show the game over screen
    gameOverScreen.setVisible(true);

    // Make sure the restart button can receive focus
    restartButton.requestFocus();

    // Disable player movement by removing the key event handlers
    Scene scene = gameRoot.getScene();
    if (scene != null) {
        scene.setOnKeyPressed(null);
        scene.setOnKeyReleased(null);
    }
}

@FXML
protected void onRestartButtonClicked() {
    // Hide game over screen first
    gameOverScreen.setVisible(false);

    // Re-enable interaction with game elements
    gameRoot.setMouseTransparent(false);

    // Clear all game objects and reset state
    clearGameObjects();

    currentScoreLabel.setText("0");

    introScreen.setVisible(true);


    // Reinitialize and start the game
    initialize();
}

private void clearGameObjects() {
    // Clear all lists
    projectiles.clear();
    agents.clear();
    mice.clear();

    // Remove individual elements instead of clearing everything
    for (ImageView view : projectileViews) {
        gameRoot.getChildren().remove(view);
    }
    for (ImageView view : animalControlViews) {
        gameRoot.getChildren().remove(view);
    }
    for (ImageView view : mouseViews) {
        gameRoot.getChildren().remove(view);
    }

    // Remove all views
    projectileViews.clear();
    animalControlViews.clear();
    mouseViews.clear();

    // Remove game area elements individually
    gameRoot.getChildren().removeAll(gameArea, cat, evilWizard, fenceTop, fenceBottom);
}

@FXML
private VBox introScreen;

@FXML
private void initialize() {
    gameLoop = null;
    score = 0;
    mouseCount = 0;
    lastUpdate = 0;
    spawnTimer = 0;
    numSpawned = 0;
    spawnDelay = 8;
    
    gameIntro.setText("""
        The evil neighbourhood wizard has decided to call animal control so you have to save the cat!
        
        Move around with "wasd" and avoid animal control while eating the wizard's pet mice!
        
        Animal control will be happy when you eat the mice which have been causing problems for everyone.
        
        When you eat a mouse you'll increase your score and an animal control agent will leave!
        
        The evil wizard won't like you eating his pets however so watch out for his magic!
        """);

    // Create and add game elements
    createGameElements();

    javafx.application.Platform.runLater(() -> {
        Scene scene = gameRoot.getScene();
        if (scene != null) {
            scene.setOnKeyPressed(event -> {
                if (!gameStarted && !gameIntro.getText().isEmpty()) {  // Add check for intro text
                    startGame();
                    Player.startMovementHandler(cat, GAME_AREA_X, GAME_AREA_Y, GAME_AREA_WIDTH, GAME_AREA_HEIGHT);
                }
                Player.handleKeyPress(event.getCode());
            });

            scene.setOnKeyReleased(event -> {
                Player.handleKeyRelease(event.getCode());
            });

            scene.getRoot().requestFocus();
        }
    });

}

@FXML
protected void onStartButtonClicked() {
    introScreen.setVisible(false);
    startGame();
}

    private void createGameElements() {
        // Create the game area image view
        gameArea = new ImageView(new Image("file:src/main/resources/game/catfreedom/asg1/Garden.jpg"));
        gameArea.setX(GAME_AREA_X);
        gameArea.setY(GAME_AREA_Y);
        gameArea.setFitWidth(GAME_AREA_WIDTH);
        gameArea.setFitHeight(GAME_AREA_HEIGHT);

        // Create image view for the top fence
        fenceTop = new ImageView(new Image("file:src/main/resources/game/catfreedom/asg1/Fence.png"));
        fenceTop.setX(GAME_AREA_X);
        fenceTop.setY(GAME_AREA_Y - 90);
        fenceTop.setFitWidth(GAME_AREA_WIDTH);
        fenceTop.setFitHeight(90);

        // Create image view for the bottom fence
        fenceBottom = new ImageView(new Image("file:src/main/resources/game/catfreedom/asg1/Fence.png"));
        fenceBottom.setX(GAME_AREA_X);
        fenceBottom.setY(GAME_AREA_Y + 610);
        fenceBottom.setFitWidth(GAME_AREA_WIDTH);
        fenceBottom.setFitHeight(90);

        // Create cat image view
        cat = new ImageView(new Image("file:src/main/resources/game/catfreedom/asg1/Cat.png"));
        cat.setFitWidth(75);  // Sets the width of the image
        cat.setFitHeight(75); // Sets the height of the image
        cat.setPreserveRatio(true);
        // Set initial position for the cat
        cat.setX(700);  // Starting X position
        cat.setY(450);  // Starting Y position
        // Adjust initial cat position to be within game area
        cat.setX(GAME_AREA_X + GAME_AREA_WIDTH / 2);
        cat.setY(GAME_AREA_Y + GAME_AREA_HEIGHT / 2);

        // Create evil wizard image view
        evilWizard = new ImageView(new Image("file:src/main/resources/game/catfreedom/asg1/EvilWizard.png"));
        evilWizard.setFitWidth(150);
        evilWizard.setFitHeight(150);
        evilWizard.setPreserveRatio(true);
        evilWizard.setX(GAME_AREA_X + GAME_AREA_WIDTH - 24);
        evilWizard.setY((GAME_AREA_Y + GAME_AREA_HEIGHT) / 2 + 55);


    }


    private void startGameLoop() {
        gameLoop = new AnimationTimer() {
            @Override
            public void handle(long now) {
                // Update game at 60 FPS (approximately)
                if (lastUpdate == 0) {
                    lastUpdate = now;
                    return;
                }

                double elapsedSeconds = (now - lastUpdate) / 1_000_000_000.0;
                lastUpdate = now;

                // Update game state
                updateGame(elapsedSeconds);
            }
        };
        gameLoop.start();
    }


    private void updateGame(double deltaTime) {
        if (gameStarted) {
            spawn(deltaTime);

            // Check for collisions between Player and Mice
            checkPlayerMouseCollisions();

            checkAgentStatus();

            updateMousePositions();
            updateAnimalControlAgentPositions();
            updateProjectilePositions();

            updateScore();
        }
    }

    private void spawn(double deltaTime) {
        // Update mouse spawn timer
        spawnTimer += deltaTime;

        if (numSpawned <= 2) {
            spawnDelay = 8;
        } else if (numSpawned <= 4) {
            spawnDelay = 7;
        } else if (numSpawned <= 6) {
            spawnDelay = 6;
        } else if (numSpawned <= 8) {
            spawnDelay = 5;
        } else if (numSpawned <= 10) {
            spawnDelay = 4;
        } else if (numSpawned <= 12) {
            spawnDelay = 3;
        } else {
            spawnDelay = 2;
        }


        // Spawn a mouse every 10 seconds
        if (spawnTimer >= spawnDelay && mouseCount < 10 && agents.size() < 10) {
            createMouse();
            createAnimalControlAgent();
            createProjectile();

            numSpawned += 1;
            spawnTimer = 0; // Reset the timer
        }
    }

    private void checkAgentStatus() {
        for (int i = agents.size() - 1; i >= 0; i--) {
            AnimalControlAgent agent = agents.get(i);

            if(agent.shouldBeRemoved()) {
                ImageView animalControlAgent = animalControlViews.get(i);

                // Remove the mouse
                gameRoot.getChildren().remove(animalControlAgent);
                animalControlViews.remove(i);
                agents.remove(i);
            }
        }
    }

    private void checkPlayerMouseCollisions() {
        // Get player bounds
        double playerX = cat.getX();
        double playerY = cat.getY();
        double playerWidth = cat.getFitWidth();
        double playerHeight = cat.getFitHeight();

        // Iterate through mice in reverse to safely remove them
        for (int i = mice.size() - 1; i >= 0; i--) {
            Mouse mouse = mice.get(i);
            ImageView mouseView = mouseViews.get(i);

            // Get mouse bounds
            double mouseX = mouseView.getX();
            double mouseY = mouseView.getY();
            double mouseWidth = mouseView.getFitWidth();
            double mouseHeight = mouseView.getFitHeight();

            // Check for collision using bounding boxes
            if (playerX < mouseX + mouseWidth &&
                    playerX + playerWidth > mouseX &&
                    playerY < mouseY + mouseHeight &&
                    playerY + playerHeight > mouseY) {

                // Remove the mouse
                gameRoot.getChildren().remove(mouseView);
                mouseViews.remove(i);
                mice.remove(i);
                mouseCount--;

                score++;

                createProjectile();

                // Find an agent that isn't already returning to spawn
                if (!agents.isEmpty()) {
                    List<Integer> availableAgents = new ArrayList<>();
                    for (int j = 0; j < agents.size(); j++) {
                        if (!agents.get(j).isReturningToSpawn()) {
                            availableAgents.add(j);
                        }
                    }

                    // Only select from agents that aren't returning
                    if (!availableAgents.isEmpty()) {
                        int randomIndex = availableAgents.get((int)(Math.random() * availableAgents.size()));
                        AnimalControlAgent agent = agents.get(randomIndex);
                        agent.setReturnToSpawn(true, agent.getOriginalSpawnX(), agent.getOriginalSpawnY());
                    }
                }
            }
        }
    }


        private void updateMousePositions() {
        // Update all mice positions
        for (int i = 0; i < mice.size(); i++) {
            Mouse mouse = mice.get(i);
            ImageView mouseView = mouseViews.get(i);

            // Store previous X position
            double oldX = mouse.getX();

            mouse.wander();

            // Constrain mouse position to game area
            double newX = Math.max(GAME_AREA_X, Math.min(GAME_AREA_X + GAME_AREA_WIDTH - mouseView.getFitWidth(), mouse.getX()));
            double newY = Math.max(GAME_AREA_Y, Math.min(GAME_AREA_Y + GAME_AREA_HEIGHT - mouseView.getFitHeight(), mouse.getY()));

            // Update both the mouse logic position and view position
            mouse.setX(newX);
            mouse.setY(newY);
            mouseView.setX(newX);
            mouseView.setY(newY);

            // Flip the mouse image based on movement direction
            double movement = newX - oldX;
            if (movement > 0.5) {
                mouseView.setScaleX(1); // Moving right
            } else if (movement < -0.5) {
                mouseView.setScaleX(-1);  // Moving left
            }
        }
    }


private void updateAnimalControlAgentPositions() {
    // Update all animal control agents positions
    for (int i = 0; i < agents.size(); i++) {
        AnimalControlAgent agent = agents.get(i);
        ImageView agentView = animalControlViews.get(i);

        // Store previous X position for direction facing
        double oldX = agent.getX();

        // Update agent position using flocking behavior and player position
        agent.flock(agents, cat.getX(), cat.getY());

        // Constrain agent position to game area
        double newX = Math.max(GAME_AREA_X, Math.min(GAME_AREA_X + GAME_AREA_WIDTH - agentView.getFitWidth(), agent.getX()));
        double newY = Math.max(GAME_AREA_Y, Math.min(GAME_AREA_Y + GAME_AREA_HEIGHT - agentView.getFitHeight(), agent.getY()));

        // Update both the agent logic position and view position
        agent.setX(newX);
        agent.setY(newY);
        agentView.setX(newX);
        agentView.setY(newY);

        // Flip the agent image based on movement direction with 5-pixel threshold
        double movement = newX - oldX;
        if (movement > 0.3) {
            agentView.setScaleX(-1); // Moving right
        } else if (movement < -0.3) {
            agentView.setScaleX(1); // Moving left
        }

        if (agent.isColliding(cat)) {
            // Handle collision (e.g., end game, reduce health, etc.)
            agent.setActive(false);
            showGameOver("Caught by Animal Control!");
            return;
        }
    }
}



    private void updateScore() {
    currentScoreLabel.setText(String.valueOf(score));
    if (score > highScore) {
        highScore = score;
        highScoreLabel.setText(String.valueOf(highScore));
    }
}

    private void createMouse() {
        Mouse mouse = new Mouse();
        ImageView mouseView = new ImageView(new Image("file:src/main/resources/game/catfreedom/asg1/Mouse.png"));
        mouseView.setFitWidth(60);
        mouseView.setFitHeight(60);
        mouseView.setPreserveRatio(true);

        int[] spawnCoordinates = Mouse.spawn();
        mouse.setX(spawnCoordinates[0]);
        mouse.setY(spawnCoordinates[1]);
        mouseView.setX(spawnCoordinates[0]);
        mouseView.setY(spawnCoordinates[1]);

        mice.add(mouse);
        mouseViews.add(mouseView);
        gameRoot.getChildren().add(2, mouseView);
        mouseCount++;
    }


    private void createAnimalControlAgent() {
        AnimalControlAgent agent = new AnimalControlAgent();
        ImageView agentView = new ImageView(new Image("file:src/main/resources/game/catfreedom/asg1/AnimalControlAgent.png"));
        agentView.setFitWidth(150);
        agentView.setFitHeight(150);
        agentView.setPreserveRatio(true);

        int[] spawnCoordinates = AnimalControlAgent.spawn();
        double spawnX = spawnCoordinates[0];
        double spawnY = spawnCoordinates[1];

        agent.setX(spawnX);
        agent.setY(spawnY);
        agent.setOriginalSpawn(spawnX, spawnY);  // Store the original spawn point
        agentView.setX(spawnX);
        agentView.setY(spawnY);

        agents.add(agent);
        animalControlViews.add(agentView);
        gameRoot.getChildren().add(2, agentView);
    }



    private void createProjectile() {
        // Create projectile starting from center-right of game area
        double startX = GAME_AREA_X + GAME_AREA_WIDTH - 20; // 20 pixels from right edge
        double startY = GAME_AREA_Y + (GAME_AREA_HEIGHT / 2); // Exact middle height

        // Calculate player's velocity based on current key states
        double playerVelocityX = 0;
        double playerVelocityY = 0;

        Set<KeyCode> activeKeys = Player.getActiveKeys();
        if (activeKeys.contains(KeyCode.D)) playerVelocityX = Player.SPEED;
        if (activeKeys.contains(KeyCode.A)) playerVelocityX = -Player.SPEED;
        if (activeKeys.contains(KeyCode.W)) playerVelocityY = -Player.SPEED;
        if (activeKeys.contains(KeyCode.S)) playerVelocityY = Player.SPEED;

        Projectile projectile = new Projectile(startX, startY, cat.getX(), cat.getY(),
                                             playerVelocityX, playerVelocityY);

        ImageView projectileView = new ImageView(new Image("file:src/main/resources/game/catfreedom/asg1/Fireball.png"));
        projectileView.setFitWidth(30);
        projectileView.setFitHeight(30);
        projectileView.setX(startX);
        projectileView.setY(startY);

        projectiles.add(projectile);
        projectileViews.add(projectileView);
        gameRoot.getChildren().add(2, projectileView);
    }

    private void updateProjectilePositions() {
        for (int i = projectiles.size() - 1; i >= 0; i--) {
            Projectile projectile = projectiles.get(i);
            ImageView projectileView = projectileViews.get(i);

            projectile.update();

            // Update view position
            projectileView.setX(projectile.getX());
            projectileView.setY(projectile.getY());

            // Check for collision with player
            if (projectile.isColliding(cat)) {
                // Handle collision (e.g., end game, reduce health, etc.)
                projectile.setActive(false);
                showGameOver("Hit by a fireball!");
                return;
            }

            if (!projectile.isActive() ||
                    projectile.getX() < GAME_AREA_X ||
                    projectile.getX() > GAME_AREA_X + GAME_AREA_WIDTH ||
                    projectile.getY() < GAME_AREA_Y - 20 ||
                    projectile.getY() > GAME_AREA_Y + GAME_AREA_HEIGHT - 20) {
                gameRoot.getChildren().remove(projectileView);
                projectileViews.remove(i);
                projectiles.remove(i);
            }
        }
    }

private void startGame() {
    if(!gameStarted) {
        gameStarted = true;
        introScreen.setVisible(false);  // Hide the entire intro screen

        // Reset spawn timers explicitly when starting game
        spawnTimer = 0;
        numSpawned = 0;
        spawnDelay = 8;
        lastUpdate = 0;

        gameRoot.getChildren().clear();
        // Add game elements in the desired order
        gameRoot.getChildren().addAll(gameArea, cat, evilWizard, fenceTop, fenceBottom);
        Player.startMovementHandler(cat, GAME_AREA_X, GAME_AREA_Y, GAME_AREA_WIDTH, GAME_AREA_HEIGHT);
        startGameLoop();
    }
}

    // Add this method to stop the game loop when needed
    private void stopGame() {
        if (gameLoop != null) {
            gameLoop.stop();
        }
        gameStarted = false;

        Player.stopMovement();
    }
}

// mice spawning in other spots
// agents still have hitbox on way back to spawn
// adjust the spawnrates to start at 8 secs and every 2 spawns go down 1 sec capping at 3