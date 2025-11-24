package com.famisalud.controller;

import com.famisalud.dao.CitaDao;
import com.famisalud.dao.PacienteDao;
import com.famisalud.dao.MedicoDao;
import com.famisalud.dao.HistorialClinicoDao;
import com.famisalud.model.Cita;
import com.famisalud.model.HistorialClinico;
import com.famisalud.util.Conexion;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.*;
import java.util.*;
import java.util.stream.Collectors;

@WebServlet(urlPatterns = {"/", "/dashboard"})
public class DashboardServlet extends HttpServlet {

    private static final int EARLY_MORNING_HOUR = 6;
    private static final int UPCOMING_MINUTES = 60; // próximas X minutos para notificaciones
    private static final int NOSHOW_GRACE_MINUTES = 15; // si pasó más de X minutos y no vino -> no-show
    private static final int OVERBOOKED_THRESHOLD = 8; // umbral para considerar "saturado" (ajustable)

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try (Connection conn = Conexion.getConnection()) {

            CitaDao citaDao = new CitaDao(conn);
            PacienteDao pacienteDao = new PacienteDao(conn);
            MedicoDao medicoDao = new MedicoDao(conn);
            HistorialClinicoDao historialDao = new HistorialClinicoDao(conn);

            List<Cita> citas = citaDao.listar();
            List<?> pacientes = pacienteDao.listar();
            List<?> medicos = medicoDao.listar();
            List<HistorialClinico> historiales = historialDao.listar();

            LocalDate hoy = LocalDate.now();
            LocalDate ayer = hoy.minusDays(1);
            LocalTime ahora = LocalTime.now();
            LocalDateTime ahoraDT = LocalDateTime.now();
            boolean isEarlyMorning = ahora.getHour() < EARLY_MORNING_HOUR;

            // métricas base
            long citasHoy = citas.stream()
                    .filter(c -> c.getFecha() != null)
                    .filter(c -> {
                        try {
                            LocalDate fc = c.getFecha().toLocalDate();
                            if (fc.equals(hoy)) return true;
                            if (isEarlyMorning && fc.equals(ayer)) return true;
                        } catch (Exception ex) {}
                        return false;
                    })
                    .count();

            int totalPacientes = pacientes.size();

            long medicosEnConsulta = medicos.stream()
                    .filter(m -> {
                        try {
                            Object estado = m.getClass().getMethod("getEstado").invoke(m);
                            return estado != null && "En consulta".equalsIgnoreCase(estado.toString());
                        } catch (Exception ex) {
                            return false;
                        }
                    })
                    .count();

            LocalDate desde30 = hoy.minusDays(30);
            long noShow = citas.stream()
                    .filter(c -> c.getFecha() != null)
                    .filter(c -> {
                        try {
                            LocalDate fc = c.getFecha().toLocalDate();
                            return !fc.isBefore(desde30);
                        } catch (Exception ex) { return false; }
                    })
                    .filter(c -> {
                        String e = c.getEstado() == null ? "" : c.getEstado();
                        return "No-show".equalsIgnoreCase(e) || "Cancelada".equalsIgnoreCase(e);
                    }).count();

            long atendidosHoy = historiales.stream()
                    .filter(h -> h.getFecha() != null)
                    .filter(h -> {
                        try {
                            LocalDate fh = h.getFecha().toLocalDate();
                            if (fh.equals(hoy)) return true;
                            if (isEarlyMorning && fh.equals(ayer)) return true;
                        } catch (Exception ex) {}
                        return false;
                    })
                    .filter(h -> "Completado".equalsIgnoreCase(h.getEstado()))
                    .map(HistorialClinico::getIdPaciente)
                    .distinct()
                    .count();

            // Agenda del día (para mostrar en la tabla)
            List<Cita> agendaHoy = citas.stream()
                    .filter(c -> c.getFecha() != null)
                    .filter(c -> {
                        try {
                            LocalDate fc = c.getFecha().toLocalDate();
                            if (fc.equals(hoy)) return true;
                            if (isEarlyMorning && fc.equals(ayer)) return true;
                        } catch (Exception ex) {}
                        return false;
                    })
                    .sorted(Comparator.comparing(Cita::getHora, Comparator.nullsLast(Comparator.naturalOrder())))
                    .limit(20)
                    .collect(Collectors.toList());

            // =========================
            // ALERTAS: construimos mensajes (Strings) para renderizar directamente
            // =========================
            List<String> overbookedMsgs = new ArrayList<>();
            List<String> overdueMsgs = new ArrayList<>();
            List<String> upcomingMsgs = new ArrayList<>();
            List<String> noshowMsgs = new ArrayList<>();

            // 1) Médicos saturados: contamos citas por médico para hoy
            Map<Integer, Long> citasPorMedicoHoy = citas.stream()
                    .filter(c -> c.getFecha() != null)
                    .filter(c -> {
                        try {
                            LocalDate fc = c.getFecha().toLocalDate();
                            if (fc.equals(hoy)) return true;
                            if (isEarlyMorning && fc.equals(ayer)) return true;
                        } catch (Exception ex) {}
                        return false;
                    })
                    .collect(Collectors.groupingBy(Cita::getIdMedico, Collectors.counting()));

            for (Object mObj : medicos) {
                try {
                    int idMed = (int) mObj.getClass().getMethod("getIdMedico").invoke(mObj);
                    String nombre = (String) mObj.getClass().getMethod("getNombre").invoke(mObj);
                    String apellido = (String) mObj.getClass().getMethod("getApellido").invoke(mObj);
                    long cnt = citasPorMedicoHoy.getOrDefault(idMed, 0L);
                    if (cnt >= OVERBOOKED_THRESHOLD) {
                        overbookedMsgs.add(String.format("Médico %s %s tiene %d citas hoy (saturado).", nombre, apellido, cnt));
                    }
                } catch (Exception ex) { /* ignore */ }
            }

            // 2) Citas vencidas sin atender (fecha anterior a hoy y estado no completado/cancelado)
            for (Cita c : citas) {
                try {
                    if (c.getFecha() == null) continue;
                    LocalDate fc = c.getFecha().toLocalDate();
                    String estado = c.getEstado() == null ? "" : c.getEstado();
                    if (fc.isBefore(hoy) && !"Completada".equalsIgnoreCase(estado) && !"Cancelada".equalsIgnoreCase(estado)) {
                        String msg = String.format("Cita vencida: %s con %s (%s %s). Fecha: %s %s",
                                c.getPacienteNombre() == null ? "Paciente" : c.getPacienteNombre(),
                                c.getMedicoNombre() == null ? "Médico" : c.getMedicoNombre(),
                                c.getIdPaciente(), c.getIdMedico(),
                                c.getFecha(), c.getHora() == null ? "" : c.getHora());
                        overdueMsgs.add(msg);
                    }
                } catch (Exception ex) {}
            }

            // 3) Próximas citas (en los próximos UPCOMING_MINUTES)
            for (Cita c : citas) {
                try {
                    if (c.getFecha() == null || c.getHora() == null) continue;
                    LocalDate fc = c.getFecha().toLocalDate();
                    LocalTime ht = c.getHora().toLocalTime();
                    LocalDateTime citaDT = LocalDateTime.of(fc, ht);
                    if (!citaDT.isBefore(ahoraDT) && citaDT.isBefore(ahoraDT.plusMinutes(UPCOMING_MINUTES))) {
                        long minutesTo = Duration.between(ahoraDT, citaDT).toMinutes();
                        String msg = String.format("En %d min: %s con %s (hora %s).",
                                minutesTo,
                                c.getPacienteNombre() == null ? "Paciente" : c.getPacienteNombre(),
                                c.getMedicoNombre() == null ? "Médico" : c.getMedicoNombre(),
                                c.getHora());
                        upcomingMsgs.add(msg);
                    }
                } catch (Exception ex) {}
            }

            // 4) No-shows recientes: cita hoy, hora ya pasó (más grace) y estado pendiente/confirmada
            for (Cita c : citas) {
                try {
                    if (c.getFecha() == null || c.getHora() == null) continue;
                    LocalDate fc = c.getFecha().toLocalDate();
                    LocalTime ht = c.getHora().toLocalTime();
                    LocalDateTime citaDT = LocalDateTime.of(fc, ht);
                    String estado = c.getEstado() == null ? "" : c.getEstado();
                    if ((fc.equals(hoy) || (isEarlyMorning && fc.equals(ayer)))
                            && citaDT.isBefore(ahoraDT.minusMinutes(NOSHOW_GRACE_MINUTES))
                            && ("Pendiente".equalsIgnoreCase(estado) || "Confirmada".equalsIgnoreCase(estado))) {
                        String msg = String.format("Posible no-show: %s con %s (programada %s).",
                                c.getPacienteNombre() == null ? "Paciente" : c.getPacienteNombre(),
                                c.getMedicoNombre() == null ? "Médico" : c.getMedicoNombre(),
                                c.getHora());
                        noshowMsgs.add(msg);
                    }
                } catch (Exception ex) {}
            }

            // 5) Pacientes nuevos hoy (consulta directa)
            int newPatientsToday = 0;
            try (PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM paciente WHERE DATE(fecha_registro) = ?")) {
                ps.setDate(1, Date.valueOf(hoy));
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) newPatientsToday = rs.getInt(1);
                }
            } catch (Exception ex) { /* ignore */ }

            // Crear mensaje para pacientes nuevos (si hay)
            List<String> newPatientMsgs = new ArrayList<>();
            if (newPatientsToday > 0) {
                newPatientMsgs.add(String.format("Pacientes nuevos hoy: %d", newPatientsToday));
            }

            // Pasar atributos al JSP
            req.setAttribute("citasHoy", citasHoy);
            req.setAttribute("totalPacientes", totalPacientes);
            req.setAttribute("medicosEnConsulta", medicosEnConsulta);
            req.setAttribute("noShow", noShow);
            req.setAttribute("atendidosHoy", atendidosHoy);

            req.setAttribute("listaCitas", citas);
            req.setAttribute("agendaHoy", agendaHoy);

            // Alertas lists (Strings)
            req.setAttribute("alerts_overbooked", overbookedMsgs);
            req.setAttribute("alerts_overdue", overdueMsgs);
            req.setAttribute("alerts_upcoming", upcomingMsgs);
            req.setAttribute("alerts_noshow", noshowMsgs);
            req.setAttribute("alerts_newpatients", newPatientMsgs);

            // Forward al JSP
            req.getRequestDispatcher("/dashboard.jsp").forward(req, resp);

        } catch (Exception e) {
            e.printStackTrace();
            req.setAttribute("error", "No se pudo cargar el dashboard: " + e.getMessage());
            req.getRequestDispatcher("/error.jsp").forward(req, resp);
        }
    }
}
