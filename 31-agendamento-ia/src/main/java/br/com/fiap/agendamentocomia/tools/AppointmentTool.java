package br.com.fiap.agendamentocomia.tools;

import br.com.fiap.agendamentocomia.model.Appointment;
import br.com.fiap.agendamentocomia.model.AppointmentStatus;
import br.com.fiap.agendamentocomia.service.AppointmentService;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

@Component
public class AppointmentTool {

    private final AppointmentService appointmentService;

    public AppointmentTool(AppointmentService appointmentService) {
        this.appointmentService = appointmentService;
    }

    @Tool(description = "Realiza o agendamento de um serviço")
    public Appointment scheduleAppointment(
            @ToolParam(description = "Nome do cliente") String clientName,
            @ToolParam(description = "Nome do serviço desejado") String service,
            @ToolParam(description = "Data do agendamento no formato DD/MM/AAAA (sempre no ano corrente)") String appointmentDate,
            @ToolParam(description = "Hora do agendamento no formato HH:mm") String appointmentTime
    ) {
        String normalizedDate = normalizeYear(appointmentDate);
        Appointment appointment = new Appointment(null, clientName, service, normalizedDate, appointmentTime, AppointmentStatus.SCHEDULED);
        return appointmentService.createAppointment(appointment);
    }

    @Tool(description = "Conclui um agendamento existente marcando como realizado/concluído pelo ID")
    public Appointment completeAppointment(
            @ToolParam(description = "ID do agendamento a ser marcado como concluído") Long appointmentId
    ) {
        return appointmentService.completeAppointment(appointmentId);
    }

    @Tool(description = "Cancela um agendamento existente pelo ID")
    public Appointment cancelAppointment(
            @ToolParam(description = "ID do agendamento a ser cancelado") Long appointmentId
    ) {
        return appointmentService.cancelAppointment(appointmentId);
    }

    @Tool(description = "Re-agenda um serviço alterando data e/ou hora a partir do ID")
    public Appointment rescheduleAppointment(
            @ToolParam(description = "ID do agendamento existente") Long appointmentId,
            @ToolParam(description = "Nova data no formato DD/MM/AAAA (sempre no ano corrente)") String newDate,
            @ToolParam(description = "Nova hora no formato HH:mm") String newTime
    ) {
        String normalizedDate = normalizeYear(newDate);
        return appointmentService.rescheduleAppointment(appointmentId, normalizedDate, newTime);
    }

    @Tool(description = "Lista todos os agendamentos cadastrados")
    public List<Appointment> listAppointments() {
        return appointmentService.getAppointments();
    }

    private String normalizeYear(String dateStr) {
        if (dateStr == null || dateStr.isBlank()) {
            return dateStr;
        }
        try {
            int currentYear = LocalDate.now().getYear();
            String[] parts = dateStr.trim().split("/");
            if (parts.length == 3) {
                int year = Integer.parseInt(parts[2].trim());
                if (year < currentYear) {
                    return String.format("%s/%s/%d", parts[0].trim(), parts[1].trim(), currentYear);
                }
            }
        } catch (Exception ignored) {
        }
        return dateStr;
    }
}
