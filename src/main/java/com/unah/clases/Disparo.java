package com.unah.clases;

import com.unah.App;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.shape.Rectangle;

public class Disparo {
    private double x;
    private double y;
    private double velocidadX;
    private double velocidadY;
    private double ancho;
    private double alto;
    private boolean activo;
    private String direccion;
    private final double MUNDO_ANCHO;
    private final double MUNDO_ALTO;
    
    // Constructor principal con 6 parámetros
    public Disparo(double x, double y, String direccion, double velocidad, double mundoAncho, double mundoAlto) {
        this.x = x;
        this.y = y;
        this.direccion = direccion;
        this.activo = true;
        this.ancho = 20;
        this.alto = 20;
        this.MUNDO_ANCHO = mundoAncho;
        this.MUNDO_ALTO = mundoAlto;
        
        // Configurar velocidad según la dirección
        switch(direccion) {
            case "derecha":
                this.velocidadX = velocidad;
                this.velocidadY = 0;
                break;
            case "izquierda":
                this.velocidadX = -velocidad;
                this.velocidadY = 0;
                break;
            case "arriba":
                this.velocidadX = 0;
                this.velocidadY = -velocidad;
                break;
            case "abajo":
                this.velocidadX = 0;
                this.velocidadY = velocidad;
                break;
            default:
                // Por defecto dispara hacia arriba
                this.velocidadX = 0;
                this.velocidadY = -velocidad;
                break;
        }
    }
    
    // Constructor alternativo con 4 parámetros (por compatibilidad)
    public Disparo(double x, double y, String direccion, double velocidad) {
        this(x, y, direccion, velocidad, 1000, 3000);
    }
    
    public void actualizar() {
        x += velocidadX;
        y += velocidadY;
        
        // Desactivar disparo si sale de los límites del MUNDO
        if (x < -50 || x > MUNDO_ANCHO + 50 || y < -50 || y > MUNDO_ALTO + 50) {
            activo = false;
        }
    }
    
    public void pintar(GraphicsContext graficos) {
    if (activo) {
        graficos.drawImage(App.imagenes.get("disparo"), x, y, ancho, alto);
    }
}
    
    public Rectangle obtenerRectangulo() {
        return new Rectangle(x, y, ancho, alto);
    }
    
    // Getters y Setters
    public double getX() { 
        return x; 
    }
    
    public double getY() { 
        return y; 
    }
    
    public boolean isActivo() { 
        return activo; 
    }
    
    public void setActivo(boolean activo) { 
        this.activo = activo; 
    }
}