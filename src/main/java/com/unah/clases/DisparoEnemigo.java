package com.unah.clases;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;

public class DisparoEnemigo {
    private double x;
    private double y;
    private double velocidadX;
    private double velocidadY;
    private double ancho;
    private double alto;
    private boolean activo;
    private final double MUNDO_ANCHO;
    private final double MUNDO_ALTO;
    
    public DisparoEnemigo(double x, double y, double dirX, double dirY, 
                          double velocidad, double mundoAncho, double mundoAlto) {
        this.x = x;
        this.y = y;
        this.velocidadX = dirX * velocidad;
        this.velocidadY = dirY * velocidad;
        this.activo = true;
        this.ancho = 15;
        this.alto = 15;
        this.MUNDO_ANCHO = mundoAncho;
        this.MUNDO_ALTO = mundoAlto;
    }
    
    public void actualizar() {
        x += velocidadX;
        y += velocidadY;
        
        // Desactivar si sale del mundo
        if (x < -50 || x > MUNDO_ANCHO + 50 || y < -50 || y > MUNDO_ALTO + 50) {
            activo = false;
        }
    }
    
    public void pintar(GraphicsContext graficos) {
    if (activo) {
        // Dibujar disparo enemigo (círculo rojo)
        graficos.setFill(Color.RED);
        graficos.fillOval(x, y, ancho, alto);
    }
}
    
    public Rectangle obtenerRectangulo() {
        return new Rectangle(x, y, ancho, alto);
    }
    
    public boolean isActivo() { return activo; }
    public void setActivo(boolean activo) { this.activo = activo; }
}