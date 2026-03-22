import java.util.Random;
import javax.swing.JPanel;

public class Jugador {

    private final int TOTAL_CARTAS = 10;
    private final int MARGEN_SUPERIOR = 10;
    private final int MARGEN_IZQUIERDA = 10;
    private final int DISTANCIA = 40;

    private Carta[] cartas = new Carta[TOTAL_CARTAS];
    private Random r = new Random();


    public void repartir() {
        for (int i = 0; i < cartas.length; i++) {
            cartas[i] = new Carta(r);
        }
    }

    public void mostrar(JPanel pnl) {
        pnl.removeAll();
        int posicion = MARGEN_IZQUIERDA + DISTANCIA * (TOTAL_CARTAS - 1);

        for (int i = 0; i < cartas.length; i++) {
            cartas[i].mostrar(pnl, posicion, MARGEN_SUPERIOR);
            posicion -= DISTANCIA;
        }

        pnl.repaint();
    }


    public String getGrupos() {

        int[] contadores = contarCartas();

        String resultado = "";

        resultado += obtenerParesTernas(contadores);
        resultado += buscarEscaleras();

        if (resultado.equals("")) {
            return "No se encontraron grupos";
        }

        return "Se encontraron los siguientes grupos:\n" + resultado;
    }


    private int[] contarCartas() {

        int[] contadores = new int[NombreCarta.values().length];

        for (int i = 0; i < cartas.length; i++) {
            int indice = cartas[i].getNombre().ordinal();
            contadores[indice]++;
        }

        return contadores;
    }


    private String obtenerParesTernas(int[] contadores) {

        String resultado = "";

        for (int i = 0; i < contadores.length; i++) {

            int cantidad = contadores[i];

            if (cantidad >= 2) {

                String tipo = "";

                if (cantidad == 2) {
                    tipo = "PAR";
                } else if (cantidad == 3) {
                    tipo = "TERNA";
                } else if (cantidad == 4) {
                    tipo = "CUARTA";
                }

                resultado += tipo + " de " + NombreCarta.values()[i] + "\n";
            }
        }

        return resultado;
    }


    private String buscarEscaleras() {

        String resultado = "";

        for (Pinta pinta : Pinta.values()) {

            int[] valores = new int[TOTAL_CARTAS];
            int tamaño = 0;

            for (int i = 0; i < cartas.length; i++) {
                if (cartas[i].getPinta() == pinta) {

                    int valor = cartas[i].getNombre().ordinal();

                    boolean existe = false;
                    for (int j = 0; j < tamaño; j++) {
                        if (valores[j] == valor) {
                            existe = true;
                        }
                    }

                    if (!existe) {
                        valores[tamaño] = valor;
                        tamaño++;
                    }
                }
            }

            for (int i = 0; i < tamaño - 1; i++) {
                for (int j = 0; j < tamaño - i - 1; j++) {
                    if (valores[j] > valores[j + 1]) {
                        int aux = valores[j];
                        valores[j] = valores[j + 1];
                        valores[j + 1] = aux;
                    }
                }
            }

            int contador = 1;
            int inicio = 0;

            for (int i = 0; i < tamaño - 1; i++) {

                if (valores[i + 1] == valores[i] + 1) {
                    contador++;
                } else {

                    if (contador >= 2) {
                        resultado += construirEscalera(valores, inicio, contador, pinta);
                    }

                    contador = 1;
                    inicio = i + 1;
                }
            }

            if (contador >= 2) {
                resultado += construirEscalera(valores, inicio, contador, pinta);
            }
        }

        return resultado;
    }


    private String construirEscalera(int[] valores, int inicio, int tamaño, Pinta pinta) {

        String tipo = "";

        if (tamaño == 2) {
            tipo = "PAR";
        } else if (tamaño == 3) {
            tipo = "TERNA";
        } else if (tamaño == 4) {
            tipo = "CUARTA";
        } else {
            tipo = tamaño + " CARTAS";
        }

        String texto = tipo + " en escalera: ";

        for (int i = 0; i < tamaño; i++) {
            texto += NombreCarta.values()[valores[inicio + i]];

            if (i < tamaño - 1) {
                texto += " - ";
            }
        }

        texto += " de " + pinta + "\n";

        return texto;
    }


    public int calcularPuntaje() {

        int[] contadores = contarCartas();
        int puntaje = 0;

        for (int i = 0; i < cartas.length; i++) {

            int indice = cartas[i].getNombre().ordinal();

            if (contadores[indice] >= 2) {
                continue;
            }

            NombreCarta nombre = cartas[i].getNombre();

            if (nombre == NombreCarta.AS ||
                nombre == NombreCarta.JACK ||
                nombre == NombreCarta.QUEEN ||
                nombre == NombreCarta.KING) {

                puntaje += 10;

            } else {
                puntaje += nombre.ordinal() + 1;
            }
        }

        return puntaje;
    }
}