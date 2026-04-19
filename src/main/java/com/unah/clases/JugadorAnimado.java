package com.unah.clases;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;

import com.unah.App;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;

public class JugadorAnimado {
	private int vida;
private int vidaMaxima;
private long ultimoDaño;
private static final long TIEMPO_INVULNERABILIDAD = 1000000000; // 1 segundo

	private ArrayList<Disparo> disparos;
	private long ultimoDisparo;
	private static final long COOLDOWN_DISPARO = 300000000; // 0.3 segundos

	private double x;
	private double y;
	private String indiceImagen;
	private double velocidad;
	private HashMap<String, Animacion> animaciones;
	private String animacionActual;
	private int puntuacion = 0;
	
	private int xImagen;
	private int yImagen;
	private int anchoImagen;
	private int altoImagen;
	
	private double camaraX;
	private double camaraY;
	
	private final double MUNDO_ANCHO;
	private final double MUNDO_ALTO;
	private final double VENTANA_ANCHO;
	private final double VENTANA_ALTO;
	
	private final double ANCHO_JUGADOR = 30;
	private final double ALTO_JUGADOR = 40;
	
	//Constructor
	public JugadorAnimado(double x, double y, String indiceImagen, double velocidad, 
						  String animacionActual, double mundoAncho, double mundoAlto,
						  double ventanaAncho, double ventanaAlto) {
		super();
		this.x = x;
		this.y = y;
		this.indiceImagen = indiceImagen;
		this.velocidad = velocidad;
		this.animacionActual = animacionActual;
		this.disparos = new ArrayList<>();
		this.ultimoDisparo = 0;
		this.MUNDO_ANCHO = mundoAncho;
		this.MUNDO_ALTO = mundoAlto;
		this.VENTANA_ANCHO = ventanaAncho;
		this.VENTANA_ALTO = ventanaAlto;
		this.vidaMaxima = 10;
this.vida = vidaMaxima;
this.ultimoDaño = 0;
		
		actualizarCamara();
		inicializarAnimaciones();
	}

	public void recibirDaño(int daño) {
    long tiempoActual = System.nanoTime();
    if (tiempoActual - ultimoDaño > TIEMPO_INVULNERABILIDAD) {
        vida -= daño;
        ultimoDaño = tiempoActual;
        // Eliminado el System.out.println para que no aparezca en consola
    }
}

public void verificarColisionesDisparosConEnemigo(Enemigo enemigo) {
    Iterator<Disparo> iterator = disparos.iterator();
    while (iterator.hasNext()) {
        Disparo disparo = iterator.next();
        if (disparo.obtenerRectangulo().intersects(enemigo.obtenerRectangulo().getBoundsInLocal())) {
            enemigo.recibirDaño(1);
            iterator.remove();
            break;
        }
    }
}

public int getVida() { return vida; }
public int getVidaMaxima() { return vidaMaxima; }

	public String getAnimacionActual() {
		return animacionActual;
	}

	public void setAnimacionActual(String animacionActual) {
		this.animacionActual = animacionActual;
	}
	
	public void disparar(long tiempoActual) {
		// Verificar cooldown
		if (tiempoActual - ultimoDisparo < COOLDOWN_DISPARO) {
			return;
		}
		
		ultimoDisparo = tiempoActual;
		
		String direccionDisparo = determinarDireccionDisparo();
		
		// Crear el disparo en la posición del jugador
		double xDisparo = this.x + (ANCHO_JUGADOR / 2) - 10;
		double yDisparo = this.y + (ALTO_JUGADOR / 2) - 10;
		
		Disparo nuevoDisparo = new Disparo(xDisparo, yDisparo, direccionDisparo, 8, MUNDO_ANCHO, MUNDO_ALTO);
		disparos.add(nuevoDisparo);
	}

	private String determinarDireccionDisparo() {
		if (App.derecha) return "derecha";
		if (App.izquierda) return "izquierda";
		if (App.arriba) return "arriba";
		if (App.abajo) return "abajo";
		
		if (animacionActual.contains("Derecha")) return "derecha";
		if (animacionActual.contains("Izquierda")) return "izquierda";
		if (animacionActual.contains("Arriba")) return "arriba";
		if (animacionActual.contains("Abajo")) return "abajo";
		
		return "arriba"; // Por defecto dispara hacia arriba
	}
	
	public double getVelocidad() {
		return velocidad;
	}
	
	public void setVelocidad(int velocidad) {
		this.velocidad = velocidad;
	}
	
	public double getX() {
		return x;
	}
	
	public void setX(int x) {
		this.x = x;
	}
	
	public double getY() {
		return y;
	}
	
	public void setY(int y) {
		this.y = y;
	}
	
	public String getIndiceImagen() {
		return indiceImagen;
	}
	
	public void setIndiceImagen(String indiceImagen) {
		this.indiceImagen = indiceImagen;
	}
	
	public double getCamaraX() {
		return camaraX;
	}
	
	public double getCamaraY() {
		return camaraY;
	}
	
	public int getPuntuacion() {
		return puntuacion;
	}
	
	public int getCantidadDisparos() {
		return disparos.size();
	}
	
	public double getProgresoVertical() {
		double maxCamaraY = MUNDO_ALTO - VENTANA_ALTO;
		double progreso = (camaraY / maxCamaraY) * 100;
		return Math.min(100, Math.max(0, progreso));
	}
	
	public void actualizarAnimacion(double t, long tiempoNano) {
		Rectangle coordenadasActuales = this.animaciones.get(animacionActual).calcularFrame(t);
		this.xImagen = (int)coordenadasActuales.getX();
		this.yImagen = (int)coordenadasActuales.getY();
		this.anchoImagen = (int)coordenadasActuales.getWidth();
		this.altoImagen = (int)coordenadasActuales.getHeight();
		
		actualizarDisparos();
	}

	private void actualizarDisparos() {
		Iterator<Disparo> iterator = disparos.iterator();
		while (iterator.hasNext()) {
			Disparo disparo = iterator.next();
			disparo.actualizar();
			
			// Solo eliminar si está fuera de los límites del MUNDO
			if (!disparo.isActivo()) {
				iterator.remove();
			}
		}
	}
	
	public void mover() {
		if (App.derecha) {
			this.x += velocidad;
		}
		if (App.izquierda) {
			this.x -= velocidad;
		}
		if (App.arriba) {
			this.y -= velocidad;
		}
		if (App.abajo) {
			this.y += velocidad;
		}
		
		// Restricciones del mundo
		if (this.x < 0) this.x = 0;
		if (this.x + ANCHO_JUGADOR > MUNDO_ANCHO) this.x = MUNDO_ANCHO - ANCHO_JUGADOR;
		if (this.y < 0) this.y = 0;
		if (this.y + ALTO_JUGADOR > MUNDO_ALTO) this.y = MUNDO_ALTO - ALTO_JUGADOR;
	}
	
	public void actualizarCamara() {
		double targetCamaraX = this.x - VENTANA_ANCHO / 2 + ANCHO_JUGADOR / 2;
		double targetCamaraY = this.y - VENTANA_ALTO / 2 + ALTO_JUGADOR / 2;
		
		if (targetCamaraX < 0) {
			camaraX = 0;
		} else if (targetCamaraX + VENTANA_ANCHO > MUNDO_ANCHO) {
			camaraX = MUNDO_ANCHO - VENTANA_ANCHO;
		} else {
			camaraX = targetCamaraX;
		}
		
		if (targetCamaraY < 0) {
			camaraY = 0;
		} else if (targetCamaraY + VENTANA_ALTO > MUNDO_ALTO) {
			camaraY = MUNDO_ALTO - VENTANA_ALTO;
		} else {
			camaraY = targetCamaraY;
		}
	}
		
	
	
	public void pintar(GraphicsContext graficos) {
    graficos.drawImage(
            App.imagenes.get(this.indiceImagen), 
            this.xImagen, this.yImagen, 
            this.anchoImagen, this.altoImagen,
            this.x, this.y,
            this.anchoImagen, this.altoImagen
    );
    
    // Dibujar barra de vida del jugador (sobre el personaje)
    double barraAncho = 50;
    double barraAlto = 5;
    double barraX = this.x + (ANCHO_JUGADOR - barraAncho) / 2;
    double barraY = this.y - 15;
    
    graficos.setFill(Color.RED);
    graficos.fillRect(barraX, barraY, barraAncho, barraAlto);
    graficos.setFill(Color.GREEN);
    double porcentajeVida = (double) vida / vidaMaxima;
    graficos.fillRect(barraX, barraY, barraAncho * porcentajeVida, barraAlto);
    
    // Dibujar disparos
    for (Disparo disparo : disparos) {
        disparo.pintar(graficos);
    }
}


	//public void pintar(GraphicsContext graficos) {
	//	graficos.drawImage(
	//			App.imagenes.get(this.indiceImagen), 
	//			this.xImagen, this.yImagen, 
	//			this.anchoImagen, this.altoImagen,
	//			this.x, this.y,
	//			this.anchoImagen, this.altoImagen
	//	);
	//	
	//	// Dibujar el rectángulo de colisión
	//	graficos.setStroke(Color.GREEN);
	//	graficos.setLineWidth(1);
	//	graficos.strokeRect(this.x, this.y, ANCHO_JUGADOR, ALTO_JUGADOR);
	//	
	//	// Dibujar disparos
	//	for (Disparo disparo : disparos) {
	//		disparo.pintar(graficos);
	//	}
	//}

	public void verificarColisionesDisparos(Item item) {
		Iterator<Disparo> iterator = disparos.iterator();
		while (iterator.hasNext()) {
			Disparo disparo = iterator.next();
			if (disparo.obtenerRectangulo().intersects(item.obtenerRectangulo().getBoundsInLocal())) {
				if (!item.isCapturado()) {
					this.puntuacion += 10;
					System.out.println("¡Item golpeado por disparo! +10 puntos");
				}
				item.setCapturado(true);
				iterator.remove();
				break;
			}
		}
	}
	
	public Rectangle obtenerRectangulo() {
		return new Rectangle(this.x, this.y, ANCHO_JUGADOR, ALTO_JUGADOR);
	}
	
	public void inicializarAnimaciones() {
		animaciones = new HashMap<String, Animacion>();
		
		Rectangle coordenadasCorrerDerecha[] = {
				new Rectangle(124,99,22,33),
				new Rectangle(151,98,15,34),
				new Rectangle(173,97,15,35),
				new Rectangle(193,99,23,32),
				new Rectangle(220,98,15,34),
				new Rectangle(241,97,22,33)
		};
		Animacion animacionCorrerDerecha = new Animacion("correrDerecha", coordenadasCorrerDerecha, 0.13);
		animaciones.put("correrDerecha", animacionCorrerDerecha);

		Rectangle coordenadasCorrerIzquierda[] = {
				new Rectangle(411,446,16,35),
				new Rectangle(433,447,15,34),
				new Rectangle(452,449,23,32),
				new Rectangle(480,446,15,35),
				new Rectangle(502,447,15,34),
				new Rectangle(522,448,22,33),
		};
		Animacion animacionCorrerIzquierda = new Animacion("correrIzquierda", coordenadasCorrerIzquierda, 0.13);
		animaciones.put("correrIzquierda", animacionCorrerIzquierda);

		Rectangle coordenadasCorrerAbajo[] = {
				new Rectangle(129,14,17,35),
				new Rectangle(149,16,18,33),
				new Rectangle(170,13,13,36),
				new Rectangle(192,14,17,35),
				new Rectangle(212,16,18,32),
				new Rectangle(233,13,19,35)
		};
		Animacion animacionCorrerAbajo = new Animacion("correrAbajo", coordenadasCorrerAbajo, 0.13);
		animaciones.put("correrAbajo", animacionCorrerAbajo);

		Rectangle coordenadasCorrerArriba[] = {
				new Rectangle(129,56,17,32),
				new Rectangle(149,59,19,32),
				new Rectangle(171,58,19,33),
				new Rectangle(193,56,16,35),
				new Rectangle(212,59,19,32),
				new Rectangle(234,58,19,34)
		};
		Animacion animacionCorrerArriba = new Animacion("correrArriba", coordenadasCorrerArriba, 0.13);
		animaciones.put("correrArriba", animacionCorrerArriba);

		Rectangle coordenadasDescansoDeFrente[] = {
				new Rectangle(58,13,17,36),
				new Rectangle(78,13,17,36),
				new Rectangle(98,13,17,36),
		};
		Animacion animacionDescansoDeFrente = new Animacion("descansoDeFrente", coordenadasDescansoDeFrente, 0.2);
		animaciones.put("descansoDeFrente", animacionDescansoDeFrente);

		Rectangle coordenadasEspadazoDerecha[] = {
				new Rectangle(310,263,30,30),
				new Rectangle(347,263,30,30),
		}; 
		Animacion espadazoDerecha = new Animacion("espadazoDerecha", coordenadasEspadazoDerecha, 0.09);
		animaciones.put("espadazoDerecha", espadazoDerecha);

		Rectangle coordenadasEspadazoIzquierda[] = {
				new Rectangle(488,558,30,31),
				new Rectangle(526,558,29,31),
		}; 
		Animacion espadazoIzquierda = new Animacion("espadazoIzquierda", coordenadasEspadazoIzquierda, 0.09);
		animaciones.put("espadazoIzquierda", espadazoIzquierda);

		Rectangle coordenadasespadazoArriba[] = {
				new Rectangle(400,204,32,35)
		};
		Animacion espadazoArriba = new Animacion("espadazoArriba", coordenadasespadazoArriba, 0.09);
		animaciones.put("espadazoArriba", espadazoArriba);
	}

	
	
	public void verificarColisiones(Item item) {
		if (this.obtenerRectangulo().intersects(item.obtenerRectangulo().getBoundsInLocal())) {
			System.out.println("Estan colisionando");
			if (!item.isCapturado())
				this.puntuacion++;
			item.setCapturado(true);				
		}
	}




	public void curar(int cantidad) {
    vida += cantidad;
    if (vida > vidaMaxima) {
        vida = vidaMaxima;
    }
    System.out.println("Vida restaurada. Vida actual: " + vida + "/" + vidaMaxima);
}
}