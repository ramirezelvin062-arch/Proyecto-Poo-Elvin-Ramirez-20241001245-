package com.unah.clases;

import com.unah.App;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;

public class Item {
	private double x;
	private double y;
	private int ancho;
	private int alto;
	private String indiceImagen;
	private boolean capturado;
	private int tipo; // 0 = item normal, 1 = item de vida
	
	public Item(double x, double y, int ancho, int alto, String indiceImagen) {
		super();
		this.x = x;
		this.y = y;
		this.ancho = ancho;
		this.alto = alto;
		this.indiceImagen = indiceImagen;
		this.capturado = false;
		this.tipo = 0;
	}
	
	// Constructor para items de vida
	// Constructor para items de vida
public Item(double x, double y, String indiceImagen, int tipo) {
    this.x = x;
    this.y = y;
    this.ancho = 25;  // Tamaño de la imagen
    this.alto = 25;   // Tamaño de la imagen
    this.indiceImagen = indiceImagen;
    this.capturado = false;
    this.tipo = tipo; // 1 = item de vida
}
	
public void pintar(GraphicsContext graficos) {
    if (!capturado) {
        if (App.imagenes.containsKey(indiceImagen)) {
            // Dibujar la imagen con el tamaño especificado
            graficos.drawImage(App.imagenes.get(indiceImagen), this.x, this.y, ancho, alto);
        } else {
            // Si no encuentra la imagen, dibujar un placeholder
            if (tipo == 1) {
                // Item de vida - corazón verde (placeholder)
                graficos.setFill(Color.LIMEGREEN);
                graficos.fillOval(x, y, ancho, alto);
                graficos.setFill(Color.WHITE);
                graficos.fillText("+❤", x + 5, y + 18);
            } else {
                // Item normal
                graficos.setFill(Color.GOLD);
                graficos.fillRect(x, y, ancho, alto);
            }
        }
    }
}
	
	public Rectangle obtenerRectangulo() {
		return new Rectangle(this.x, this.y, ancho, alto);
	}

	public boolean isCapturado() {
		return capturado;
	}

	public void setCapturado(boolean capturado) {
		this.capturado = capturado;
	}
	
	public int getTipo() {
		return tipo;
	}
	
	public double getX() {
		return x;
	}
	
	public double getY() {
		return y;
	}
}