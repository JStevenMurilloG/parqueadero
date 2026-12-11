package parqueadero.repositorio;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import parqueadero.modelo.Registro;
import parqueadero.modelo.TipoVehiculo;

public class RepositorioMemoria implements RepositorioRegistros {

    private final List<Registro> registros = new ArrayList<>();

    @Override
    public void guardar(Registro registro) {
        registros.add(registro);
    }

    @Override
    public Optional<Registro> buscarActivo(String identificador) {
        for (Registro r : registros) {
            if (r.getIdentificador().equals(identificador) && r.isActivo()) {
                return Optional.of(r);
            }
        }
        return Optional.empty();
    }

    @Override
    public int contarActivosPorTipo(TipoVehiculo tipo) {
        int cantidad = 0;
        for (Registro r : registros) {
            if (r.getTipo().equals(tipo) && r.isActivo()) {
                cantidad++;
            }
        }
        return cantidad;
    }

    @Override
    public List<Registro> listar() {
        return Collections.unmodifiableList(registros);
    }
}
