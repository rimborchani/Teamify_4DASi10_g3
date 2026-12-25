package com.reboistn.coursegroup;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.request;

/** Base MySQL dédiée aux tests, recréée à chaque lancement. */
@SpringBootTest(properties = {"DB_NAME=course_group_db_test", "spring.jpa.hibernate.ddl-auto=create-drop"})
@AutoConfigureMockMvc
class Ms3IntegrationTest {

    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;

    private JsonNode appel(String methode, String url, String corps, int statutAttendu) throws Exception {
        var req = request(HttpMethod.valueOf(methode), url);
        if (corps != null) req.contentType(MediaType.APPLICATION_JSON).content(corps.replace('\'', '"'));
        var rep = mvc.perform(req).andReturn().getResponse();
        assertEquals(statutAttendu, rep.getStatus(), methode + " " + url + " -> " + rep.getContentAsString());
        return json.readTree(rep.getContentAsString().isEmpty() ? "{}" : rep.getContentAsString());
    }

    private String id(JsonNode n) { return n.get("id").asText(); }

    @Test
    void parcoursComplet() throws Exception {
        String cours = "{'code':'GL1','nom':'Génie logiciel','enseignantId':'ens1'}";
        String coursId = id(appel("POST", "/api/courses", cours, 201));
        appel("POST", "/api/courses", cours, 409);
        appel("POST", "/api/courses", "{}", 400);

        String classeId = id(appel("POST", "/api/courses/classes",
                "{'nom':'4DS','anneeUniversitaire':'2026-2027','courseId':'" + coursId + "'}", 201));
        for (String e : new String[]{"e1", "e2", "e3", "e4"}) {
            appel("POST", "/api/courses/classes/" + classeId + "/etudiants", "{'idEtudiant':'" + e + "'}", 200);
        }
        String projetId = id(appel("POST", "/api/courses/projets",
                "{'titre':'P1','dateLimite':'2099-01-01','tailleEquipeMin':1,'tailleEquipeMax':3,'classeId':'" + classeId + "'}", 201));
        String demandeId = id(appel("POST", "/api/groups/demandes",
                "{'projetId':'" + projetId + "','demandeur':'ens1','parametres':{'critere':'niveau'}}", 201));

        String version = "{'demandeId':'" + demandeId + "','source':'MANUELLE','equipes':["
                + "{'nom':'A','etudiantIds':['e1','e2']},{'nom':'B','etudiantIds':['e3','e4']}]}";
        appel("POST", "/api/groups/versions", version, 409); // demande pas encore soumise
        appel("POST", "/api/groups/demandes/" + demandeId + "/soumettre", null, 200);
        JsonNode v1 = appel("POST", "/api/groups/versions", version, 201);
        String v1Id = id(v1);
        String a = id(v1.get("equipes").get(0));
        String b = id(v1.get("equipes").get(1));

        appel("POST", "/api/groups/versions/" + v1Id + "/publier", null, 409);
        appel("POST", "/api/groups/versions/" + v1Id + "/deplacer",
                "{'idEtudiant':'e2','equipeSourceId':'" + a + "','equipeCibleId':'" + b + "'}", 200);
        assertEquals(3, appel("GET", "/api/groups/equipes/" + b, null, 200).get("etudiantIds").size());

        // CRUD équipe et affectation
        String c = id(appel("POST", "/api/groups/equipes", "{'versionId':'" + v1Id + "','nom':'C'}", 201));
        appel("PUT", "/api/groups/equipes/" + c, "{'nom':'C2','embleme':'aigle'}", 200);
        appel("POST", "/api/groups/affectations", "{'idEquipe':'" + c + "','idEtudiant':'e1'}", 409);
        appel("POST", "/api/groups/versions/" + v1Id + "/valider", null, 409); // équipe C vide
        appel("DELETE", "/api/groups/equipes/" + c, null, 204);
        appel("GET", "/api/groups/equipes/" + c, null, 404);

        appel("POST", "/api/groups/versions/" + v1Id + "/valider", null, 200);
        appel("POST", "/api/groups/versions/" + v1Id + "/publier", null, 200);
        appel("DELETE", "/api/groups/versions/" + v1Id, null, 409);

        String v2Id = id(appel("POST", "/api/groups/versions", version, 201));
        appel("POST", "/api/groups/versions/" + v2Id + "/valider", null, 200);
        appel("POST", "/api/groups/versions/" + v2Id + "/publier", null, 200);
        JsonNode historique = appel("GET", "/api/groups/versions/historique/" + projetId, null, 200);
        assertEquals("ARCHIVEE", historique.get(0).get("statut").asText());
        assertEquals(2, historique.get(1).get("numeroVersion").asInt());

        appel("DELETE", "/api/courses/" + coursId, null, 409);
        appel("DELETE", "/api/courses/classes/" + classeId + "/etudiants/e1", null, 409);
        for (String url : new String[]{"/api/courses", "/api/courses/classes", "/api/courses/projets",
                "/api/groups/demandes", "/api/groups/versions", "/api/groups/equipes", "/api/groups/affectations"}) {
            appel("GET", url, null, 200);
        }
    }
}
