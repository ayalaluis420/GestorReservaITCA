/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package examenatis;

/**
 *
 * @author ayala
 */
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class Main {
    private static final String RUTA_AULAS = "aulas.txt"; // (opcionales para persistir)
    private static final String RUTA_RESERVAS = "reservas.txt";

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        GestorAulas gestorAulas = new GestorAulas();
        GestorReservas gestorReservas = new GestorReservas(gestorAulas);

        // cargar datos básicos (si hay archivos)
        try {
            // carga de aulas: si deseas persistir aulas, implementa similar a reservas
            gestorReservas.cargarDesdeArchivo(RUTA_RESERVAS);
        } catch (IOException e) {
            System.out.println("No se pudo cargar archivo de reservas: " + e.getMessage());
        }

        boolean salir = false;
        while (!salir) {
            System.out.println("\n--- Gestor de Reservas de Aulas ---");
            System.out.println("1. Gestionar Aulas");
            System.out.println("2. Gestionar Reservas");
            System.out.println("3. Reportes");
            System.out.println("4. Guardar datos");
            System.out.println("5. Salir");
            System.out.print("Selecciona opción: ");
            String opt = sc.nextLine().trim();
            switch (opt) {
                case "1": menuAulas(sc, gestorAulas); break;
                case "2": menuReservas(sc, gestorAulas, gestorReservas); break;
                case "3": menuReportes(sc, gestorReservas); break;
                case "4":
                    try {
                        gestorReservas.guardarEnArchivo(RUTA_RESERVAS);
                        System.out.println("Reservas guardadas en " + RUTA_RESERVAS);
                    } catch (IOException e) {
                        System.out.println("Error al guardar: " + e.getMessage());
                    }
                    break;
                case "5": salir = true; break;
                default: System.out.println("Opción inválida.");
            }
        }
        sc.close();
        System.out.println("Adiós.");
    }

    // --- Menú Aulas ---
    private static void menuAulas(Scanner sc, GestorAulas gestor) {
        boolean back = false;
        while (!back) {
            System.out.println("\n-- Gestión de Aulas --");
            System.out.println("1. Registrar aula");
            System.out.println("2. Listar aulas");
            System.out.println("3. Modificar aula");
            System.out.println("4. Buscar aula por texto");
            System.out.println("5. Volver");
            System.out.print("Opción: ");
            String o = sc.nextLine().trim();
            try {
                switch (o) {
                    case "1":
                        System.out.print("Código: "); String codigo = sc.nextLine().trim();
                        System.out.print("Nombre: "); String nombre = sc.nextLine().trim();
                        System.out.print("Tipo (TEORICA, LABORATORIO, AUDITORIO): "); TipoAula tipo = TipoAula.valueOf(sc.nextLine().trim().toUpperCase());
                        System.out.print("Capacidad: "); int cap = Integer.parseInt(sc.nextLine().trim());
                        gestor.registrarAula(new Aula(codigo, nombre, tipo, cap));
                        System.out.println("Aula registrada.");
                        break;
                    case "2":
                        List<Aula> list = gestor.listarAulas();
                        if (list.isEmpty()) System.out.println("No hay aulas registradas.");
                        else list.forEach(System.out::println);
                        break;
                    case "3":
                        System.out.print("Código aula a modificar: "); String cod = sc.nextLine().trim();
                        Aula a = gestor.buscarPorCodigo(cod);
                        if (a == null) { System.out.println("Aula no encontrada."); break; }
                        System.out.print("Nuevo nombre: "); String nNombre = sc.nextLine().trim();
                        System.out.print("Nuevo tipo (TEORICA, LABORATORIO, AUDITORIO): "); TipoAula nTipo = TipoAula.valueOf(sc.nextLine().trim().toUpperCase());
                        System.out.print("Nueva capacidad: "); int nCap = Integer.parseInt(sc.nextLine().trim());
                        gestor.modificarAula(cod, nNombre, nTipo, nCap);
                        System.out.println("Aula modificada.");
                        break;
                    case "4":
                        System.out.print("Texto de búsqueda: "); String txt = sc.nextLine().trim();
                        List<Aula> res = gestor.filtrarPorTexto(txt);
                        res.forEach(System.out::println);
                        break;
                    case "5": back = true; break;
                    default: System.out.println("Opción inválida.");
                }
            } catch (Exception ex) {
                System.out.println("Error: " + ex.getMessage());
            }
        }
    }

    // --- Menú Reservas ---
    private static void menuReservas(Scanner sc, GestorAulas gestorAulas, GestorReservas gestorReservas) {
        boolean back = false;
        while (!back) {
            System.out.println("\n-- Gestión de Reservas --");
            System.out.println("1. Registrar reserva");
            System.out.println("2. Listar reservas");
            System.out.println("3. Buscar por ID");
            System.out.println("4. Buscar por responsable (texto)");
            System.out.println("5. Modificar horarios");
            System.out.println("6. Cancelar reserva");
            System.out.println("7. Volver");
            System.out.print("Opción: ");
            String o = sc.nextLine().trim();
            try {
                switch (o) {
                    case "1":
                        // seleccionar aula
                        System.out.print("Código aula: "); String codigo = sc.nextLine().trim();
                        Aula aula = gestorAulas.buscarPorCodigo(codigo);
                        if (aula == null) { System.out.println("Aula no encontrada."); break; }
                        System.out.print("Responsable: "); String responsable = sc.nextLine().trim();
                        System.out.print("Fecha (YYYY-MM-DD): "); LocalDate fecha = LocalDate.parse(sc.nextLine().trim());
                        System.out.print("Hora inicio (HH:MM): "); LocalTime inicio = LocalTime.parse(sc.nextLine().trim());
                        System.out.print("Hora fin (HH:MM): "); LocalTime fin = LocalTime.parse(sc.nextLine().trim());
                        System.out.print("Tipo reserva (CLASE, PRACTICA, EVENTO): "); String tipo = sc.nextLine().trim().toUpperCase();
                        Reserva nueva = null;
                        switch (tipo) {
                            case "CLASE":
                                System.out.print("Asignatura: "); String asignatura = sc.nextLine().trim();
                                nueva = gestorReservas.crearReservaClase(aula, responsable, fecha, inicio, fin, asignatura);
                                break;
                            case "PRACTICA":
                                System.out.print("Equipo necesario: "); String equipo = sc.nextLine().trim();
                                nueva = gestorReservas.crearReservaPractica(aula, responsable, fecha, inicio, fin, equipo);
                                break;
                            case "EVENTO":
                                System.out.print("Tipo evento (CONFERENCIA, TALLER, REUNION): "); TipoEvento te = TipoEvento.valueOf(sc.nextLine().trim().toUpperCase());
                                nueva = gestorReservas.crearReservaEvento(aula, responsable, fecha, inicio, fin, te);
                                break;
                            default:
                                System.out.println("Tipo inválido."); continue;
                        }
                        gestorReservas.registrarReserva(nueva);
                        System.out.println("Reserva registrada: " + nueva.getId());
                        break;
                    case "2":
                        List<Reserva> lista = gestorReservas.listarReservas();
                        if (lista.isEmpty()) System.out.println("No hay reservas.");
                        else lista.forEach(System.out::println);
                        break;
                    case "3":
                        System.out.print("ID: "); String id = sc.nextLine().trim();
                        Reserva r = gestorReservas.buscarPorId(id);
                        if (r == null) System.out.println("No encontrada.");
                        else System.out.println(r);
                        break;
                    case "4":
                        System.out.print("Texto responsable: "); String txt = sc.nextLine().trim();
                        gestorReservas.buscarPorResponsableTexto(txt).forEach(System.out::println);
                        break;
                    case "5":
                        System.out.print("ID reserva a modificar: "); String idm = sc.nextLine().trim();
                        System.out.print("Nueva fecha (YYYY-MM-DD): "); LocalDate nf = LocalDate.parse(sc.nextLine().trim());
                        System.out.print("Nuevo inicio (HH:MM): "); LocalTime ni = LocalTime.parse(sc.nextLine().trim());
                        System.out.print("Nuevo fin (HH:MM): "); LocalTime nf2 = LocalTime.parse(sc.nextLine().trim());
                        gestorReservas.modificarReservaHorarios(idm, nf, ni, nf2);
                        System.out.println("Reserva modificada.");
                        break;
                    case "6":
                        System.out.print("ID a cancelar: "); String idc = sc.nextLine().trim();
                        gestorReservas.cancelarReserva(idc);
                        System.out.println("Reserva cancelada.");
                        break;
                    case "7": back = true; break;
                    default: System.out.println("Opción inválida.");
                }
            } catch (Exception ex) {
                System.out.println("Error: " + ex.getMessage());
            }
        }
    }

    // --- Menú Reportes ---
    private static void menuReportes(Scanner sc, GestorReservas gestor) {
        boolean back = false;
        while (!back) {
            System.out.println("\n-- Reportes --");
            System.out.println("1. Top 3 aulas por horas reservadas");
            System.out.println("2. Ocupación por tipo de aula (conteo reservas activas)");
            System.out.println("3. Distribución por tipo de reserva");
            System.out.println("4. Volver");
            System.out.print("Opción: ");
            String o = sc.nextLine().trim();
            switch (o) {
                case "1":
                    List<Map.Entry<String, Double>> top = gestor.top3AulasPorHoras();
                    if (top.isEmpty()) System.out.println("Sin datos.");
                    else top.forEach(e -> System.out.printf("Aula %s -> %.2f horas\n", e.getKey(), e.getValue()));
                    break;
                case "2":
                    Map<TipoAula, Long> occ = gestor.ocupacionPorTipoAula();
                    occ.forEach((k,v) -> System.out.println(k + " : " + v + " reservas activas"));
                    break;
                case "3":
                    Map<String, Long> dist = gestor.distribucionPorTipoReserva();
                    dist.forEach((k,v) -> System.out.println(k + " : " + v));
                    break;
                case "4": back = true; break;
                default: System.out.println("Opción inválida.");
            }
        }
    }
}

