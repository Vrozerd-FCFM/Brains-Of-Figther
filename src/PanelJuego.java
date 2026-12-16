import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.HashSet;
import java.util.Set;

public class PanelJuego extends JPanel implements ActionListener, KeyListener {

    static final int ANCHO = 800;
    static final int ALTO = 450;
    static final int SUELO = 390;
    static final String TITULO = "Brain Of Figther";

    private enum Pantalla { MENU, JUEGO }

    private final Timer timer = new Timer(16, this); // ~60 cuadros por segundo
    private final Set<Integer> teclas = new HashSet<>();

    private final Peleador j1 = new Peleador("Tung Sahur", new Color(205, 133, 63), 150, true);
    private final Peleador j2 = new Peleador("Tralalero", new Color(70, 130, 230), 590, false);
    private final Bot bot = new Bot(j2, j1);

    private Pantalla pantalla = Pantalla.MENU;
    private int opcionMenu = 0;                          // 0 = Multijugador, 1 = Offline
    private Bot.Dificultad dificultad = Bot.Dificultad.FACIL;
    private boolean modoOffline = false;
    private String ganador = null;

    public PanelJuego() {
        setPreferredSize(new Dimension(ANCHO, ALTO));
        setFocusable(true);
        addKeyListener(this);
    }

    public void iniciar() {
        requestFocusInWindow();
        timer.start();
    }

    // ---------------------------------------------------------------- flujo

    private void iniciarPartida(boolean offline) {
        modoOffline = offline;
        bot.setDificultad(dificultad);
        reiniciarPartida();
        pantalla = Pantalla.JUEGO;
    }

    private void reiniciarPartida() {
        j1.reiniciar();
        j2.reiniciar();
        bot.reiniciar();
        teclas.clear();
        ganador = null;
    }

    private void volverAlMenu() {
        reiniciarPartida();
        pantalla = Pantalla.MENU;
    }

    // ---------------------------------------------------------------- lógica

    @Override
    public void actionPerformed(ActionEvent e) {
        boolean jugando = pantalla == Pantalla.JUEGO && ganador == null;

        if (jugando) {
            // Jugador 1: A / D mover, W saltar, F pegar
            j1.mover((teclas.contains(KeyEvent.VK_D) ? 1 : 0) - (teclas.contains(KeyEvent.VK_A) ? 1 : 0));
            if (teclas.contains(KeyEvent.VK_W)) j1.saltar();
            if (teclas.contains(KeyEvent.VK_F)) j1.atacar();

            if (modoOffline) {
                // Jugador 2 lo controla el bot
                bot.actuar();
            } else {
                // Jugador 2: flechas mover y saltar, L pegar
                j2.mover((teclas.contains(KeyEvent.VK_RIGHT) ? 1 : 0) - (teclas.contains(KeyEvent.VK_LEFT) ? 1 : 0));
                if (teclas.contains(KeyEvent.VK_UP)) j2.saltar();
                if (teclas.contains(KeyEvent.VK_L)) j2.atacar();
            }

            // que se miren el uno al otro
            j1.mirandoDerecha = j1.x < j2.x;
            j2.mirandoDerecha = !j1.mirandoDerecha;
        }

        j1.actualizar(SUELO, ANCHO);
        j2.actualizar(SUELO, ANCHO);

        if (jugando) {
            revisarGolpe(j1, j2);
            revisarGolpe(j2, j1);

            if (j1.vida <= 0) ganador = j2.nombre;
            else if (j2.vida <= 0) ganador = j1.nombre;
        }

        repaint();
    }

    private void revisarGolpe(Peleador atacante, Peleador victima) {
        if (atacante.golpeActivo() && atacante.cajaGolpe().intersects(victima.caja())) {
            victima.recibirGolpe(10, atacante.mirandoDerecha);
            atacante.marcarGolpe();
        }
    }

    // ---------------------------------------------------------------- dibujo

    @Override
    protected void paintComponent(Graphics g0) {
        super.paintComponent(g0);
        Graphics2D g = (Graphics2D) g0;
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        dibujarEscenario(g);

        if (pantalla == Pantalla.MENU) {
            j1.dibujar(g);
            j2.dibujar(g);
            dibujarMenu(g);
        } else {
            dibujarPartida(g);
        }
    }

    private void dibujarEscenario(Graphics2D g) {
        g.setPaint(new GradientPaint(0, 0, new Color(255, 170, 120), 0, SUELO, new Color(255, 240, 160)));
        g.fillRect(0, 0, ANCHO, SUELO);
        g.setColor(new Color(90, 160, 80));
        g.fillRect(0, SUELO, ANCHO, ALTO - SUELO);
        g.setColor(new Color(60, 120, 50));
        g.fillRect(0, SUELO, ANCHO, 6);
    }

    private void dibujarMenu(Graphics2D g) {
        // título con sombra
        g.setFont(new Font("Arial", Font.BOLD, 56));
        int tw = g.getFontMetrics().stringWidth(TITULO);
        int tx = ANCHO / 2 - tw / 2;
        g.setColor(new Color(120, 60, 0));
        g.drawString(TITULO, tx + 4, 94);
        g.setColor(new Color(255, 230, 0));
        g.drawString(TITULO, tx, 90);

        // botones
        String[] textos = {
                "Multijugador",
                "Offline   <  " + dificultad.nombre + "  >"
        };
        for (int i = 0; i < textos.length; i++) {
            int bx = ANCHO / 2 - 170;
            int by = 150 + i * 85;
            boolean elegido = (i == opcionMenu);

            g.setColor(elegido ? new Color(255, 230, 0) : new Color(255, 255, 255, 200));
            g.fillRoundRect(bx, by, 340, 60, 30, 30);
            g.setColor(elegido ? new Color(120, 60, 0) : Color.DARK_GRAY);
            g.setStroke(new BasicStroke(elegido ? 5 : 3));
            g.drawRoundRect(bx, by, 340, 60, 30, 30);

            g.setFont(new Font("Arial", Font.BOLD, 26));
            int w = g.getFontMetrics().stringWidth(textos[i]);
            g.drawString(textos[i], ANCHO / 2 - w / 2, by + 39);
        }

        // ayudas
        g.setColor(new Color(0, 0, 0, 170));
        g.setFont(new Font("Arial", Font.PLAIN, 13));
        String ayuda1 = "Flechas arriba/abajo: elegir     Flechas izquierda/derecha: cambiar dificultad";
        String ayuda2 = "Enter: jugar";
        g.drawString(ayuda1, ANCHO / 2 - g.getFontMetrics().stringWidth(ayuda1) / 2, 335);
        g.drawString(ayuda2, ANCHO / 2 - g.getFontMetrics().stringWidth(ayuda2) / 2, 355);
    }

    private void dibujarPartida(Graphics2D g) {
        // barras de vida
        dibujarBarra(g, j1, 30, false);
        dibujarBarra(g, j2, ANCHO - 30 - 300, true);

        // personajes
        j1.dibujar(g);
        j2.dibujar(g);

        // modo y dificultad arriba al centro
        g.setColor(new Color(0, 0, 0, 170));
        g.setFont(new Font("Arial", Font.BOLD, 14));
        String modo = modoOffline ? "Offline - " + dificultad.nombre : "Multijugador";
        g.drawString(modo, ANCHO / 2 - g.getFontMetrics().stringWidth(modo) / 2, 38);

        // controles
        g.setFont(new Font("Arial", Font.PLAIN, 12));
        g.drawString("J1: A/D mover, W saltar, F pegar", 30, ALTO - 8);
        if (modoOffline) {
            String t = "Esc: menú";
            g.drawString(t, ANCHO - 30 - g.getFontMetrics().stringWidth(t), ALTO - 8);
        } else {
            g.drawString("J2: flechas mover/saltar, L pegar   |   Esc: menú", ANCHO - 330, ALTO - 8);
        }

        // pantalla de victoria
        if (ganador != null) {
            g.setColor(new Color(0, 0, 0, 150));
            g.fillRect(0, 0, ANCHO, ALTO);
            g.setColor(Color.YELLOW);
            g.setFont(new Font("Arial", Font.BOLD, 48));
            String texto = "¡" + ganador + " gana!";
            g.drawString(texto, ANCHO / 2 - g.getFontMetrics().stringWidth(texto) / 2, ALTO / 2);
            g.setColor(Color.WHITE);
            g.setFont(new Font("Arial", Font.BOLD, 20));
            String sub = "R: jugar otra vez     Esc: volver al menú";
            g.drawString(sub, ANCHO / 2 - g.getFontMetrics().stringWidth(sub) / 2, ALTO / 2 + 40);
        }
    }

    private void dibujarBarra(Graphics2D g, Peleador p, int x, boolean desdeLaDerecha) {
        int ancho = 300;
        int alto = 24;
        int y = 20;

        g.setColor(Color.DARK_GRAY);
        g.fillRoundRect(x, y, ancho, alto, 10, 10);

        int lleno = (int) (ancho * (p.vida / 100.0));
        if (p.vida > 50) g.setColor(new Color(60, 200, 60));
        else if (p.vida > 25) g.setColor(Color.ORANGE);
        else g.setColor(Color.RED);

        if (desdeLaDerecha) {
            g.fillRoundRect(x + ancho - lleno, y, lleno, alto, 10, 10);
        } else {
            g.fillRoundRect(x, y, lleno, alto, 10, 10);
        }

        g.setColor(Color.BLACK);
        g.setStroke(new BasicStroke(3));
        g.drawRoundRect(x, y, ancho, alto, 10, 10);

        g.setFont(new Font("Arial", Font.BOLD, 14));
        g.drawString(p.nombre, x, y + alto + 18);
    }

    // ---------------------------------------------------------------- teclado

    @Override
    public void keyPressed(KeyEvent e) {
        int k = e.getKeyCode();

        if (pantalla == Pantalla.MENU) {
            manejarMenu(k);
            return;
        }

        teclas.add(k);
        if (k == KeyEvent.VK_ESCAPE) {
            volverAlMenu();
        } else if (k == KeyEvent.VK_R && ganador != null) {
            reiniciarPartida();
        }
    }

    private void manejarMenu(int k) {
        if (k == KeyEvent.VK_UP || k == KeyEvent.VK_DOWN || k == KeyEvent.VK_W || k == KeyEvent.VK_S) {
            opcionMenu = (opcionMenu + 1) % 2;
        } else if (k == KeyEvent.VK_LEFT || k == KeyEvent.VK_A) {
            if (opcionMenu == 1) dificultad = dificultad.anterior();
        } else if (k == KeyEvent.VK_RIGHT || k == KeyEvent.VK_D) {
            if (opcionMenu == 1) dificultad = dificultad.siguiente();
        } else if (k == KeyEvent.VK_ENTER || k == KeyEvent.VK_SPACE) {
            iniciarPartida(opcionMenu == 1);
        }
    }

    @Override
    public void keyReleased(KeyEvent e) {
        teclas.remove(e.getKeyCode());
    }

    @Override
    public void keyTyped(KeyEvent e) { }
}
