package fr.iut_nc.service_gestion;

import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import tools.jackson.databind.ObjectMapper;

@SpringBootTest
@ActiveProfiles("test")
class LivreIntegrationTest {

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private ObjectMapper objectMapper;

    private MockMvc mockMvc;

    @BeforeEach
    void setup() {
        this.mockMvc = MockMvcBuilders.webAppContextSetup(this.context).build();
    }

    @Test
    void doitChargerDataSqlEtGererActionsLivre() throws Exception {
        // 1. Vérifier que data.sql a bien inséré les 30 livres initiaux
        mockMvc.perform(get("/api/livres"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(30))));

        // 2. Filtrer par catégorie
        mockMvc.perform(get("/api/livres").param("categorie", "Fantasy"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(4)));

        // 3. Ajouter un nouveau livre
        String nouveauLivreJson = """
                {
                  "titre": "Clean Code",
                  "auteur": "Robert C. Martin",
                  "prix": 39.90,
                  "categorie": "Informatique",
                  "stock": 4
                }
                """;
        MvcResult creation = mockMvc.perform(post("/api/livres")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(nouveauLivreJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.disponible", is(true)))
                .andExpect(jsonPath("$.stock", is(4)))
                .andReturn();
        long livreId = objectMapper.readTree(creation.getResponse().getContentAsString()).get("id").asLong();

        // 4. Réserver 3 exemplaires -> stock passe à 1 (stock faible)
        mockMvc.perform(post("/api/livres/" + livreId + "/reserver")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"quantite\": 3}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.stock", is(1)));

        mockMvc.perform(get("/api/livres/stock-faible").param("seuil", "3"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id", is((int) livreId)));

        // 5. Réservation supérieure au stock -> 409 Conflict
        mockMvc.perform(post("/api/livres/" + livreId + "/reserver")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"quantite\": 5}"))
                .andExpect(status().isConflict());

        // 6. Libérer 2 exemplaires -> stock passe à 3
        mockMvc.perform(post("/api/livres/" + livreId + "/liberer")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"quantite\": 2}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.stock", is(3)));

        // 7. Modifier les informations et mettre à jour le stock
        mockMvc.perform(put("/api/livres/" + livreId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "titre": "Clean Code (2e éd.)",
                                  "auteur": "Robert C. Martin",
                                  "prix": 42.00,
                                  "categorie": "Informatique"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.titre", is("Clean Code (2e éd.)")));

        mockMvc.perform(patch("/api/livres/" + livreId + "/stock")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"stock\": 0}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.disponible", is(false)));

        // 8. Supprimer le livre
        mockMvc.perform(delete("/api/livres/" + livreId))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/livres/" + livreId))
                .andExpect(status().isNotFound());
    }
}
