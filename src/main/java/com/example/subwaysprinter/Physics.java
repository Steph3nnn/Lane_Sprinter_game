package com.example.subwaysprinter;

public class Physics {
    public static boolean isColliding(Sprinter a, Obstacle b) {
        if (a.x <= b.x + b.width && a.y <= b.y + b.height && a.y + a.height >= b.y && a.x + a.width >= b.x){
            return true;
        }
        return false;
    }
}