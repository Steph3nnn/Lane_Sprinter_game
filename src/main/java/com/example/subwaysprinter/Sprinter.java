package com.example.subwaysprinter;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;

import java.util.Objects;

public class Sprinter {
    public double x;
    public double y;
    public double width;
    public double height;
    Image[] runFrames = new Image[16];
    int currentFrame = 0;
    int frameTimer = 0;


    public Sprinter(double x, double y, double width, double height) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;

        for (int i = 0; i < 16; i++) {
            String filename;
            if (i < 10){
                filename =  "/Ninja/frame_00" + i + ".png";
            }
            else {
                filename = "/Ninja/frame_0" + i + ".png";
            }
            runFrames[i] = new Image(Objects.requireNonNull(getClass().getResourceAsStream(filename), "Missing file: "+ filename));
        }
    }

    public void update(double dt) {



//--------CHANGING THE PICTURE FOR THE CURRENT FRAME-----------
        frameTimer++;
        if (frameTimer >= 3) {
            currentFrame++;
            if (currentFrame >= 16) currentFrame = 0;
            frameTimer = 0;
        }
    }

    public void draw(GraphicsContext gc) {
        gc.drawImage(runFrames[currentFrame], x, y, 122, 201); //THE RUNNING ANIMATION, BY SWITCHING CURRENT FRAMES
    }

    public void move(double dx, double dy) {
        x += dx;
        y += dy;
    }

}




