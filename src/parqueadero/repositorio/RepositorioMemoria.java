package parqueadero.repositorio;

import java.util.ArrayList;
import java.util.List;

import parqueadero.modelo.Registro;
import parqueadero.modelo.TipoVehiculo;

public class RepositorioMemoria {

    private List<Registro> registros = new ArrayList<>();

    public void guardar(Registro registro) {
        registros.add(registro);
    }

    public Registro buscarActivo(String identificador) {
        for (Registro r : registros) {
            if (r.getIdentificador().equals(identificador) && r.isActivo()) {
                return r;
            }
        }
        return null;
    }

    public int contarActivosPorTipo(TipoVehiculo tipo) {
        int cantidad = 0;
        for (Registro r : registros) {
            if (r.getTipo().equals(tipo) && r.isActivo()) {
                cantidad++;
            }
        }
        return cantidad;
    }

    public List<Registro> listar() {
        return registros;
    }
}
