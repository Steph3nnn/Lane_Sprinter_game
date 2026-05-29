package com.example.subwaysprinter;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;

import java.util.Objects;

public class Obstacle {
    public double x;
    public double y;
    public double width;
    public double height;
    static Image[] ObsFrames = new Image[36];
    static boolean loaded = false;
    int currentFrame = 0;
    int frameTimer = 0;

    public Obstacle(double x, double y, double width, double height) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;

        if (!loaded) {

            for (int i = 0; i < 36; i++) {

                String filename =
                        String.format(
                                "/Obs/frame_%03d.png",
                                i
                        );

                ObsFrames[i] =
                        new Image(
                                Objects.requireNonNull(
                                        getClass()
                                                .getResourceAsStream(filename)
                                )
                        );
            }

            loaded = true;
        }
    }


    public void update(double dt, double speed) {
        y += speed * dt;


//--------CHANGING THE PICTURE FOR THE CURRENT FRAME-----------
        frameTimer++;
        if (frameTimer >= 3) {
            currentFrame++;
            if (currentFrame >= 36) currentFrame = 0;
            frameTimer = 0;
        }
    }

    public void draw(GraphicsContext gc) {
        gc.drawImage(ObsFrames[currentFrame], x, y, 122, 201); //THE RUNNING ANIMATION, BY SWITCHING CURRENT FRAMES
    }
}
