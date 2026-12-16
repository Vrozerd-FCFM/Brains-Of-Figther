import java.awt.*;

public class Peleador {
    public static final int ANCHO = 60;
    public static final int ALTO = 120;

    private static final double GRAVEDAD = 0.8;
    private static final double VELOCIDAD = 5;
    private static final double FUERZA_SALTO = -15;

    public final String nombre;
    public final Color color;
    public double x, y, vx, vy;
    public int vida;
    public boolean mirandoDerecha;

    private final double xInicial;
    private final boolean miraDerechaInicial;
    private boolean enSuelo;
    private int ataqueFrames;   // cuenta regresiva del golpe (15 -> 0)
    private int enfriamiento;   // espera entre golpes
    private int aturdido;       // tiempo que queda "mareado" tras recibir un golpe
    private boolean yaGolpeo;   // para que un golpe pegue una sola vez

    public Peleador(String nombre, Color color, double xInicial, boolean mirandoDerecha) {
        this.nombre = nombre;
        this.color = color;
        this.xInicial = xInicial;
        this.miraDerechaInicial = mirandoDerecha;
        reiniciar();
    }

    public void reiniciar() {
        x = xInicial;
        y = 0;
        vx = 0;
        vy = 0;
        vida = 100;
        mirandoDerecha = miraDerechaInicial;
        ataqueFrames = 0;
        enfriamiento = 0;
        aturdido = 0;
        yaGolpeo = false;
        enSuelo = false;
    }

    // dir: -1 izquierda, 0 quieto, 1 derecha
    public void mover(int dir) {
        if (aturdido > 0) return;
        vx = dir * VELOCIDAD;
    }

    public void saltar() {
        if (enSuelo && aturdido == 0) {
            vy = FUERZA_SALTO;
        }
    }

    public void atacar() {
        if (ataqueFrames == 0 && enfriamiento == 0 && aturdido == 0) {
            ataqueFrames = 15;
            enfriamiento = 25;
            yaGolpeo = false;
        }
    }

    public void actualizar(int suelo, int anchoPantalla) {
        x += vx;
        if (aturdido > 0) {
            vx *= 0.9;
            aturdido--;
        }
        vy += GRAVEDAD;
        y += vy;

        if (y + ALTO >= suelo) {
            y = suelo - ALTO;
            vy = 0;
            enSuelo = true;
        } else {
            enSuelo = false;
        }

        if (x < 0) x = 0;
        if (x > anchoPantalla - ANCHO) x = anchoPantalla - ANCHO;

        if (ataqueFrames > 0) ataqueFrames--;
        if (enfriamiento > 0) enfriamiento--;
    }

    public boolean golpeActivo() {
        return ataqueFrames >= 5 && ataqueFrames <= 10 && !yaGolpeo;
    }

    public void marcarGolpe() {
        yaGolpeo = true;
    }

    public Rectangle caja() {
        return new Rectangle((int) x, (int) y, ANCHO, ALTO);
    }

    public Rectangle cajaGolpe() {
        int alcance = 55;
        int gx = mirandoDerecha ? (int) x + ANCHO : (int) x - alcance;
        return new Rectangle(gx, (int) y + 25, alcance, 35);
    }

    public void recibirGolpe(int dano, boolean haciaDerecha) {
        vida = Math.max(0, vida - dano);
        aturdido = 12;
        vx = haciaDerecha ? 8 : -8;
        vy = -5;
    }

    public boolean estaAturdido() {
        return aturdido > 0;
    }

    public boolean estaAtacando() {
        return ataqueFrames > 0;
    }

    public void dibujar(Graphics2D g) {
        int px = (int) x;
        int py = (int) y;

        // cuerpo (parpadea en blanco si recibió un golpe)
        boolean destello = aturdido > 0 && (aturdido / 3) % 2 == 0;
        g.setColor(destello ? Color.WHITE : color);
        g.fillRoundRect(px, py, ANCHO, ALTO, 30, 30);
        g.setColor(Color.BLACK);
        g.setStroke(new BasicStroke(3));
        g.drawRoundRect(px, py, ANCHO, ALTO, 30, 30);

        // ojos (miran hacia donde mira el personaje)
        int ojoY = py + 20;
        int desp = mirandoDerecha ? 4 : -4;
        for (int i = 0; i < 2; i++) {
            int ojoX = px + 12 + i * 24;
            g.setColor(Color.WHITE);
            g.fillOval(ojoX, ojoY, 18, 18);
            g.setColor(Color.BLACK);
            g.fillOval(ojoX + 5 + desp / 2, ojoY + 5, 8, 8);
        }

        // boca: sonrisa normal o "o" si está aturdido
        g.setColor(Color.BLACK);
        if (aturdido > 0) {
            g.drawOval(px + 22, py + 52, 16, 16);
        } else {
            g.drawArc(px + 15, py + 45, 30, 20, 180, 180);
        }

        // puño y efecto de golpe
        if (ataqueFrames > 0) {
            Rectangle puño = cajaGolpe();
            g.setColor(color.darker());
            g.fillOval(puño.x, puño.y, puño.width, puño.height);
            g.setColor(Color.BLACK);
            g.drawOval(puño.x, puño.y, puño.width, puño.height);
            if (ataqueFrames >= 5 && ataqueFrames <= 10) {
                g.setColor(new Color(255, 200, 0));
                g.setFont(new Font("Arial", Font.BOLD, 20));
                int tx = mirandoDerecha ? puño.x + puño.width - 10 : puño.x - 45;
                g.drawString("¡POW!", tx, puño.y - 5);
            }
        }

        // nombre sobre la cabeza
        g.setColor(Color.BLACK);
        g.setFont(new Font("Arial", Font.BOLD, 14));
        int anchoTexto = g.getFontMetrics().stringWidth(nombre);
        g.drawString(nombre, px + ANCHO / 2 - anchoTexto / 2, py - 8);
    }
}
