package com.codigo.cowork.controller;

import com.codigo.cowork.dto.SalaRequestDTO;
import com.codigo.cowork.dto.SalaResponseDTO;
import com.codigo.cowork.service.SalaService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(SalaController.class)
class SalaControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private SalaService salaService;

    @Test
    void createSala_ShouldReturn201() throws Exception {
        SalaRequestDTO request = new SalaRequestDTO("SALA-B2", "Sala Pacífico", 8, "Piso 5", null);
        SalaResponseDTO response = new SalaResponseDTO(1L, "SALA-B2", "Sala Pacífico", 8, "Piso 5", true, "SALA-B2 - Sala Pacífico (cap. 8)");

        when(salaService.createSala(any())).thenReturn(response);

        mockMvc.perform(post("/api/salas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.codigo").value("SALA-B2"))
                .andExpect(jsonPath("$.nombre").value("Sala Pacífico"))
                .andExpect(jsonPath("$.capacidad").value(8))
                .andExpect(jsonPath("$.ubicacion").value("Piso 5"))
                .andExpect(jsonPath("$.activa").value(true))
                .andExpect(jsonPath("$.descripcionCorta").value("SALA-B2 - Sala Pacífico (cap. 8)"));
    }

    @Test
    void getSalaById_ShouldReturnSala() throws Exception {
        SalaResponseDTO response = new SalaResponseDTO(5L, "SALA-A1", "Sala Andes", 12, "Piso 3", true, "SALA-A1 - Sala Andes (cap. 12)");

        when(salaService.getSalaById(5L)).thenReturn(response);

        mockMvc.perform(get("/api/salas/5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(5))
                .andExpect(jsonPath("$.descripcionCorta").value("SALA-A1 - Sala Andes (cap. 12)"));
    }

    @Test
    void deleteSala_ShouldReturn204() throws Exception {
        doNothing().when(salaService).deleteSala(5L);

        mockMvc.perform(delete("/api/salas/5"))
                .andExpect(status().isNoContent());
    }
}
