package Simulacion;

public class ColaTaller {

    private int cochesPendientes;

    public ColaTaller(int cochesIniciales) {
        this.cochesPendientes = cochesIniciales;
    }

    public int tomarSiguienteCoche() {
        int cocheAsignado = -1;

        synchronized (this) {
            if (this.cochesPendientes > 0) {
                cocheAsignado = this.cochesPendientes;
                this.cochesPendientes = this.cochesPendientes - 1;
            }
        }

        return cocheAsignado;
    }
}