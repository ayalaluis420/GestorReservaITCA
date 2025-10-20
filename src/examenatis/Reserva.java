/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package examenatis;
import java.time.*;
import java.time.format.DateTimeFormatter;
/**
 *
 * @author ayala
 */
public abstract class Reserva implements Validable {
    protected String id;
    protected Aula aula;
    protected String responsable;
    protected LocalDate fecha;
    protected LocalTime horaInicio;
    protected LocalTime horaFin;
    protected EstadoReserva estado;
    
    protected static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ISO_LOCAL_DATE;
    protected static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ISO_LOCAL_TIME;
    
    public Reserva(String id, Aula aula, String responsable, LocalDate fecha, LocalTime inicio, LocalTime fin){
        this.id = id;
        this.aula = aula;
        this.responsable = responsable;
        this.fecha = fecha;
        this.horaInicio = inicio;
        this.horaFin = fin;
        this.estado = EstadoReserva.ACTIVA;
    }
    
    public String getId() { return id; }
    public Aula getAula() { return aula; }
    public String getResponsable() { return responsable; }
    public LocalDate getFecha() { return fecha; }
    public LocalTime getHoraInicio() { return horaInicio; }
    public LocalTime getHoraFin() { return horaFin; }
    public EstadoReserva getEstado() { return estado; }
    public void setEstado(EstadoReserva estado) { this.estado = estado; }

    public double calcularDuracionHoras() {
        long minutes = java.time.Duration.between(horaInicio, horaFin).toMinutes();
        return minutes / 60.0;
    }
    
    public abstract String getTipoReserva();
    
    public String toCSV() {
        // tipo;id;aulaCodigo;responsable;fecha;inicio;fin;estado;extra
        return String.join(";",
                getTipoReserva(),
                id,
                aula.getCodigo(),
                responsable.replace(";", ","),
                fecha.format(DATE_FORMAT),
                horaInicio.toString(),
                horaFin.toString(),
                estado.name(),
                datosExtraCSV()
        );
    }
    // cada subclase añade su campo extra o vacío
    protected abstract String datosExtraCSV();

    @Override
    public String toString() {
        return String.format("[%s] %s | Aula:%s | %s %s-%s | Estado:%s | %s",
                id, getTipoReserva(), aula.getCodigo(),
                fecha, horaInicio, horaFin, estado, responsable);
    }
}
