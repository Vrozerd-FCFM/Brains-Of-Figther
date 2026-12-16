import java.util.Random;

/**
 * Cerebro del rival controlado por la computadora.
 * Cada cierto tiempo "decide" qué hacer: acercarse, atacar, esquivar o saltar.
 * Mientras más difícil, decide más seguido y con mejores probabilidades.
 */
public class Bot {

    public enum Dificultad {
        //        nombre     cada cuántos cuadros decide, acercarse, atacar, esquivar, saltar
        FACIL("Fácil",       30, 0.55, 0.30, 0.00, 0.01),
        MEDIO("Medio",       15, 0.80, 0.60, 0.30, 0.03),
        DIFICIL("Difícil",    6, 0.95, 0.90, 0.65, 0.05);

        public final String nombre;
        final int intervalo;
        final double pAcercar, pAtacar, pEsquivar, pSaltar;

        Dificultad(String nombre, int intervalo, double pAcercar, double pAtacar,
                   double pEsquivar, double pSaltar) {
            this.nombre = nombre;
            this.intervalo = intervalo;
            this.pAcercar = pAcercar;
            this.pAtacar = pAtacar;
            this.pEsquivar = pEsquivar;
            this.pSaltar = pSaltar;
        }

        public Dificultad siguiente() {
            Dificultad[] v = values();
            return v[(ordinal() + 1) % v.length];
        }

        public Dificultad anterior() {
            Dificultad[] v = values();
            return v[(ordinal() + v.length - 1) % v.length];
        }
    }

    private final Peleador yo;      // el peleador que controla el bot
    private final Peleador rival;   // el jugador humano
    private final Random azar = new Random();
    private Dificultad dificultad = Dificultad.FACIL;
    private int espera = 0;
    private int dir = 0;

    public Bot(Peleador yo, Peleador rival) {
        this.yo = yo;
        this.rival = rival;
    }

    public void setDificultad(Dificultad dificultad) {
        this.dificultad = dificultad;
    }

    public void reiniciar() {
        espera = 0;
        dir = 0;
    }

    /** Se llama una vez por cuadro del juego. */
    public void actuar() {
        espera--;
        if (espera <= 0) {
            espera = dificultad.intervalo;
            decidir();
        }
        yo.mover(dir);
    }

    private void decidir() {
        int haciaRival = rival.x > yo.x ? 1 : -1;
        double hueco = rival.x > yo.x
                ? rival.x - (yo.x + Peleador.ANCHO)
                : yo.x - (rival.x + Peleador.ANCHO);

        dir = 0;
        if (hueco > 45) {
            // lejos: intenta acercarse
            if (azar.nextDouble() < dificultad.pAcercar) {
                dir = haciaRival;
            }
        } else {
            // cerca: esquiva si el rival ataca, o ataca
            if (rival.estaAtacando() && azar.nextDouble() < dificultad.pEsquivar) {
                dir = -haciaRival;
                if (azar.nextBoolean()) yo.saltar();
            } else if (azar.nextDouble() < dificultad.pAtacar) {
                yo.atacar();
            }
        }

        if (azar.nextDouble() < dificultad.pSaltar) {
            yo.saltar();
        }
    }
}
