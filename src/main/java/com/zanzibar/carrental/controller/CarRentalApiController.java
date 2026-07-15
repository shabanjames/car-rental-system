package com.zanzibar.carrental.controller;

import com.zanzibar.carrental.model.Booking;
import com.zanzibar.carrental.model.Car;
import com.zanzibar.carrental.model.User;
import com.zanzibar.carrental.repository.BookingRepository;
import com.zanzibar.carrental.repository.CarRepository;
import com.zanzibar.carrental.repository.UserRepository;
import com.zanzibar.carrental.service.PdfService;
import jakarta.annotation.PostConstruct;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class CarRentalApiController {

    private final UserRepository userRepository;
    private final CarRepository carRepository;
    private final BookingRepository bookingRepository;
    private final PdfService pdfService;

    public CarRentalApiController(UserRepository userRepository,
                                  CarRepository carRepository,
                                  BookingRepository bookingRepository,
                                  PdfService pdfService) {
        this.userRepository = userRepository;
        this.carRepository = carRepository;
        this.bookingRepository = bookingRepository;
        this.pdfService = pdfService;
    }

    @PostConstruct
    public void seedCars() {
        if (carRepository.count() == 0) {
            Car c1 = new Car();
            c1.setName("Toyota RAV4");
            c1.setBrand("Toyota");
            c1.setType("SUV");
            c1.setPricePerDay(85000.0);
            c1.setImageUrl("https://images.unsplash.com/photo-1519641471654-76cefd7ebaba?w=400");
            c1.setActive(true);

            Car c2 = new Car();
            c2.setName("Suzuki Swift");
            c2.setBrand("Suzuki");
            c2.setType("Hatchback");
            c2.setPricePerDay(45000.0);
            c2.setImageUrl("https://images.unsplash.com/photo-1549317661-bd32c8ce0db2?w=400");
            c2.setActive(true);

            Car c3 = new Car();
            c3.setName("Land Cruiser");
            c3.setBrand("Toyota");
            c3.setType("4x4");
            c3.setPricePerDay(150000.0);
            c3.setImageUrl("https://images.unsplash.com/photo-1533473359331-0135ef1b58bf?w=400");
            c3.setActive(true);

            carRepository.saveAll(List.of(c1, c2, c3));
        }
    }

    @PostMapping("/auth/register")
    public ResponseEntity<?> register(@RequestBody Map<String, Object> body) {
        String fullName = getString(body, "fullName");
        String email = getString(body, "email");
        String password = getString(body, "password");
        String phone = getString(body, "phone");
        String role = getString(body, "role");

        if (fullName == null || email == null || password == null || phone == null || role == null) {
            return ResponseEntity.badRequest().body(Map.of("message", "Tafadhali jaza sehemu zote."));
        }

        if (userRepository.existsByEmail(email)) {
            return ResponseEntity.badRequest().body(Map.of("message", "Barua pepe tayari imesajiliwa."));
        }

        User user = new User();
        user.setFullName(fullName);
        user.setEmail(email);
        user.setPassword(password);
        user.setPhone(phone);
        user.setRole(role);
        userRepository.save(user);

        return ResponseEntity.ok(Map.of(
                "message", "Usajili umefanikiwa.",
                "userId", user.getId(),
                "fullName", user.getFullName(),
                "email", user.getEmail(),
                "phone", user.getPhone(),
                "role", user.getRole()
        ));
    }

    @PostMapping("/auth/login")
    public ResponseEntity<?> login(@RequestBody Map<String, Object> body) {
        String email = getString(body, "email");
        String password = getString(body, "password");

        if (email == null || password == null) {
            return ResponseEntity.badRequest().body(Map.of("message", "Tafadhali jaza barua pepe na nenosiri."));
        }

        return userRepository.findByEmail(email)
                .filter(u -> u.getPassword().equals(password))
                .map(u -> {
                    Map<String, Object> userDetails = new HashMap<>();
                    userDetails.put("message", "Kuingia kumefanikiwa.");
                    userDetails.put("userId", u.getId());
                    userDetails.put("fullName", u.getFullName());
                    userDetails.put("email", u.getEmail());
                    userDetails.put("phone", u.getPhone());
                    userDetails.put("role", u.getRole());
                    return ResponseEntity.ok(userDetails);
                })
                .orElse(ResponseEntity.badRequest().body(Map.of("message", "Barua pepe au nenosiri si sahihi.")));
    }

    @GetMapping("/cars")
    public List<Car> getCars() {
        return carRepository.findByActiveTrue();
    }

    @PostMapping("/book")
    public ResponseEntity<?> book(@RequestBody Map<String, Object> body) {
        Long userId = getLong(body, "userId");
        Long carId = getLong(body, "carId");
        String customerName = getString(body, "customerName");
        String customerEmail = getString(body, "customerEmail");
        LocalDate pickupDate = getDate(body, "pickupDate");
        LocalDate returnDate = getDate(body, "returnDate");
        Boolean withDriver = getBoolean(body, "withDriver");
        Double totalAmount = getDouble(body, "totalAmount");

        if (userId == null || carId == null || customerName == null || customerEmail == null
                || pickupDate == null || returnDate == null || withDriver == null || totalAmount == null) {
            return ResponseEntity.badRequest().body(Map.of("message", "Taarifa za uhifadhi hazijakamilika."));
        }

        Booking booking = new Booking();
        booking.setUserId(userId);
        booking.setCarId(carId);
        booking.setCustomerName(customerName);
        booking.setCustomerEmail(customerEmail);
        booking.setPickupDate(pickupDate);
        booking.setReturnDate(returnDate);
        booking.setWithDriver(withDriver);
        booking.setTotalAmount(totalAmount);

        Booking saved = bookingRepository.save(booking);

        return ResponseEntity.ok(Map.of(
                "message", "Uhifadhi umefanikiwa.",
                "bookingId", saved.getId()
        ));
    }

    @GetMapping("/bookings/user/{userId}")
    public List<Booking> getUserBookings(@PathVariable Long userId) {
        return bookingRepository.findByUserIdOrderByIdDesc(userId);
    }

    @GetMapping("/receipt/{id}")
    public ResponseEntity<byte[]> getReceipt(@PathVariable Long id) {
        try {
            byte[] pdf = pdfService.generateReceipt(id);
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=risiti-" + id + ".pdf")
                    .contentType(MediaType.APPLICATION_PDF)
                    .body(pdf);
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    private String getString(Map<String, Object> body, String key) {
        Object value = body.get(key);
        return value != null ? value.toString().trim() : null;
    }

    private Long getLong(Map<String, Object> body, String key) {
        Object value = body.get(key);
        if (value == null) {
            return null;
        }
        if (value instanceof Number) {
            return ((Number) value).longValue();
        }
        try {
            return Long.parseLong(value.toString());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private Double getDouble(Map<String, Object> body, String key) {
        Object value = body.get(key);
        if (value == null) {
            return null;
        }
        if (value instanceof Number) {
            return ((Number) value).doubleValue();
        }
        try {
            return Double.parseDouble(value.toString());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private Boolean getBoolean(Map<String, Object> body, String key) {
        Object value = body.get(key);
        if (value == null) {
            return null;
        }
        if (value instanceof Boolean) {
            return (Boolean) value;
        }
        return Boolean.parseBoolean(value.toString());
    }

    private LocalDate getDate(Map<String, Object> body, String key) {
        String value = getString(body, key);
        if (value == null || value.isEmpty()) {
            return null;
        }
        try {
            return LocalDate.parse(value);
        } catch (Exception e) {
            return null;
        }
    }
}
