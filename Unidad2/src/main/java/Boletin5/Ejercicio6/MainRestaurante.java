package Boletin5.Ejercicio6;

public class MainRestaurante {

    public static void main(String[] args) {
        MainRestaurante aplicacion = new MainRestaurante();
        aplicacion.ejecutar();
    }

    private int numComensales;
    private int menusObjetivo;

    public MainRestaurante() {
        this.numComensales = 3;
        this.menusObjetivo = 2;
    }


    public void ejecutar() {
        Restaurante restaurante = new Restaurante();
        Cocinero cocinero = new Cocinero(restaurante, menusObjetivo, "Cocinero");

        Comensal[] comensales = new Comensal[numComensales];
        int i = 0;
        while (i < numComensales) {
            int idComensal = i + 1;
            comensales[i] = new Comensal(restaurante, idComensal, "Comensal-" + idComensal);
            i = i + 1;
        }

        cocinero.start();
        int j = 0;
        while (j < numComensales) {
            comensales[j].start();
            j = j + 1;
        }
    }
}