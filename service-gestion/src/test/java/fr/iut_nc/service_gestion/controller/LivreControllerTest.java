package fr.iut_nc.service_gestion.controller;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import fr.iut_nc.service_gestion.dto.LivreResponse;
import fr.iut_nc.service_gestion.exception.GlobalExceptionHandler;
import fr.iut_nc.service_gestion.exception.RessourceIntrouvableException;
import fr.iut_nc.service_gestion.exception.StockInsuffisantException;
import fr.iut_nc.service_gestion.service.LivreService;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

@ExtendWith(MockitoExtension.class)
class LivreControllerTest {

    @Mock
    private LivreService livreService;

    @InjectMocks
    private LivreController livreController;

    private MockMvc mockMvc;

    @BeforeEach
    void setup() {
        this.mockMvc = MockMvcBuilders.standaloneSetup(livreController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void doitCreerListerEtGererStockViaApi() throws Exception {
        LivreResponse response = new LivreResponse(
                1L, "1984", "George Orwell", new BigDecimal("15.90"), "Science-fiction", 5, true);

        when(livreService.ajouterLivre(any())).thenReturn(response);
        mockMvc.perform(post("/api/livres")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "titre": "1984",
                                  "auteur": "George Orwell",
                                  "prix": 15.90,
                                  "categorie": "Science-fiction",
                                  "stock": 5
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id", is(1)))
                .andExpect(jsonPath("$.disponible", is(true)));

        when(livreService.listerEtFiltrerLivres(null, null, "Science-fiction", null, null, null))
                .thenReturn(List.of(response));
        mockMvc.perform(get("/api/livres").param("categorie", "Science-fiction"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));

        when(livreService.mettreAJourStock(eq(1L), eq(2)))
                .thenReturn(new LivreResponse(1L, "1984", "George Orwell", new BigDecimal("15.90"), "Science-fiction", 2, true));
        mockMvc.perform(patch("/api/livres/1/stock")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"stock\": 2}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.stock", is(2)));

        when(livreService.reserverExemplaires(1L, 10))
                .thenThrow(new StockInsuffisantException("Stock insuffisant"));
        mockMvc.perform(post("/api/livres/1/reserver")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"quantite\": 10}"))
                .andExpect(status().isConflict());

        when(livreService.obtenirLivre(99L))
                .thenThrow(new RessourceIntrouvableException("Livre introuvable"));
        mockMvc.perform(get("/api/livres/99"))
                .andExpect(status().isNotFound());

        doNothing().when(livreService).supprimerLivre(1L);
        mockMvc.perform(delete("/api/livres/1"))
                .andExpect(status().isNoContent());
    }
}
