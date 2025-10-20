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
public class ReservaPractica extends Reserva {
    private String equipoNecesario;

    public ReservaPractica(String id, Aula aula, String responsable, LocalDate fecha, LocalTime inicio, LocalTime fin, String equipoNecesario) {
        super(id, aula, responsable, fecha, inicio, fin);
        this.equipoNecesario = equipoNecesario;
    }

    public String getEquipoNecesario() { return equipoNecesario; }

    @Override
    public boolean validar() throws ReservaInvalidaException {
        if (!horaFin.isAfter(horaInicio)) throw new ReservaInvalidaException("Hora fin debe ser posterior a inicio.");
        // Prácticas no permitidas en auditorios (ejemplo de regla)
        if (aula.getTipo() == TipoAula.AUDITORIO)
            throw new ReservaInvalidaException("No se permiten prácticas en AUDITORIO.");
        return true;
    }

    @Override
    public String getTipoReserva() { return "PRACTICA"; }

    @Override
    protected String datosExtraCSV() {
        return equipoNecesario.replace(";", ",");
    }

    @Override
    public String toString() {
        return super.toString() + " | Equipo:" + equipoNecesario;
    }
}
