/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package examenatis;
import java.util.*;
import java.util.stream.Collectors;
/**
 *
 * @author ayala
 */

public class GestorAulas {
    private List<Aula> aulas = new ArrayList<>();

    public void registrarAula(Aula aula) throws IllegalArgumentException {
        if (buscarPorCodigo(aula.getCodigo()) != null)
            throw new IllegalArgumentException("Ya existe un aula con el código " + aula.getCodigo());
        aulas.add(aula);
    }

    public List<Aula> listarAulas() {
        return Collections.unmodifiableList(aulas);
    }

    public Aula buscarPorCodigo(String codigo) {
        return aulas.stream().filter(a -> a.getCodigo().equalsIgnoreCase(codigo)).findFirst().orElse(null);
    }

    public void modificarAula(String codigo, String nuevoNombre, TipoAula nuevoTipo, int nuevaCapacidad) throws IllegalArgumentException {
        Aula a = buscarPorCodigo(codigo);
        if (a == null) throw new IllegalArgumentException("Aula no encontrada: " + codigo);
        a.setNombre(nuevoNombre);
        a.setTipo(nuevoTipo);
        a.setCapacidad(nuevaCapacidad);
    }

    public List<Aula> filtrarPorTexto(String texto) {
        String t = texto.toLowerCase();
        return aulas.stream().filter(a -> a.getCodigo().toLowerCase().contains(t) || a.getNombre().toLowerCase().contains(t)).collect(Collectors.toList());
    }
}
