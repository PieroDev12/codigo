package com.codigo.cowork.controller;

import com.codigo.cowork.dto.ReservaRequestDTO;
import com.codigo.cowork.dto.ReservaResponseDTO;
import com.codigo.cowork.service.ReservaService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.time.LocalTime;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ReservaController.class)
class ReservaControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private ReservaService reservaService;

    @Test
    void createReserva_ShouldReturn201() throws Exception {
        LocalDate fecha = LocalDate.of(2026, 6, 10);
        LocalTime horaInicio = LocalTime.of(9, 0);
        LocalTime horaFin = LocalTime.of(10, 30);

        ReservaRequestDTO request = new ReservaRequestDTO(5L, "María López", "maria@cowork.pe", fecha, horaInicio, horaFin, "secret123");
        ReservaResponseDTO response = new ReservaResponseDTO(1L, 5L, "María López", "maria@cowork.pe", fecha, horaInicio, horaFin, "PENDIENTE");

        when(reservaService.createReserva(any())).thenReturn(response);

        mockMvc.perform(post("/api/reservas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.salaId").value(5))
                .andExpect(jsonPath("$.responsable").value("María López"))
                .andExpect(jsonPath("$.email").value("maria@cowork.pe"))
                .andExpect(jsonPath("$.fecha").value("2026-06-10"))
                .andExpect(jsonPath("$.horaInicio").value("09:00"))
                .andExpect(jsonPath("$.horaFin").value("10:30"))
                .andExpect(jsonPath("$.estado").value("PENDIENTE"))
                .andExpect(jsonPath("$.passwordInterno").doesNotExist());
    }

    @Test
    void getReservaById_ShouldReturnReserva() throws Exception {
        LocalDate fecha = LocalDate.of(2026, 6, 10);
        LocalTime horaInicio = LocalTime.of(9, 0);
        LocalTime horaFin = LocalTime.of(10, 30);
        ReservaResponseDTO response = new ReservaResponseDTO(1L, 5L, "María López", "maria@cowork.pe", fecha, horaInicio, horaFin, "CONFIRMADA");

        when(reservaService.getReservaById(1L)).thenReturn(response);

        mockMvc.perform(get("/api/reservas/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.salaId").value(5))
                .andExpect(jsonPath("$.fecha").value("2026-06-10"))
                .andExpect(jsonPath("$.horaInicio").value("09:00"))
                .andExpect(jsonPath("$.horaFin").value("10:30"))
                .andExpect(jsonPath("$.estado").value("CONFIRMADA"));
    }

    @Test
    void updateEstado_ShouldReturnUpdatedReserva() throws Exception {
        LocalDate fecha = LocalDate.of(2026, 6, 10);
        LocalTime horaInicio = LocalTime.of(9, 0);
        LocalTime horaFin = LocalTime.of(10, 30);
        ReservaResponseDTO response = new ReservaResponseDTO(1L, 5L, "María López", "maria@cowork.pe", fecha, horaInicio, horaFin, "CONFIRMADA");

        when(reservaService.updateEstado(1L, "CONFIRMADA")).thenReturn(response);

        mockMvc.perform(put("/api/reservas/1/estado")
                        .param("nuevoEstado", "CONFIRMADA"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.estado").value("CONFIRMADA"));
    }

    @Test
    void uploadComprobante_ShouldReturnFileNameAndSize() throws Exception {
        LocalDate fecha = LocalDate.of(2026, 6, 10);
        LocalTime horaInicio = LocalTime.of(9, 0);
        LocalTime horaFin = LocalTime.of(10, 30);
        ReservaResponseDTO mockReserva = new ReservaResponseDTO(1L, 5L, "María López", "maria@cowork.pe", fecha, horaInicio, horaFin, "CONFIRMADA");

        when(reservaService.getReservaById(1L)).thenReturn(mockReserva);

        MockMultipartFile file = new MockMultipartFile("file", "comprobante.pdf", MediaType.APPLICATION_PDF_VALUE, "fake-pdf-content".getBytes());

        mockMvc.perform(multipart("/api/reservas/1/comprobante")
                        .file(file)
                        .header("X-Cliente-Id", "CLI-999"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value("comprobante.pdf"))
                .andExpect(jsonPath("$.tamano").value(16));
    }
}
