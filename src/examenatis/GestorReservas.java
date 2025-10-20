/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package examenatis;
import java.io.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.*;
import java.util.stream.Collectors;
/**
 *
 * @author ayala
 */


public class GestorReservas {
    private List<Reserva> reservas = new ArrayList<>();
    private GestorAulas gestorAulas;
    private int contadorId = 1;

    public GestorReservas(GestorAulas gestorAulas) {
        this.gestorAulas = gestorAulas;
    }

    private String generarId() {
        return String.format("R%04d", contadorId++);
    }

    public Reserva registrarReserva(Reserva reserva) throws ReservaInvalidaException {
        // validar propia reserva
        reserva.validar();
        // validar conflicto
        if (hayConflicto(reserva.getAula(), reserva.getFecha(), reserva.getHoraInicio(), reserva.getHoraFin()))
            throw new ReservaInvalidaException("Conflicto de horario con otra reserva activa en la misma aula.");
        reservas.add(reserva);
        return reserva;
    }

    public boolean hayConflicto(Aula aula, LocalDate fecha, LocalTime inicio, LocalTime fin) {
        return reservas.stream()
                .filter(r -> r.getEstado() == EstadoReserva.ACTIVA)
                .filter(r -> r.getAula().equals(aula))
                .filter(r -> r.getFecha().equals(fecha))
                .anyMatch(r -> !(fin.isBefore(r.getHoraInicio()) || inicio.isAfter(r.getHoraFin())));
    }

    public Reserva buscarPorId(String id) {
        return reservas.stream().filter(r -> r.getId().equalsIgnoreCase(id)).findFirst().orElse(null);
    }

    public List<Reserva> listarReservas() {
        return Collections.unmodifiableList(reservas);
    }

    public void cancelarReserva(String id) throws IllegalArgumentException {
        Reserva r = buscarPorId(id);
        if (r == null) throw new IllegalArgumentException("Reserva no encontrada.");
        r.setEstado(EstadoReserva.CANCELADA);
    }

    public void modificarReservaHorarios(String id, LocalDate nuevaFecha, LocalTime nuevoInicio, LocalTime nuevoFin) throws ReservaInvalidaException {
        Reserva r = buscarPorId(id);
        if (r == null) throw new ReservaInvalidaException("Reserva no encontrada.");
        // temporalmente crear copia para validar conflicto
        Aula aula = r.getAula();
        // eliminarla temporalmente de la lista para no conflictar consigo misma
        reservas.remove(r);
        boolean conflicto = hayConflicto(aula, nuevaFecha, nuevoInicio, nuevoFin);
        if (conflicto) {
            reservas.add(r);
            throw new ReservaInvalidaException("El cambio produce conflicto de horario.");
        }
        // aplicar
        r.fecha = nuevaFecha;
        r.horaInicio = nuevoInicio;
        r.horaFin = nuevoFin;
        reservas.add(r);
    }

    public List<Reserva> buscarPorResponsableTexto(String texto) {
        String t = texto.toLowerCase();
        return reservas.stream().filter(r -> r.getResponsable().toLowerCase().contains(t)).collect(Collectors.toList());
    }

    // Reportes
    public List<Map.Entry<String, Double>> top3AulasPorHoras() {
        Map<String, Double> mapa = reservas.stream()
                .filter(r -> r.getEstado() == EstadoReserva.ACTIVA || r.getEstado() == EstadoReserva.HISTORICA)
                .collect(Collectors.groupingBy(r -> r.getAula().getCodigo(), Collectors.summingDouble(Reserva::calcularDuracionHoras)));
        return mapa.entrySet().stream().sorted(Map.Entry.<String, Double>comparingByValue().reversed()).limit(3).collect(Collectors.toList());
    }

    public Map<TipoAula, Long> ocupacionPorTipoAula() {
        return reservas.stream()
                .filter(r -> r.getEstado() == EstadoReserva.ACTIVA)
                .collect(Collectors.groupingBy(r -> r.getAula().getTipo(), Collectors.counting()));
    }

    public Map<String, Long> distribucionPorTipoReserva() {
        return reservas.stream()
                .collect(Collectors.groupingBy(Reserva::getTipoReserva, Collectors.counting()));
    }

    // Persistencia CSV simple
    public void guardarEnArchivo(String ruta) throws IOException {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(ruta))) {
            for (Reserva r : reservas) {
                bw.write(r.toCSV());
                bw.newLine();
            }
        }
    }

    // Cargar desde CSV: necesita que las aulas existan en gestorAulas
    public void cargarDesdeArchivo(String ruta) throws IOException {
        reservas.clear();
        File f = new File(ruta);
        if (!f.exists()) return;
        try (BufferedReader br = new BufferedReader(new FileReader(ruta))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] parts = line.split(";", -1);
                // tipo;id;aulaCodigo;responsable;fecha;inicio;fin;estado;extra
                if (parts.length < 9) continue;
                String tipo = parts[0];
                String id = parts[1];
                Aula aula = gestorAulas.buscarPorCodigo(parts[2]);
                if (aula == null) continue; // aula no encontrada -> saltar
                String responsable = parts[3];
                LocalDate fecha = LocalDate.parse(parts[4]);
                LocalTime inicio = LocalTime.parse(parts[5]);
                LocalTime fin = LocalTime.parse(parts[6]);
                EstadoReserva estado = EstadoReserva.valueOf(parts[7]);
                String extra = parts[8];
                Reserva r = null;
                switch (tipo.toUpperCase()) {
                    case "CLASE":
                        r = new ReservaClase(id, aula, responsable, fecha, inicio, fin, extra);
                        break;
                    case "PRACTICA":
                        r = new ReservaPractica(id, aula, responsable, fecha, inicio, fin, extra);
                        break;
                    case "EVENTO":
                        TipoEvento te = TipoEvento.valueOf(extra);
                        r = new ReservaEvento(id, aula, responsable, fecha, inicio, fin, te);
                        break;
                }
                if (r != null) {
                    r.setEstado(estado);
                    reservas.add(r);
                    // mantener contadorId por encima del id cargado
                    try {
                        int numeric = Integer.parseInt(id.replaceAll("[^0-9]",""));
                        if (numeric >= contadorId) contadorId = numeric + 1;
                    } catch (NumberFormatException e) { }
                }
            }
        }
    }

    // helper para crear reservas a partir de parámetros (genera id)
    public Reserva crearReservaClase(Aula aula, String responsable, LocalDate fecha, LocalTime i, LocalTime f, String asignatura) {
        return new ReservaClase(generarId(), aula, responsable, fecha, i, f, asignatura);
    }

    public Reserva crearReservaPractica(Aula aula, String responsable, LocalDate fecha, LocalTime i, LocalTime f, String equipo) {
        return new ReservaPractica(generarId(), aula, responsable, fecha, i, f, equipo);
    }

    public Reserva crearReservaEvento(Aula aula, String responsable, LocalDate fecha, LocalTime i, LocalTime f, TipoEvento tipoEvento) {
        return new ReservaEvento(generarId(), aula, responsable, fecha, i, f, tipoEvento);
    }
}