package com.gt.consentledger;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.gt.consentledger.domain.LedgerRecord;
import com.gt.consentledger.domain.Sensitivity;
import com.gt.consentledger.domain.UserAccount;
import com.gt.consentledger.repo.RecordRepository;
import com.gt.consentledger.repo.UserAccountRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class RecordOwnershipTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private UserAccountRepository users;

    @Autowired
    private RecordRepository records;

    @Autowired
    private PasswordEncoder encoder;

    @Autowired
    private ObjectMapper om;

    @BeforeEach
    void setup() {
        records.deleteAll();
        users.deleteAll();
        users.save(user("alice@test.com"));
        users.save(user("bob@test.com"));
    }

    private UserAccount user(String email) {
        UserAccount u = new UserAccount();
        u.setEmail(email);
        u.setPasswordHash(encoder.encode("password-very-long"));
        u.setRoles("USER");
        u.setEnabled(true);
        return u;
    }

    private Long createRecordFor(String email) {
        UserAccount owner = users.findByEmail(email).orElseThrow();
        LedgerRecord r = new LedgerRecord();
        r.setOwner(owner);
        r.setTitle("Secret");
        r.setSensitivity(Sensitivity.HIGH);
        r.setContent("top secret");
        return records.save(r).getId();
    }

    @Test
    @WithMockUser(username = "alice@test.com", roles = "USER")
    void owner_can_read_own_record() throws Exception {
        Long id = createRecordFor("alice@test.com");

        mvc.perform(get("/api/records/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id));
    }

    @Test
    @WithMockUser(username = "bob@test.com", roles = "USER")
    void non_owner_cannot_read_other_record() throws Exception {
        Long id = createRecordFor("alice@test.com");

        mvc.perform(get("/api/records/" + id))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "alice@test.com", roles = "USER")
    void create_record_requires_auth_and_works() throws Exception {
        var body = om.writeValueAsString(new java.util.HashMap<String, Object>() {{
            put("title", "My note");
            put("sensitivity", "LOW");
            put("content", "hello");
        }});

        mvc.perform(post("/api/records").with(csrf())
                        .contentType("application/json")
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists());
    }
}