package com.library.lms;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.library.lms.entity.*;
import com.library.lms.enums.*;
import com.library.lms.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class LibraryCirculationIntegrationTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @Autowired private PasswordEncoder passwordEncoder;
    @Autowired private UserRepository userRepository;
    @Autowired private CategoryRepository categoryRepository;
    @Autowired private BookRepository bookRepository;
    @Autowired private BookCopyRepository bookCopyRepository;
    @Autowired private BorrowRecordRepository borrowRecordRepository;
    @Autowired private FineRepository fineRepository;
    @Autowired private ReservationRepository reservationRepository;
    @Autowired private AuditLogRepository auditLogRepository;

    private User memberA;
    private User memberB;
    private Book book;
    private BookCopy copy;

    @BeforeEach
    void setUp() {
        auditLogRepository.deleteAll();
        fineRepository.deleteAll();
        reservationRepository.deleteAll();
        borrowRecordRepository.deleteAll();
        bookCopyRepository.deleteAll();
        bookRepository.deleteAll();
        categoryRepository.deleteAll();
        userRepository.deleteAll();

        Category cat = new Category();
        cat.setName("Software Architecture");
        cat.setCode("ARCH");
        cat = categoryRepository.save(cat);

        book = new Book();
        book.setIsbn("978-1449373320");
        book.setTitle("Designing Data-Intensive Applications");
        book.setAuthor("Martin Kleppmann");
        book.setShelfLocation("B-204");
        book.setCategory(cat);
        book = bookRepository.save(book);

        copy = new BookCopy();
        copy.setBook(book);
        copy.setBarcode("LIB-TEST-01");
        copy.setConditionStatus(CopyCondition.GOOD);
        copy.setStatus(CopyStatus.AVAILABLE);
        copy.setRackCode("RACK-B2");
        copy = bookCopyRepository.save(copy);

        User librarian = new User();
        librarian.setFullName("Arjun Librarian");
        librarian.setEmail("librarian@test.local");
        librarian.setPassword(passwordEncoder.encode("Password@123"));
        librarian.setRole(Role.LIBRARIAN);
        librarian.setMembershipCode("MEM-LIB-1");
        librarian.setMembershipTier(MembershipTier.FACULTY);
        librarian.setMaxBorrowLimit(10);
        librarian.setLoanDaysAllowed(30);
        userRepository.save(librarian);

        memberA = new User();
        memberA.setFullName("Member A");
        memberA.setEmail("membera@test.local");
        memberA.setPassword(passwordEncoder.encode("Password@123"));
        memberA.setRole(Role.MEMBER);
        memberA.setMembershipCode("MEM-A");
        memberA.setMembershipTier(MembershipTier.STANDARD);
        memberA.setMaxBorrowLimit(3);
        memberA.setLoanDaysAllowed(14);
        memberA = userRepository.save(memberA);

        memberB = new User();
        memberB.setFullName("Member B");
        memberB.setEmail("memberb@test.local");
        memberB.setPassword(passwordEncoder.encode("Password@123"));
        memberB.setRole(Role.MEMBER);
        memberB.setMembershipCode("MEM-B");
        memberB.setMembershipTier(MembershipTier.PREMIUM);
        memberB.setMaxBorrowLimit(5);
        memberB.setLoanDaysAllowed(21);
        memberB = userRepository.save(memberB);
    }

    @Test
    void issueReserveReturnLateAssessesFineAndPromotesHoldQueue() throws Exception {
        String librarianToken = loginAndGetToken("librarian@test.local", "Password@123");
        String memberAToken = loginAndGetToken("membera@test.local", "Password@123");
        String memberBToken = loginAndGetToken("memberb@test.local", "Password@123");

        // Member cannot call librarian issue endpoint
        mockMvc.perform(post("/api/loans/issue")
                        .header("Authorization", "Bearer " + memberAToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"memberId": %d, "bookId": %d}
                                """.formatted(memberA.getId(), book.getId())))
                .andExpect(status().isForbidden());

        // Member A self-borrows available copy
        MvcResult loanResult = mockMvc.perform(post("/api/loans/self-borrow/" + book.getId())
                        .header("Authorization", "Bearer " + memberAToken))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("BORROWED"))
                .andExpect(jsonPath("$.copyBarcode").value("LIB-TEST-01"))
                .andReturn();

        Long loanId = objectMapper.readTree(loanResult.getResponse().getContentAsString()).get("id").asLong();

        // Member B reserves unavailable book
        MvcResult resResult = mockMvc.perform(post("/api/reservations")
                        .header("Authorization", "Bearer " + memberBToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"bookId": %d}
                                """.formatted(book.getId())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("PENDING"))
                .andReturn();

        Long reservationId = objectMapper.readTree(resResult.getResponse().getContentAsString()).get("id").asLong();

        // Member A cannot renew while Member B holds reservation
        mockMvc.perform(post("/api/loans/" + loanId + "/renew")
                        .header("Authorization", "Bearer " + memberAToken))
                .andExpect(status().isBadRequest());

        // Backdate due date by 3 days to simulate late return
        BorrowRecord record = borrowRecordRepository.findById(loanId).orElseThrow();
        record.setDueAt(LocalDateTime.now().minusDays(3));
        borrowRecordRepository.save(record);

        // Librarian processes return -> assesses 30.00 fine & marks copy RESERVED for Member B
        mockMvc.perform(post("/api/loans/" + loanId + "/return")
                        .header("Authorization", "Bearer " + librarianToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"conditionOnReturn": "GOOD"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("RETURNED"))
                .andExpect(jsonPath("$.daysOverdue").value(3))
                .andExpect(jsonPath("$.estimatedOrAssessedFine").value(30.00));

        Reservation promoted = reservationRepository.findById(reservationId).orElseThrow();
        assertEquals(ReservationStatus.READY_FOR_PICKUP, promoted.getStatus());

        BookCopy updatedCopy = bookCopyRepository.findById(copy.getId()).orElseThrow();
        assertEquals(CopyStatus.RESERVED, updatedCopy.getStatus());

        // Member A pays fine
        Fine fine = fineRepository.findByBorrowRecordId(loanId).orElseThrow();
        mockMvc.perform(post("/api/fines/" + fine.getId() + "/pay")
                        .header("Authorization", "Bearer " + memberAToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("PAID"));
    }

    private String loginAndGetToken(String email, String password) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email": "%s", "password": "%s"}
                                """.formatted(email, password)))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode root = objectMapper.readTree(result.getResponse().getContentAsString());
        return root.get("accessToken").asText();
    }
}
