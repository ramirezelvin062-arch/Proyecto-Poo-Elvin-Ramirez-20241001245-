package com.unah;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Set;
import com.unah.clases.DisparoEnemigo;
import com.unah.clases.Enemigo;
import com.unah.clases.Item;
import com.unah.clases.JugadorAnimado;
import com.unah.clases.Tile;
import javafx.animation.AnimationTimer;
import javafx.application.Application;
import javafx.event.EventHandler;
import javafx.scene.Group;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.input.KeyEvent;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.stage.Stage;

public class App extends Application{
	//Para controlar las pantallas 
	private boolean juegoTerminado = false;
    private boolean juegoGanado = false;
    private int puntuacionFinal = 0;

	//Para que los tiles tipo 5 hagan dano
	private ArrayList<Tile> tilesDañinos;
    
    //Para las teclas
	private Set<String> teclasActivas = new HashSet<>();
	
    private Scene escena;
	private Group root;
	private Canvas canvas;
	private GraphicsContext graficos;
	private JugadorAnimado jugadorAnimado;
	public static boolean derecha=false;
	public static boolean izquierda=false;
	public static boolean arriba=false;
	public static boolean abajo=false;
	public static HashMap<String, Image> imagenes;
	private Item item;
	private Item item2;
	
	// Lista de items dinámicos (los que sueltan los enemigos)
	private ArrayList<Item> itemsDinamicos;
	
	private ArrayList<Tile> tiles;
	
	// Lista de enemigos
	private ArrayList<Enemigo> enemigos;
	private ArrayList<Enemigo> enemigosActivos;
	private Set<Integer> enemigosEliminados;
	
	// Variable para controlar si el jugador ya se movió
	public static boolean jugadorSeMovio = false;
	
	// Dimensiones del MUNDO y la VENTANA
	private final double MUNDO_ANCHO = 1000;
	private final double MUNDO_ALTO = 3000;
	private final double VENTANA_ANCHO = 1000;
	private final double VENTANA_ALTO = 500;
	
	// Probabilidad de que un enemigo suelte un item de vida (30%)
	private final double PROBABILIDAD_ITEM_VIDA = 0.3;
	
	private int[][] mapa = {
	 {4, 4, 3, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 3, 4, 4, 4, 4, 4, 3, 4, 4},
    {4, 4, 4, 4, 2, 4, 4, 4, 4, 4, 4, 4, 4, 4, 3, 4, 4, 4, 3, 4, 2, 4, 3, 4, 4},
    {4, 4, 4, 4, 3, 4, 4, 4, 5, 5, 5, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4},
    {4, 4, 2, 4, 4, 4, 4, 4, 5, 2, 5, 4, 4, 4, 4, 4, 4, 2, 4, 4, 4, 4, 4, 4, 4},
    {4, 4, 3, 4, 4, 4, 2, 4, 5, 5, 5, 4, 4, 4, 3, 4, 4, 3, 4, 4, 4, 4, 4, 4, 4},
    {4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 3, 4, 4, 4, 4, 3, 4, 3, 4, 2, 4, 4, 4, 3},
    {4, 3, 4, 3, 4, 4, 4, 4, 4, 4, 3, 4, 2, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4},
    {4, 4, 4, 4, 4, 4, 2, 4, 4, 4, 4, 4, 3, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4},
    {4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 2, 4, 4},
    {4, 4, 4, 4, 3, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 2, 4, 4},
    {4, 4, 2, 3, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4},
    {4, 4, 4, 4, 4, 4, 4, 3, 4, 4, 4, 4, 4, 4, 4, 2, 4, 4, 4, 3, 4, 4, 4, 4, 4},
    {4, 4, 4, 4, 4, 2, 4, 4, 4, 3, 4, 4, 4, 4, 3, 4, 4, 3, 4, 4, 4, 4, 2, 4, 4},
    {4, 4, 4, 4, 4, 3, 3, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 2, 4, 3, 4, 4, 4, 4},
    {4, 4, 2, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 3, 4, 4, 5, 4, 4, 4, 4},
    {4, 4, 4, 4, 4, 4, 4, 4, 3, 4, 4, 2, 4, 4, 4, 4, 4, 4, 4, 4, 3, 4, 4, 4, 4},
    {4, 4, 3, 4, 4, 4, 4, 3, 3, 4, 4, 4, 4, 4, 4, 2, 4, 4, 4, 3, 4, 4, 3, 4, 3},
    {4, 4, 4, 4, 4, 4, 4, 4, 3, 4, 4, 4, 4, 4, 3, 4, 4, 4, 4, 2, 4, 4, 4, 4, 4},
    {4, 2, 4, 4, 4, 4, 4, 3, 4, 4, 4, 3, 4, 3, 4, 4, 4, 4, 4, 3, 4, 4, 4, 4, 4},
    {4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 3, 4, 4, 2, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4},
    {4, 4, 3, 4, 4, 4, 4, 4, 4, 3, 4, 4, 4, 4, 4, 4, 4, 4, 4, 3, 4, 2, 4, 4, 4},
    {4, 4, 4, 4, 5, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 3, 4, 4, 4, 4, 4, 4, 2},
    {4, 4, 4, 5, 3, 5, 4, 4, 4, 4, 4, 4, 4, 3, 3, 4, 2, 4, 4, 4, 4, 4, 4, 4, 4},
    {4, 4, 2, 4, 5, 4, 4, 4, 4, 4, 4, 4, 3, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4},
    {4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 2, 4, 4, 3, 4, 4, 4},
    {4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 3, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 3},
    {4, 4, 4, 2, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 5, 4, 4, 4, 4},
    {4, 4, 4, 4, 4, 4, 4, 4, 3, 4, 4, 4, 4, 3, 3, 4, 4, 4, 3, 5, 5, 5, 2, 4, 4},
    {4, 4, 4, 4, 4, 3, 4, 4, 4, 4, 4, 4, 4, 4, 4, 2, 4, 4, 4, 4, 4, 4, 4, 4, 4},
    {4, 4, 4, 4, 4, 4, 4, 4, 3, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 2, 4, 4, 4, 4, 4},
    {4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 3, 3, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4},
    {4, 4, 4, 4, 4, 4, 3, 4, 4, 3, 4, 2, 4, 4, 4, 4, 4, 4, 4, 4, 4, 3, 4, 4, 4},
    {4, 2, 4, 4, 4, 4, 4, 4, 3, 4, 4, 4, 3, 4, 4, 4, 4, 4, 5, 4, 4, 4, 4, 4, 3},
    {4, 4, 4, 3, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 2, 4, 4, 3, 4, 4, 4},
    {4, 4, 4, 4, 4, 2, 5, 4, 4, 4, 4, 4, 4, 4, 3, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4},
    {4, 4, 4, 4, 4, 5, 4, 5, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 2, 4, 3, 4, 4},
    {4, 4, 4, 4, 3, 4, 5, 4, 4, 4, 3, 4, 4, 4, 3, 3, 4, 3, 4, 4, 4, 4, 3, 4, 4},
    {4, 5, 4, 3, 4, 4, 3, 4, 4, 4, 4, 2, 4, 4, 4, 4, 3, 4, 4, 4, 5, 4, 4, 4, 4},
    {4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 3, 4, 4, 4, 4, 4},
    {4, 4, 4, 4, 4, 4, 4, 4, 2, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 3, 3},
    {4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 3, 4, 2, 4, 4, 4, 4, 4, 4, 4, 4},
    {4, 4, 4, 4, 4, 4, 3, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4},
    {3, 4, 4, 4, 4, 4, 3, 4, 4, 4, 4, 4, 4, 4, 2, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4},
    {4, 4, 4, 4, 4, 4, 4, 4, 3, 4, 4, 4, 4, 3, 4, 3, 4, 4, 4, 4, 4, 3, 4, 4, 4},
    {4, 4, 2, 4, 3, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 3, 4, 4, 4},
    {4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 3, 4, 4, 4, 4, 4, 4, 4, 4, 4},
    {4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 2, 4, 4, 4, 4, 4, 4, 4, 4, 4},
    {4, 3, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4},
    {4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 3, 3, 3, 4, 4, 4, 3, 4, 4, 4, 3, 4, 4},
    {3, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 3, 4, 4, 4, 4, 4, 4, 4, 4, 3, 4},
    {4, 4, 4, 4, 4, 4, 2, 4, 4, 4, 4, 3, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 3},
    {4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4},
    {4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 3, 4, 4, 4, 3, 4, 4, 3, 4, 4, 5, 4, 5, 4, 3},
    {4, 4, 4, 4, 4, 4, 4, 3, 4, 4, 3, 4, 4, 4, 4, 4, 2, 3, 4, 4, 4, 4, 4, 4, 4},
    {4, 4, 4, 4, 5, 4, 3, 4, 3, 4, 4, 3, 4, 4, 4, 4, 4, 4, 3, 4, 5, 4, 5, 4, 4},
    {4, 4, 4, 4, 4, 4, 4, 4, 4, 3, 4, 4, 4, 4, 4, 4, 4, 4, 4, 3, 4, 4, 2, 4, 4},
    {3, 4, 4, 4, 4, 4, 4, 3, 4, 4, 4, 4, 3, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4},
    {4, 4, 4, 4, 5, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 2, 4, 4, 4, 4},
    {4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 5, 3, 4},
    {4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 3, 4, 4, 4, 4, 4, 2, 4, 3, 5, 5, 3},
    {4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4},
    {4, 4, 4, 3, 4, 4, 3, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 2, 4, 4, 4, 4},
    {4, 4, 4, 4, 4, 4, 4, 4, 4, 3, 4, 4, 4, 4, 4, 4, 4, 3, 4, 4, 4, 4, 4, 4, 3},
    {4, 4, 3, 3, 4, 4, 4, 4, 4, 3, 4, 4, 4, 4, 4, 2, 4, 4, 4, 4, 4, 4, 4, 3, 4},
    {4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4},
    {4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4},
    {4, 4, 4, 3, 4, 3, 4, 4, 4, 4, 4, 3, 4, 4, 2, 3, 4, 4, 4, 4, 4, 3, 4, 4, 4},
    {4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4},
    {4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4},
    {4, 4, 4, 4, 3, 4, 4, 4, 4, 3, 4, 4, 4, 3, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4},
    {4, 4, 4, 4, 4, 4, 4, 4, 4, 3, 4, 4, 4, 3, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4},
    {4, 3, 4, 4, 4, 4, 2, 4, 4, 4, 4, 3, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4},
    {4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 3, 4, 4},
    {5, 2, 4, 4, 3, 4, 4, 4, 4, 3, 4, 4, 4, 4, 4, 3, 4, 4, 4, 4, 4, 4, 4, 4, 4},
    {5, 5, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4}
	};
	
	public static void main(String[] args) {
		launch(args);
	}

	@Override
	public void start(Stage ventana) throws Exception {
		inicializarComponentes();
		graficos = canvas.getGraphicsContext2D();
		root.getChildren().add(canvas);
		ventana.setScene(escena);
		ventana.setTitle("Juego - Proyecto de POO");
		ventana.setResizable(false);
		gestionarEventos();
		ventana.show();
		cicloJuego();		
	}
	
	public void inicializarComponentes() {
		// El jugador aparece en la parte inferior del mapa (y=2900)
		jugadorAnimado = new JugadorAnimado(485, 2900, "Chrono", 0.7, "descansoDeFrente", 
											MUNDO_ANCHO, MUNDO_ALTO, VENTANA_ANCHO, VENTANA_ALTO);
		root = new Group();
		escena = new Scene(root, VENTANA_ANCHO, VENTANA_ALTO);
		canvas = new Canvas(VENTANA_ANCHO, VENTANA_ALTO);
		imagenes = new HashMap<String,Image>();
		
		// Items fijos del mapa
		item = new Item(500, 2500, 0, 0, "item");
		item2 = new Item(600, 2000, 0, 0, "item");
		
		// Lista de items dinámicos
		itemsDinamicos = new ArrayList<>();
		
		// INICIALIZAR ENEMIGOS
		enemigos = new ArrayList<>();
		enemigosActivos = new ArrayList<>();
		enemigosEliminados = new HashSet<>();
		inicializarEnemigos();
		
		 tilesDañinos = new ArrayList<>();
		cargarImagenes();
		cargarTiles();
	}
	
	public void cargarImagenes() {
    imagenes.put("tilemap", new Image(getClass().getResource("tilemap.png").toExternalForm()));
    imagenes.put("Chrono", new Image(getClass().getResource("Chrono.png").toExternalForm()));
    imagenes.put("item", new Image(getClass().getResource("item.png").toExternalForm()));
    imagenes.put("disparo", new Image(getClass().getResource("disparo.png").toExternalForm()));
    
    // LAS 3 IMÁGENES DE ENEMIGOS
    imagenes.put("enemigo1", new Image(getClass().getResource("enemigo1.png").toExternalForm()));
    imagenes.put("enemigo2", new Image(getClass().getResource("enemigo2.png").toExternalForm()));
    imagenes.put("enemigo3", new Image(getClass().getResource("enemigo3.png").toExternalForm()));
    
    // Item de vida
    imagenes.put("itemVida", new Image(getClass().getResource("itemVida.png").toExternalForm()));
}

	private String obtenerEnemigoAleatorio() {
    int tipo = (int)(Math.random() * 3) + 1; // 1, 2 o 3
    return "enemigo" + tipo;
}
	
	public void inicializarEnemigos() {
		// Primera oleada - Parte baja del mapa
    enemigos.add(new Enemigo(200, 2800, obtenerEnemigoAleatorio(), MUNDO_ANCHO, MUNDO_ALTO));
    enemigos.add(new Enemigo(400, 2700, obtenerEnemigoAleatorio(), MUNDO_ANCHO, MUNDO_ALTO));
    enemigos.add(new Enemigo(600, 2850, obtenerEnemigoAleatorio(), MUNDO_ANCHO, MUNDO_ALTO));
    enemigos.add(new Enemigo(800, 2750, obtenerEnemigoAleatorio(), MUNDO_ANCHO, MUNDO_ALTO));
    
    // Segunda oleada - Parte media
    enemigos.add(new Enemigo(150, 2400, obtenerEnemigoAleatorio(), MUNDO_ANCHO, MUNDO_ALTO));
    enemigos.add(new Enemigo(350, 2300, obtenerEnemigoAleatorio(), MUNDO_ANCHO, MUNDO_ALTO));
    enemigos.add(new Enemigo(550, 2200, obtenerEnemigoAleatorio(), MUNDO_ANCHO, MUNDO_ALTO));
    enemigos.add(new Enemigo(750, 2350, obtenerEnemigoAleatorio(), MUNDO_ANCHO, MUNDO_ALTO));
    enemigos.add(new Enemigo(850, 2100, obtenerEnemigoAleatorio(), MUNDO_ANCHO, MUNDO_ALTO));
    
    // Tercera oleada - Parte alta
    enemigos.add(new Enemigo(300, 1900, obtenerEnemigoAleatorio(), MUNDO_ANCHO, MUNDO_ALTO));
    enemigos.add(new Enemigo(500, 1800, obtenerEnemigoAleatorio(), MUNDO_ANCHO, MUNDO_ALTO));
    enemigos.add(new Enemigo(700, 1700, obtenerEnemigoAleatorio(), MUNDO_ANCHO, MUNDO_ALTO));
    enemigos.add(new Enemigo(450, 1600, obtenerEnemigoAleatorio(), MUNDO_ANCHO, MUNDO_ALTO));
    enemigos.add(new Enemigo(650, 1550, obtenerEnemigoAleatorio(), MUNDO_ANCHO, MUNDO_ALTO));
    
    // Cuarta oleada - Zona superior
    enemigos.add(new Enemigo(250, 1400, obtenerEnemigoAleatorio(), MUNDO_ANCHO, MUNDO_ALTO));
    enemigos.add(new Enemigo(450, 1300, obtenerEnemigoAleatorio(), MUNDO_ANCHO, MUNDO_ALTO));
    enemigos.add(new Enemigo(650, 1200, obtenerEnemigoAleatorio(), MUNDO_ANCHO, MUNDO_ALTO));
    enemigos.add(new Enemigo(350, 1100, obtenerEnemigoAleatorio(), MUNDO_ANCHO, MUNDO_ALTO));
    enemigos.add(new Enemigo(550, 1050, obtenerEnemigoAleatorio(), MUNDO_ANCHO, MUNDO_ALTO));
    
    // Jefes
    enemigos.add(new Enemigo(500, 500, obtenerEnemigoAleatorio(), MUNDO_ANCHO, MUNDO_ALTO));
    enemigos.add(new Enemigo(500, 100, obtenerEnemigoAleatorio(), MUNDO_ANCHO, MUNDO_ALTO));
    
    // Asignar ID a cada enemigo
    for (int i = 0; i < enemigos.size(); i++) {
        enemigos.get(i).setId(i);
    }
	}
	
	// Método para crear un item de vida cuando un enemigo muere
	private void crearItemDeVida(double x, double y) {
    // Probabilidad de que suelte un item
    if (Math.random() < PROBABILIDAD_ITEM_VIDA) {
        // Usar la imagen "itemVida" en lugar de "item"
        Item itemVida = new Item(x, y, "itemVida", 1); // Tipo 1 = item de vida
        itemsDinamicos.add(itemVida);
        System.out.println("¡Item de vida creado en (" + x + ", " + y + ")!");
    }
}
	
	public void pintar() {
    // Limpiar la ventana
    graficos.setFill(Color.WHITE);
    graficos.fillRect(0, 0, VENTANA_ANCHO, VENTANA_ALTO);
    graficos.setFill(Color.BLACK);
    
    if (juegoTerminado) {
        // PANTALLA DE GAME OVER
        graficos.setFill(Color.BLACK);
        graficos.fillRect(0, 0, VENTANA_ANCHO, VENTANA_ALTO);
        
        graficos.setFill(Color.RED);
        graficos.setFont(javafx.scene.text.Font.font(48));
        graficos.fillText("GAME OVER", VENTANA_ANCHO/2 - 140, VENTANA_ALTO/2 - 50);
        
        graficos.setFill(Color.WHITE);
        graficos.setFont(javafx.scene.text.Font.font(24));
        graficos.fillText("Puntuación final: " + puntuacionFinal, VENTANA_ANCHO/2 - 100, VENTANA_ALTO/2);
        
        graficos.setFill(Color.YELLOW);
        graficos.fillText("Presiona ESPACIO para volver a jugar", VENTANA_ANCHO/2 - 180, VENTANA_ALTO/2 + 50);
        
    } else if (juegoGanado) {
        // PANTALLA DE VICTORIA
        graficos.setFill(Color.DARKBLUE);
        graficos.fillRect(0, 0, VENTANA_ANCHO, VENTANA_ALTO);
        
        graficos.setFill(Color.GOLD);
        graficos.setFont(javafx.scene.text.Font.font(48));
        graficos.fillText("¡GANASTE!", VENTANA_ANCHO/2 - 130, VENTANA_ALTO/2 - 50);
        
        graficos.setFill(Color.WHITE);
        graficos.setFont(javafx.scene.text.Font.font(24));
        graficos.fillText("Puntuación final: " + puntuacionFinal, VENTANA_ANCHO/2 - 100, VENTANA_ALTO/2);
        graficos.fillText("Enemigos eliminados: " + enemigosEliminados.size() + "/" + enemigos.size(), 
                         VENTANA_ANCHO/2 - 120, VENTANA_ALTO/2 + 30);
        
        graficos.setFill(Color.YELLOW);
        graficos.fillText("Presiona ESPACIO para volver a jugar", VENTANA_ANCHO/2 - 180, VENTANA_ALTO/2 + 80);
        
    } else {
        // JUEGO NORMAL
        graficos.save();
        graficos.translate(-jugadorAnimado.getCamaraX(), -jugadorAnimado.getCamaraY());
        
        // Pintar elementos del mundo
        for (int i = 0; i < tiles.size(); i++) {
            tiles.get(i).pintar(graficos);
        }
        
        item.pintar(graficos);
        item2.pintar(graficos);
        
        for (Item itemDinamico : itemsDinamicos) {
            itemDinamico.pintar(graficos);
        }
        
        for (Enemigo enemigo : enemigosActivos) {
            enemigo.pintar(graficos);
        }
        
        jugadorAnimado.pintar(graficos);
        graficos.restore();
        
        // UI FIJA
        graficos.setFill(Color.BLACK);
        
        if (!jugadorSeMovio) {
            graficos.setFill(Color.RED);
            graficos.fillText("¡Muévete para activar los enemigos!", 10, 40);
        }
        
        // Barra de vida
        double barraAncho = 200;
        double barraAlto = 20;
        double barraX = VENTANA_ANCHO - barraAncho - 10;
        double barraY = 10;
        
        graficos.setFill(Color.DARKRED);
        graficos.fillRect(barraX, barraY, barraAncho, barraAlto);
        graficos.setFill(Color.RED);
        double porcentajeVida = (double) jugadorAnimado.getVida() / jugadorAnimado.getVidaMaxima();
        graficos.fillRect(barraX, barraY, barraAncho * porcentajeVida, barraAlto);
        graficos.setStroke(Color.BLACK);
        graficos.strokeRect(barraX, barraY, barraAncho, barraAlto);
        
        // Mostrar puntuación y enemigos restantes
        graficos.setFill(Color.BLACK);
        graficos.fillText("Puntuación: " + jugadorAnimado.getPuntuacion(), 10, 20);
        graficos.fillText("Enemigos: " + enemigosEliminados.size() + "/" + enemigos.size(), 10, 60);
    }
}

private void reiniciarJuego() {
    // Reiniciar variables de estado
    juegoTerminado = false;
    juegoGanado = false;
    jugadorSeMovio = false;
    puntuacionFinal = 0;
    
    // Limpiar listas
    enemigos.clear();
    enemigosActivos.clear();
    enemigosEliminados.clear();
    itemsDinamicos.clear();
    
    // Reiniciar jugador
    jugadorAnimado = new JugadorAnimado(485, 2900, "Chrono", 0.7, "descansoDeFrente", 
                                        MUNDO_ANCHO, MUNDO_ALTO, VENTANA_ANCHO, VENTANA_ALTO);
    
    // Reiniciar enemigos
    inicializarEnemigos();
}
	
	//private int contarItemsVida() {
	//	int count = 0;
	//	for (Item item : itemsDinamicos) {
	//		if (!item.isCapturado() && item.getTipo() == 1) {
	//			count++;
	//		}
	//	}
	//	return count;
	//}
	
	public void cargarTiles() {
    tiles = new ArrayList<Tile>();
    tilesDañinos = new ArrayList<Tile>();
    
    for(int i = 0; i < mapa.length; i++) {
        for(int j = 0; j < mapa[i].length; j++) {
            if (mapa[i][j] != 0) {
                Tile tile = new Tile(mapa[i][j], j * 40, i * 40, "tilemap", 0);
                tiles.add(tile);
                
                // Si es tipo 5, agregarlo a la lista de tiles dañinos
                if (mapa[i][j] == 5) {
                    tilesDañinos.add(tile);
                }
            }
        }
    }
}


private void verificarColisionesTilesDañinos() {
    Rectangle rectJugador = jugadorAnimado.obtenerRectangulo();
    
    for (Tile tile : tilesDañinos) {
        // Crear rectángulo del tile (asumiendo 40x40)
        Rectangle rectTile = new Rectangle(tile.getX(), tile.getY(), 40, 40);
        
        if (rectJugador.intersects(rectTile.getBoundsInLocal())) {
            jugadorAnimado.recibirDaño(1); // 1 punto de daño
            break; // Salir después del primer daño para evitar múltiples golpes
        }
    }
}
	
	public void gestionarEventos() {
    escena.setOnKeyPressed(new EventHandler<KeyEvent>() {
        @Override
        public void handle(KeyEvent evento) {
            String tecla = evento.getCode().toString();
            
            // Si el juego terminó (Game Over o Victoria) y presiona ESPACIO
            if ((juegoTerminado || juegoGanado) && tecla.equals("SPACE")) {
                reiniciarJuego();
                return;
            }
            
            // Si el juego está en curso
            if (!juegoTerminado && !juegoGanado) {
                teclasActivas.add(tecla);
                
                if (tecla.equals("UP") || tecla.equals("DOWN") || tecla.equals("LEFT") || tecla.equals("RIGHT")) {
                    jugadorSeMovio = true;
                }
                
                if (tecla.equals("SPACE")) {
                    jugadorAnimado.disparar(System.nanoTime());
                }
                
                actualizarVariablesBooleanas();
                tomarDecisionPorTeclasActivas();
            }
        }
    });
    
    escena.setOnKeyReleased(new EventHandler<KeyEvent>() {
        @Override
        public void handle(KeyEvent evento) {
            if (!juegoTerminado && !juegoGanado) {
                String tecla = evento.getCode().toString();
                teclasActivas.remove(tecla);
                
                actualizarVariablesBooleanas();
                tomarDecisionPorTeclasActivas();
            }
        }
    });
}
	
	private void actualizarVariablesBooleanas() {
		derecha = teclasActivas.contains("RIGHT");
		izquierda = teclasActivas.contains("LEFT");
		arriba = teclasActivas.contains("UP");
		abajo = teclasActivas.contains("DOWN");
	}
	
	private void tomarDecisionPorTeclasActivas() {
		if (teclasActivas.contains("SPACE") && teclasActivas.contains("UP") && teclasActivas.contains("RIGHT")) {
			jugadorAnimado.setAnimacionActual("espadazoArriba");
		}
		else if (teclasActivas.contains("SPACE") && teclasActivas.contains("UP") && teclasActivas.contains("LEFT")) {
			jugadorAnimado.setAnimacionActual("espadazoArriba");
		}
		else if (teclasActivas.contains("SPACE") && teclasActivas.contains("DOWN") && teclasActivas.contains("RIGHT")) {
			jugadorAnimado.setAnimacionActual("espadazoArriba");
		}
		else if (teclasActivas.contains("SPACE") && teclasActivas.contains("DOWN") && teclasActivas.contains("LEFT")) {
			jugadorAnimado.setAnimacionActual("espadazoArriba");
		}
		else if (teclasActivas.contains("RIGHT") && teclasActivas.contains("UP")) {
			jugadorAnimado.setAnimacionActual("correrArriba");
		}
		else if (teclasActivas.contains("RIGHT") && teclasActivas.contains("DOWN")) {
			jugadorAnimado.setAnimacionActual("correrAbajo");
		}
		else if (teclasActivas.contains("LEFT") && teclasActivas.contains("UP")) {
			jugadorAnimado.setAnimacionActual("correrArriba");
		}
		else if (teclasActivas.contains("LEFT") && teclasActivas.contains("DOWN")) {
			jugadorAnimado.setAnimacionActual("correrAbajo");
		}
		else if (teclasActivas.contains("RIGHT") && teclasActivas.contains("SPACE")) {
			jugadorAnimado.setAnimacionActual("espadazoDerecha");
		}
		else if (teclasActivas.contains("LEFT") && teclasActivas.contains("SPACE")) {
			jugadorAnimado.setAnimacionActual("espadazoIzquierda");
		}
		else if (teclasActivas.contains("UP") && teclasActivas.contains("SPACE")) {
			jugadorAnimado.setAnimacionActual("espadazoArriba");
		}
		else if (teclasActivas.contains("DOWN") && teclasActivas.contains("SPACE")) {
			jugadorAnimado.setAnimacionActual("espadazoArriba");
		}
		else if (teclasActivas.contains("RIGHT")) {
			jugadorAnimado.setAnimacionActual("correrDerecha");
		}
		else if (teclasActivas.contains("LEFT")) {
			jugadorAnimado.setAnimacionActual("correrIzquierda");
		}
		else if (teclasActivas.contains("UP")) {
			jugadorAnimado.setAnimacionActual("correrArriba");
		}
		else if (teclasActivas.contains("DOWN")) {
			jugadorAnimado.setAnimacionActual("correrAbajo");
		}
		else if (teclasActivas.contains("SPACE")) {
			jugadorAnimado.setAnimacionActual("espadazoArriba");
		}
		else {
			jugadorAnimado.setAnimacionActual("descansoDeFrente");
		}
	}
	
	public void cicloJuego() {
		long tiempoInicial = System.nanoTime();
		AnimationTimer animationTimer = new AnimationTimer() {
			@Override
			public void handle(long tiempoActualNanoSegundos) {
				double t = (tiempoActualNanoSegundos - tiempoInicial) / 1000000000.0;
				pintar();
				actualizar(t, tiempoActualNanoSegundos);
			}
		};
		animationTimer.start();
	}
	
	private void actualizarEnemigosActivos() {
		enemigosActivos.clear();
		
		double camaraX = jugadorAnimado.getCamaraX();
		double camaraY = jugadorAnimado.getCamaraY();
		double margen = 50;
		
		for (Enemigo enemigo : enemigos) {
			if (!enemigosEliminados.contains(enemigo.getId())) {
				if (enemigo.getX() >= camaraX - margen && 
					enemigo.getX() <= camaraX + VENTANA_ANCHO + margen &&
					enemigo.getY() >= camaraY - margen && 
					enemigo.getY() <= camaraY + VENTANA_ALTO + margen) {
					
					enemigosActivos.add(enemigo);
				}
			}
		}
	}
	
	public void actualizar(double t, long tiempoNano) {
    // Si el juego terminó, no actualizar nada
    if (juegoTerminado || juegoGanado) {
        return;
    }
    
    jugadorAnimado.mover();
    jugadorAnimado.actualizarCamara();
    jugadorAnimado.actualizarAnimacion(t, tiempoNano);
    
    verificarColisionesTilesDañinos();
    actualizarEnemigosActivos();
    
    // Verificar si el jugador murió
    if (jugadorAnimado.getVida() <= 0) {
        juegoTerminado = true;
        puntuacionFinal = jugadorAnimado.getVida();
        return;
    }
    
    Iterator<Enemigo> iterator = enemigosActivos.iterator();
    while (iterator.hasNext()) {
        Enemigo enemigo = iterator.next();
        
        if (jugadorSeMovio) {
            enemigo.actualizar(tiempoNano, jugadorAnimado.getX(), jugadorAnimado.getY());
        }
        
        jugadorAnimado.verificarColisionesDisparosConEnemigo(enemigo);
        
        if (!enemigo.isActivo()) {
            enemigosEliminados.add(enemigo.getId());
            crearItemDeVida(enemigo.getX(), enemigo.getY());
            iterator.remove();
            continue;
        }
        
        if (jugadorAnimado.obtenerRectangulo().intersects(enemigo.obtenerRectangulo().getBoundsInLocal())) {
            jugadorAnimado.recibirDaño(1);
        }
        
        for (DisparoEnemigo disparo : enemigo.getDisparos()) {
            if (disparo.obtenerRectangulo().intersects(jugadorAnimado.obtenerRectangulo().getBoundsInLocal())) {
                jugadorAnimado.recibirDaño(1);
                disparo.setActivo(false);
            }
        }
    }
    
    // Verificar VICTORIA (todos los enemigos eliminados)
    if (enemigosEliminados.size() == enemigos.size()) {
        juegoGanado = true;
        puntuacionFinal = jugadorAnimado.getVida();
        return;
    }
    
    // Verificar colisiones con items de vida
    Iterator<Item> itemIterator = itemsDinamicos.iterator();
    while (itemIterator.hasNext()) {
        Item itemVida = itemIterator.next();
        if (!itemVida.isCapturado()) {
            if (jugadorAnimado.obtenerRectangulo().intersects(itemVida.obtenerRectangulo().getBoundsInLocal())) {
                if (itemVida.getTipo() == 1) {
                    jugadorAnimado.curar(2);
                    System.out.println("¡Vida recuperada! +2 ❤");
                }
                itemVida.setCapturado(true);
                itemIterator.remove();
            }
        }
    }
    
    jugadorAnimado.verificarColisiones(item);
    jugadorAnimado.verificarColisiones(item2);
    jugadorAnimado.verificarColisionesDisparos(item);
    jugadorAnimado.verificarColisionesDisparos(item2);
}
}