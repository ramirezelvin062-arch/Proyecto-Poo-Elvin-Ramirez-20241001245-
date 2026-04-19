package com.unah.clases;

import java.util.ArrayList;
import java.util.Iterator;

import com.unah.App;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;

public class Enemigo {
    private int id;
    private double x;
    private double y;
    private int vida;
    private int vidaMaxima;
    private String indiceImagen;
    private ArrayList<DisparoEnemigo> disparos;
    private long ultimoDisparo;
    private static final long COOLDOWN_DISPARO = 2000000000; // 2 segundos entre disparos (más lento)
    private boolean activo;
    
    // Dimensiones del enemigo
    private final double ANCHO = 42;
    private final double ALTO = 42;
    
    // Velocidad del disparo enemigo MÁS LENTA
    private final double VELOCIDAD_DISPARO = 1.8; // Antes era 2.5
    
    // Límites del mundo
    private final double MUNDO_ANCHO;
    private final double MUNDO_ALTO;
    
    public Enemigo(double x, double y, String indiceImagen, double mundoAncho, double mundoAlto) {
        this.x = x;
        this.y = y;
        this.indiceImagen = indiceImagen;
        this.vidaMaxima = 3;
        this.vida = vidaMaxima;
        this.activo = true;
        this.disparos = new ArrayList<>();
        this.ultimoDisparo = 0;
        this.MUNDO_ANCHO = mundoAncho;
        this.MUNDO_ALTO = mundoAlto;
    }
    
    public void actualizar(long tiempoNano, double jugadorX, double jugadorY) {
        if (!activo) return;
        
        // Disparar hacia el jugador cada cierto tiempo
        if (tiempoNano - ultimoDisparo > COOLDOWN_DISPARO) {
            dispararHaciaJugador(jugadorX, jugadorY);
            ultimoDisparo = tiempoNano;
        }
        
        // Actualizar disparos del enemigo
        actualizarDisparos();
    }
    
    private void dispararHaciaJugador(double jugadorX, double jugadorY) {
        // Calcular dirección hacia el jugador
        double dx = jugadorX - (this.x + ANCHO/2);
        double dy = jugadorY - (this.y + ALTO/2);
        
        // Normalizar el vector de dirección
        double distancia = Math.sqrt(dx*dx + dy*dy);
        
        // Evitar división por cero
        if (distancia < 0.001) {
            dx = 0;
            dy = -1;
            distancia = 1;
        }
        
        double dirX = dx / distancia;
        double dirY = dy / distancia;
        
        // Crear el disparo
        double xDisparo = this.x + ANCHO/2 - 10;
        double yDisparo = this.y + ALTO/2 - 10;
        
        DisparoEnemigo nuevoDisparo = new DisparoEnemigo(xDisparo, yDisparo, dirX, dirY, 
                                                          VELOCIDAD_DISPARO, MUNDO_ANCHO, MUNDO_ALTO);
        disparos.add(nuevoDisparo);
        System.out.println("Enemigo #" + id + " disparó. Velocidad: " + VELOCIDAD_DISPARO);
    }
    
    private void actualizarDisparos() {
        Iterator<DisparoEnemigo> iterator = disparos.iterator();
        while (iterator.hasNext()) {
            DisparoEnemigo disparo = iterator.next();
            disparo.actualizar();
            
            if (!disparo.isActivo()) {
                iterator.remove();
            }
        }
    }
    
    public void pintar(GraphicsContext graficos) {
    if (!activo) return;
    
    // Dibujar el enemigo
    if (App.imagenes.containsKey(indiceImagen)) {
        graficos.drawImage(App.imagenes.get(indiceImagen), x, y, ANCHO, ALTO);
    } else {
        graficos.setFill(Color.RED);
        graficos.fillRect(x, y, ANCHO, ALTO);
    }
    
    // Pintar disparos del enemigo
    for (DisparoEnemigo disparo : disparos) {
        disparo.pintar(graficos);
    }
}
    
    public void recibirDaño(int daño) {
        vida -= daño;
        if (vida <= 0) {
            activo = false;
            System.out.println("¡Enemigo #" + id + " eliminado!");
        }
    }
    
    public Rectangle obtenerRectangulo() {
        return new Rectangle(x, y, ANCHO, ALTO);
    }
    
    // Getters y Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public boolean isActivo() { return activo; }
    public double getX() { return x; }
    public double getY() { return y; }
    public ArrayList<DisparoEnemigo> getDisparos() { return disparos; }
}