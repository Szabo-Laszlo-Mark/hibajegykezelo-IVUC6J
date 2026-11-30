package hu.unideb.inf.hibajegykezelo;

import hu.unideb.inf.hibajegykezelo.entity.Felhasznalo;
import hu.unideb.inf.hibajegykezelo.entity.Hibajegy;
import hu.unideb.inf.hibajegykezelo.entity.Kategoria;
import hu.unideb.inf.hibajegykezelo.entity.enums.HibajegyAllapot;
import hu.unideb.inf.hibajegykezelo.entity.enums.Prioritas;
import hu.unideb.inf.hibajegykezelo.service.AdatAlaphelyzetService;
import hu.unideb.inf.hibajegykezelo.service.FelhasznaloService;
import hu.unideb.inf.hibajegykezelo.service.HibajegyService;
import hu.unideb.inf.hibajegykezelo.service.TorzsadatService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class HibajegykezeloTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private HibajegyService hibajegyService;

    @Autowired
    private FelhasznaloService felhasznaloService;

    @Autowired
    private TorzsadatService torzsadatService;

    @Autowired
    private AdatAlaphelyzetService adatAlaphelyzetService;

    @Test
    void bejelentkezesNelkulAtiranyit() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/bejelentkezes"));
    }

    @Test
    @WithMockUser(username = "dolgozo", roles = "DOLGOZO")
    void dolgozoNemFerHozzaAzAdminOldalhoz() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/admin/felhasznalok"))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/admin/kategoriak"))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/admin/reszlegek"))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/admin/attekinto"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "technikus", roles = "TECHNIKUS")
    void technikusNemFerHozzaAzAdminOldalakhoz() throws Exception {
        mockMvc.perform(get("/admin/felhasznalok"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "dolgozo", roles = "DOLGOZO")
    void dolgozoNemNyithatjaMegMasJegyetEsNemSzerkeszthetFolyamatbanLevot() throws Exception {
        mockMvc.perform(get("/hibajegyek/2"))
                .andExpect(status().isOk())
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.view().name("hiba"));

        mockMvc.perform(get("/hibajegyek/1/szerkesztes"))
                .andExpect(status().isOk())
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.view().name("hiba"));
    }

    @Test
    @WithMockUser(username = "admin", roles = "ADMIN")
    void adminElerhetiAzAdminOldalt() throws Exception {
        mockMvc.perform(get("/admin/felhasznalok"))
                .andExpect(status().isOk());
        mockMvc.perform(get("/admin/attekinto"))
                .andExpect(status().isOk());
    }

    @Test
    void hibajegyMunkafolyamatEsNaplo() {
        Felhasznalo dolgozo = felhasznaloService.keresFelhasznalonevAlapjan("dolgozo");
        Felhasznalo technikus = felhasznaloService.keresFelhasznalonevAlapjan("technikus");
        Kategoria kategoria = torzsadatService.osszesKategoria().getFirst();

        Hibajegy uj = hibajegyService.letrehoz(
                "Teszt nyomtató hiba",
                "Nem nyomtat a harmadik emeleti nyomtató.",
                Prioritas.MAGAS,
                kategoria.getId(),
                dolgozo
        );
        assertThat(uj.getAllapot()).isEqualTo(HibajegyAllapot.UJ);

        hibajegyService.atvesz(uj.getId(), technikus);
        hibajegyService.allapotValtas(uj.getId(), HibajegyAllapot.MEGOLDVA, "Újraindítva", technikus);
        hibajegyService.allapotValtas(uj.getId(), HibajegyAllapot.LEZARVA, "Működik", dolgozo);

        Hibajegy lezart = hibajegyService.keresIdAlapjan(uj.getId(), dolgozo);
        assertThat(lezart.getAllapot()).isEqualTo(HibajegyAllapot.LEZARVA);
        assertThat(hibajegyService.naploBejegyzesek(uj.getId())).hasSize(4);

        adatAlaphelyzetService.alaphelyzetbeAllit();
        assertThat(hibajegyService.osszesDarab()).isEqualTo(4);
    }

    @Test
    void regisztracioCsakErvenyesMeghivokoddalMukodik() throws Exception {
        long kezdetiDb = felhasznaloService.osszesFelhasznalo().size();
        Felhasznalo admin = felhasznaloService.keresFelhasznalonevAlapjan("admin");
        Long techSzerepId = felhasznaloService.osszesSzerepkor().stream()
                .filter(sz -> "TECHNIKUS".equals(sz.getNev()))
                .findFirst()
                .orElseThrow()
                .getId();
        String randomKod = felhasznaloService.meghivoKodGeneralas(techSzerepId, "Teszt meghívó", admin).getKod();

        assertThatThrownBy(() -> felhasznaloService.regisztral(
                "ROSSZ-KOD", "Bot Béla", "bot99", "bot99@vallalat.hu", "titok123", null))
                .isInstanceOf(IllegalArgumentException.class);
        assertThat(felhasznaloService.osszesFelhasznalo()).hasSize((int) kezdetiDb);

        Felhasznalo uj = felhasznaloService.regisztral(
                randomKod, "Teszt Béla", "bela99", "bela99@vallalat.hu", "titok123", null);
        assertThat(uj.isAktiv()).isTrue();
        assertThat(uj.getSzerepkor().getNev()).isEqualTo("TECHNIKUS");

        mockMvc.perform(formLogin("/bejelentkezes").user("bela99").password("titok123"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/"));

        assertThatThrownBy(() -> felhasznaloService.regisztral(
                randomKod, "Másik Béla", "bela100", "bela100@vallalat.hu", "titok123", null))
                .isInstanceOf(IllegalArgumentException.class);

        adatAlaphelyzetService.alaphelyzetbeAllit();
    }
}
