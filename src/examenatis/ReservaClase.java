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
public class ReservaClase extends Reserva{
    private String asignatura;

    public ReservaClase(String id, Aula aula, String responsable, LocalDate fecha, LocalTime inicio, LocalTime fin, String asignatura) {
        super(id, aula, responsable, fecha, inicio, fin);
        this.asignatura = asignatura;
    }

    public String getAsignatura() { return asignatura; }
    public void setAsignatura(String asignatura) { this.asignatura = asignatura; }

    @Override
    public boolean validar() throws ReservaInvalidaException {
        if (!horaFin.isAfter(horaInicio)) throw new ReservaInvalidaException("Hora fin debe ser posterior a inicio.");
        // ejemplo: clases no pueden empezar antes de 06:00 ni terminar después de 22:00
        if (horaInicio.isBefore(LocalTime.of(6,0)) || horaFin.isAfter(LocalTime.of(22,0)))
            throw new ReservaInvalidaException("Horario fuera de rango permitido (06:00-22:00).");
        return true;
    }

    @Override
    public String getTipoReserva() { return "CLASE"; }

    @Override
    protected String datosExtraCSV() {
        return asignatura.replace(";", ",");
    }

    @Override
    public String toString() {
        return super.toString() + " | Asignatura:" + asignatura;
    }
}
