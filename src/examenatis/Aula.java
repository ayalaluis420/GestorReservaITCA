/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package examenatis;
import java.util.Objects;
/**
 *
 * @author ayala
 */
public class Aula {
    private String codigo;
    private String nombre;
    private TipoAula tipo;
    private int capacidad;

    public Aula(String codigo, String nombre, TipoAula tipo, int capacidad) {
        this.codigo = codigo;
        this.nombre = nombre;
        this.tipo = tipo;
        this.capacidad = capacidad;
    }

    public String getCodigo() { return codigo; }
    public String getNombre() { return nombre; }
    public TipoAula getTipo() { return tipo; }
    public int getCapacidad() { return capacidad; }

    public void setNombre(String nombre) { this.nombre = nombre; }
    public void setTipo(TipoAula tipo) { this.tipo = tipo; }
    public void setCapacidad(int capacidad) { this.capacidad = capacidad; }

    @Override
    public String toString() {
        return codigo + " - " + nombre + " (" + tipo + ") Cap:" + capacidad;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Aula)) return false;
        Aula aula = (Aula) o;
        return Objects.equals(codigo, aula.codigo);
    }

    @Override
    public int hashCode() {
        return Objects.hash(codigo);
    }
}
