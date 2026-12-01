package com.example.stock;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class SecurityAuthorizationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void anonymeEstRedirigeVersLogin() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }

    @Test
    void utilisateurStandardConsulteUniquementStockEtTableauDeBord() throws Exception {
        mockMvc.perform(get("/").with(user("user").roles("USER")))
                .andExpect(status().isOk());
        mockMvc.perform(get("/stock").with(user("user").roles("USER")))
                .andExpect(status().isOk());
        mockMvc.perform(get("/stock/mouvements").with(user("user").roles("USER")))
                .andExpect(status().isOk());

        // Forbidden for USER
        mockMvc.perform(get("/fournisseurs").with(user("user").roles("USER")))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/produits").with(user("user").roles("USER")))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/bons-livraison").with(user("user").roles("USER")))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/bons-sortie").with(user("user").roles("USER")))
                .andExpect(status().isForbidden());
    }

    @Test
    void administrateurAccedeATousLesModules() throws Exception {
        mockMvc.perform(get("/").with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk());
        mockMvc.perform(get("/fournisseurs").with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk());
        mockMvc.perform(get("/services").with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk());
        mockMvc.perform(get("/categories").with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk());
        mockMvc.perform(get("/unites").with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk());
        mockMvc.perform(get("/unites/nouveau").with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk());
        mockMvc.perform(get("/produits").with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk());
        mockMvc.perform(get("/bons-livraison").with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk());
        mockMvc.perform(get("/bons-sortie").with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk());
        mockMvc.perform(get("/stock").with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk());
        mockMvc.perform(get("/stock/mouvements").with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk());
    }
}
