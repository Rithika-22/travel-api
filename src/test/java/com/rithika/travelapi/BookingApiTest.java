package com.rithika.travelapi;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.rithika.travelapi.model.AppUser;
import com.rithika.travelapi.model.Destination;
import com.rithika.travelapi.repository.AppUserRepository;
import com.rithika.travelapi.repository.BookingRepository;
import com.rithika.travelapi.repository.DestinationRepository;
import com.rithika.travelapi.repository.ReviewRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Five of these pass against the worked methods. Four fail until the TODOs
 * in BookingService and DestinationService are implemented.
 *
 * Run with:  mvn test
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class BookingApiTest {

    private static final String PW = "password123";

    @Autowired
    private MockMvc mvc;

    @Autowired
    private AppUserRepository users;

    @Autowired
    private DestinationRepository destinations;

    @Autowired
    private BookingRepository bookings;

    @Autowired
    private ReviewRepository reviews;

    @Autowired
    private PasswordEncoder encoder;

    private final ObjectMapper json = new ObjectMapper();

    private Long munnarId;

    @BeforeEach
    void setUp() {
        reviews.deleteAll();
        bookings.deleteAll();
        destinations.deleteAll();
        users.deleteAll();

        users.save(new AppUser("rithika", encoder.encode(PW)));
        users.save(new AppUser("someone_else", encoder.encode(PW)));

        // capacity 10 so the overbooking test is easy to reason about
        munnarId = destinations.save(new Destination(
                "Munnar", "India", "Tea plantations.",
                new BigDecimal("1000.00"), 10)).getId();
    }

    private String bookingJson(int travellers, LocalDate date) throws Exception {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("destinationId", munnarId);
        body.put("travelDate", date.toString());
        body.put("travellers", travellers);
        return json.writeValueAsString(body);
    }

    private LocalDate soon() {
        return LocalDate.now().plusDays(30);
    }

    // ---------------------------------------------------------- these pass

    @Test
    void listsDestinationsWithoutLoggingIn() throws Exception {
        mvc.perform(get("/api/destinations"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Munnar"));
    }

    @Test
    void booksADestinationAndCalculatesThePrice() throws Exception {
        mvc.perform(post("/api/bookings")
                        .with(httpBasic("rithika", PW))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(bookingJson(3, soon())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.travellers").value(3))
                .andExpect(jsonPath("$.totalPrice").value(3000.00))
                .andExpect(jsonPath("$.status").value("CONFIRMED"));
    }

    @Test
    void refusesToOverbookADate() throws Exception {
        mvc.perform(post("/api/bookings")
                        .with(httpBasic("rithika", PW))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(bookingJson(8, soon())))
                .andExpect(status().isCreated());

        // only 2 places left, asking for 5
        mvc.perform(post("/api/bookings")
                        .with(httpBasic("someone_else", PW))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(bookingJson(5, soon())))
                .andExpect(status().isConflict());
    }

    @Test
    void rejectsAPastTravelDate() throws Exception {
        mvc.perform(post("/api/bookings")
                        .with(httpBasic("rithika", PW))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(bookingJson(2, LocalDate.now().minusDays(1))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.travelDate").value("travelDate must be in the future"));
    }

    @Test
    void refusesAnUnauthenticatedBooking() throws Exception {
        mvc.perform(post("/api/bookings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(bookingJson(2, soon())))
                .andExpect(status().isUnauthorized());
    }

    // ----------------------------------------- these fail until you finish

    @Test
    void fetchesOwnBooking() throws Exception {
        String created = mvc.perform(post("/api/bookings")
                        .with(httpBasic("rithika", PW))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(bookingJson(2, soon())))
                .andReturn().getResponse().getContentAsString();
        long id = json.readTree(created).get("id").asLong();

        mvc.perform(get("/api/bookings/" + id).with(httpBasic("rithika", PW)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.travellers").value(2));
    }

    @Test
    void doesNotLeakAnotherCustomersBooking() throws Exception {
        String created = mvc.perform(post("/api/bookings")
                        .with(httpBasic("rithika", PW))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(bookingJson(2, soon())))
                .andReturn().getResponse().getContentAsString();
        long id = json.readTree(created).get("id").asLong();

        // 404 and not 403: a 403 confirms the id exists
        mvc.perform(get("/api/bookings/" + id)
                        .with(httpBasic("someone_else", PW)))
                .andExpect(status().isNotFound());
    }

    @Test
    void cancellingFreesUpCapacity() throws Exception {
        String created = mvc.perform(post("/api/bookings")
                        .with(httpBasic("rithika", PW))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(bookingJson(10, soon())))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        long id = json.readTree(created).get("id").asLong();

        // fully booked, so this must fail
        mvc.perform(post("/api/bookings")
                        .with(httpBasic("someone_else", PW))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(bookingJson(1, soon())))
                .andExpect(status().isConflict());

        mvc.perform(post("/api/bookings/" + id + "/cancel")
                        .with(httpBasic("rithika", PW)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELLED"));

        // the cancelled booking released its places
        mvc.perform(post("/api/bookings")
                        .with(httpBasic("someone_else", PW))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(bookingJson(1, soon())))
                .andExpect(status().isCreated());
    }

    @Test
    void addsAReviewToADestination() throws Exception {
        Map<String, Object> review = new LinkedHashMap<>();
        review.put("rating", 5);
        review.put("comment", "Beautiful tea estates.");

        mvc.perform(post("/api/destinations/" + munnarId + "/reviews")
                        .with(httpBasic("rithika", PW))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(review)))
                .andExpect(status().isCreated());

        mvc.perform(get("/api/destinations/" + munnarId + "/reviews"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].rating").value(5))
                .andExpect(jsonPath("$[0].author").value("rithika"));
    }
}
