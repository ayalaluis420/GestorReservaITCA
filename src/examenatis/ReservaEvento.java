/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package examenatis;
import java.time.LocalDate;
import java.time.LocalTime;
/**
 *
 * @author ayala
 */
public class ReservaEvento extends Reserva {
    private TipoEvento tipoEvento;

    public ReservaEvento(String id, Aula aula, String responsable, LocalDate fecha, LocalTime inicio, LocalTime fin, TipoEvento tipoEvento) {
        super(id, aula, responsable, fecha, inicio, fin);
        this.tipoEvento = tipoEvento;
    }

    public TipoEvento getTipoEvento() { return tipoEvento; }

    @Override
    public boolean validar() throws ReservaInvalidaException {
        if (!horaFin.isAfter(horaInicio)) throw new ReservaInvalidaException("Hora fin debe ser posterior a inicio.");
        // Ejemplo: conferencias sólo en auditorios o teóricas
        if (tipoEvento == TipoEvento.CONFERENCIA && aula.getTipo() == TipoAula.LABORATORIO)
            throw new ReservaInvalidaException("Conferencias no permitidas en LABORATORIO.");
        return true;
    }

    @Override
    public String getTipoReserva() { return "EVENTO"; }

    @Override
    protected String datosExtraCSV() {
        return tipoEvento.name();
    }

    @Override
    public String toString() {
        return super.toString() + " | TipoEvento:" + tipoEvento;
    }
}
