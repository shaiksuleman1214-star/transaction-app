package com.transaction.app.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.transaction.app.entity.Role;
import com.transaction.app.entity.Transaction;
import com.transaction.app.entity.TransactionStatus;
import com.transaction.app.entity.TransactionType;
import com.transaction.app.entity.User;
import com.transaction.app.repository.TransactionRepository;
import com.transaction.app.repository.UserRepository;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner seedData(UserRepository userRepository,
                               TransactionRepository transactionRepository,
                               PasswordEncoder passwordEncoder) {
        return args -> {
            if (userRepository.count() == 0) {
                User admin = new User();
                admin.setUsername("admin");
                admin.setPassword(passwordEncoder.encode("admin123"));
                admin.setRole(Role.ADMIN);
                userRepository.save(admin);

                User user = new User();
                user.setUsername("user");
                user.setPassword(passwordEncoder.encode("user123"));
                user.setRole(Role.USER);
                userRepository.save(user);
            }

            if (transactionRepository.count() == 0) {
                transactionRepository.save(buildTransaction("TXN-1001", LocalDateTime.of(2026, 4, 1, 10, 15),
                        "ACC-9001", TransactionStatus.SUCCESS, TransactionType.DEBIT, new BigDecimal("125.50"), "USD", "Amazon",
                        "Prime subscription payment"));
                transactionRepository.save(buildTransaction("TXN-1002", LocalDateTime.of(2026, 4, 1, 11, 45),
                        "ACC-9002", TransactionStatus.PENDING, TransactionType.DEBIT, new BigDecimal("75.00"), "EUR", "Spotify",
                        "Awaiting bank confirmation"));
                transactionRepository.save(buildTransaction("TXN-1003", LocalDateTime.of(2026, 4, 2, 9, 5),
                        "ACC-9001", TransactionStatus.FAILED, TransactionType.DEBIT, new BigDecimal("220.99"), "USD", "Apple",
                        "Insufficient funds"));
                transactionRepository.save(buildTransaction("TXN-1004", LocalDateTime.of(2026, 4, 3, 14, 20),
                        "ACC-9003", TransactionStatus.SUCCESS, TransactionType.DEBIT, new BigDecimal("18.75"), "INR", "Uber",
                        "Airport trip"));
                transactionRepository.save(buildTransaction("TXN-1005", LocalDateTime.of(2026, 4, 4, 18, 0),
                        "ACC-9004", TransactionStatus.REVERSED, TransactionType.REFUND, new BigDecimal("499.00"), "GBP", "Samsung",
                        "Order returned and amount reversed"));
            }
        };
    }

    private Transaction buildTransaction(String transactionId,
                                         LocalDateTime timestamp,
                                         String accountId,
                                         TransactionStatus status,
                                         TransactionType transactionType,
                                         BigDecimal amount,
                                         String currencyCode,
                                         String merchantName,
                                         String comments) {
        Transaction transaction = new Transaction();
        transaction.setTransactionId(transactionId);
        transaction.setTimestamp(timestamp);
        transaction.setAccountId(accountId);
        transaction.setStatus(status);
        transaction.setTransactionType(transactionType);
        transaction.setAmount(amount);
        transaction.setCurrencyCode(currencyCode);
        transaction.setMerchantName(merchantName);
        transaction.addComment(comments);
        return transaction;
    }
}
