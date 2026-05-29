package com.example.subwaysprinter;

import javafx.animation.AnimationTimer;
import javafx.application.Application;
import javafx.scene.Group;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyCode;
import javafx.scene.media.AudioClip;
import javafx.scene.paint.Color;
import javafx.stage.Stage;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Set;

public class HelloApplication extends Application {
    AudioClip collideSound = new AudioClip(new File("src/main/resources/Audio/car_crash.mp3").toURI().toString());
    AudioClip backgroundMusic = new AudioClip(new File("src/main/resources/Audio/background_music.mp3").toURI().toString());
    double screenWidth = 1000;
    double screenHeight = 650;
    private final Set<KeyCode> keycodes = new HashSet<>();
    ArrayList<Obstacle> obstacles = new ArrayList<>();
    boolean gameOver = false;
    double laneCoolDown = 0;
    double speed = 200;
    double maxSpeed = 800;
    double minSpeed = 300;

    double[] lanes = {265, 500, 730};
    int currentLane = 2;

    double spawnTimer = 0;
    int score = 0;

    Sprinter sprinter = new Sprinter(lanes[2], 550, 122, 201);

    @Override
    public void start(Stage stage) throws IOException {
        Group group = new Group();
        Scene scene = new Scene(group);
        Canvas canvas = new Canvas(screenWidth, screenHeight);
        GraphicsContext gc = canvas.getGraphicsContext2D();
        group.getChildren().add(canvas);

        scene.setOnKeyPressed(e -> keycodes.add(e.getCode()));
        scene.setOnKeyReleased(e -> keycodes.remove(e.getCode()));

        backgroundMusic.setCycleCount(AudioClip.INDEFINITE);
        backgroundMusic.play();


        new AnimationTimer(){
            long lastTime = System.nanoTime();
            @Override
            public void handle(long currentTime){
                double dt = (currentTime - lastTime)/1e9;
                lastTime = currentTime;
                update(dt);
                render(gc);
            }
        }.start();
        stage.setTitle("Subway Sprinter");
        stage.setScene(scene);
        stage.show();
    }

    public void update(double dt){
        if (gameOver){
            if (keycodes.contains(KeyCode.R)){
                restartGame();
            }
            if (keycodes.contains(KeyCode.ESCAPE)){
                System.exit(0);
            }
            return;
        }
        sprinter.update(dt);

        if (keycodes.contains(KeyCode.UP)){
            speed += 15;
            sprinter.y -= 5;
            if (sprinter.y < 100){
                sprinter.y = 100;
            }
        }
        if (keycodes.contains(KeyCode.DOWN)){
            speed -= 200 * dt;
            sprinter.y += 5;
            if (sprinter.y > 500){
                sprinter.y = 500;
            }
        }


        speed = Math.max(minSpeed, Math.min(maxSpeed, speed));
        laneCoolDown -= dt;
        if (laneCoolDown <= 0){
            if (keycodes.contains(KeyCode.RIGHT) && currentLane < 2){
                currentLane++;
                laneCoolDown = 0.2;
            }
            if (keycodes.contains(KeyCode.LEFT) && currentLane > 0){
                currentLane--;
                laneCoolDown = 0.2;
            }
        }

        spawnTimer += dt;

        if (spawnTimer >= 1.0) {
            spawnObstacle();
            spawnTimer = 0;
        }
        Iterator<Obstacle> it = obstacles.iterator();

        while (it.hasNext()) {
            Obstacle obstacle = it.next();
            obstacle.update(dt, speed);

            if (Physics.isColliding(sprinter, obstacle)) {
                collideSound.play();
                backgroundMusic.stop();
                System.out.println("GAME OVER");
                gameOver = true;
            }

            if (obstacle.y > screenHeight) {
                it.remove();
            }
        }
        sprinter.x += (lanes[currentLane] - sprinter.x) * 10 * dt;


    }

    public void render(GraphicsContext gc){
        gc.clearRect(0, 0, screenWidth, screenHeight);
        sprinter.draw(gc);
        for (Obstacle obstacle : obstacles) {
            gc.drawImage(
                    obstacle.ObsFrames[obstacle.currentFrame], obstacle.x, obstacle.y, obstacle.width, obstacle.height);
        }

        gc.setFill(Color.BLACK);
        gc.fillText("Speed: " + (int)speed, 20, 40);
        gc.setFill(Color.BLACK);
        gc.fillText("Score: " + (int)score, 40, 100);
        gc.setStroke(Color.BLACK);
        gc.setLineWidth(5);
        gc.strokeLine(195, 0, 195, screenHeight);
        gc.strokeLine(435, 0, 435, screenHeight);
        gc.strokeLine(675, 0, 675, screenHeight);
        gc.strokeLine(915, 0, 915, screenHeight);


        if (gameOver){
            gc.setFill(Color.rgb(0, 0,0, 1));
            gc.fillRect(0, 0, screenWidth, screenHeight);
            gc.setFill(Color.WHITE);
            gc.fillText("Score: " + (int)score,screenWidth / 2 - 70, screenHeight / 2 - 10);
            gc.fillText("Game Over", screenWidth / 2 - 70, screenHeight / 2 - 30);
            gc.fillText("Press R to Restart", screenWidth / 2 - 70, screenHeight / 2 - 50);
            gc.fillText("Press ESC to Exit", screenWidth / 2 - 70, screenHeight / 2 - 70);
        }
    }

    public void spawnObstacle() {
        int lane = (int)(Math.random() * 3);

        Obstacle obstacle = new Obstacle(lanes[lane], -50, 50, 50);
        obstacles.add(obstacle);
        score ++;
    }

    public void restartGame(){
        gameOver = false;
        speed = 200;
        currentLane = 1;
        sprinter.x = lanes[1];
        sprinter.y = 550;
        obstacles.clear();
        spawnTimer = 0;
        laneCoolDown = 0;
        keycodes.clear();
        backgroundMusic.play();
    }

    public static void main(String[] args) {
        launch();
    }
}