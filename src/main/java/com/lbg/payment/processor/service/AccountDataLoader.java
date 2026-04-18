package com.lbg.payment.processor.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.lbg.payment.processor.model.Account;
import com.lbg.payment.processor.repository.AccountRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.InputStream;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Component
@RequiredArgsConstructor
@Slf4j
public class AccountDataLoader implements CommandLineRunner {

    private final AccountRepository accountRepository;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public void run(String... args) throws Exception {
        try {
            ClassPathResource res = new ClassPathResource("AccountData.txt");
            if (!res.exists()) {
                log.warn("Account data resource not found: AccountData.txt");
                return;
            }

            try (InputStream is = res.getInputStream()) {
                List<Map<String, Object>> list = objectMapper.readValue(is, new TypeReference<>() {});

                for (Map<String, Object> m : list) {
                    String accountId = (String) m.get("accountId");
                    if (accountId == null || accountId.isBlank()) {
                        log.warn("Skipping account with missing accountId: {}", m);
                        continue;
                    }

                    // parse openedDate if present
                    String openedDateStr = m.get("openedDate") == null ? null : m.get("openedDate").toString();
                    LocalDate openedDate = null;
                    if (openedDateStr != null && !openedDateStr.isBlank()) {
                        openedDate = LocalDate.parse(openedDateStr);
                    }

                    Account account = Account.builder()
                            .accountId(accountId)
                            .accountName((String) m.get("accountName"))
                            .accountType((String) m.get("accountType"))
                            .status((String) m.get("status"))
                            .currency((String) m.get("currency"))
                            .openedDate(openedDate)
                            .build();

                    if (accountRepository.existsById(accountId)) {
                        log.info("Account {} exists, updating", accountId);
                    } else {
                        log.info("Inserting account {}", accountId);
                    }

                    accountRepository.save(account);
                }
            }
        } catch (Exception e) {
            log.error("Failed to load account data: {}", e.getMessage(), e);
            throw e;
        }
    }
}

