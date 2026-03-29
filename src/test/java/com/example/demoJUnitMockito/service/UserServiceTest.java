package com.example.demoJUnitMockito.service;

import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.example.demoJUnitMockito.domain.User;
import com.example.demoJUnitMockito.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
public class UserServiceTest {
    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserService userService;

    /*
     * @Mock: Tạo ra một đối tượng giả (mock) của UserRepository.
     * Mockito sẽ tạo ra một phiên bản giả của UserRepository
     * để chúng ta có thể kiểm soát hành vi của nó trong quá trình test.
     * Vì nó là giả, nên chúng ta có thể định nghĩa trước một số hành vi cụ thể
     * VD: khi gọi phương thức findById với một ID cụ thể,
     * nó sẽ trả về một Optional chứa một User giả hoặc một lỗi do mình chỉ định.
     * 
     * @InjectMocks: Tạo ra một đối tượng UserService và tự động chèn (inject) các
     * đối tượng giả
     * đã được tạo ra bởi @Mock vào trong UserService.
     * Ở đây, Service thực thi các phương thức thật, chạy logic thật,
     * nhưng khi nó gọi đến các phương thức của UserRepository,
     * nó sẽ gọi đến các phương thức giả mà chúng ta đã định nghĩa trước đó.
     */

    // Các phương thức test sẽ được viết ở đây, sử dụng userService để gọi các
    // phương thức
    // Phương pháp viết Unit Test tuân theo quy tắc AAA (Arrange, Act, Assert)

    @Test
    public void createUser_shouldReturnUser_WhenEmailIsUnique() {
        // Arrange: Chuẩn bị dữ liệu và thiết lập hành vi của mock
        User userInp1 = new User(null, "Duy", "a@email.com");

        User userOut = new User(1L, "Duy", "a@email.com");

        when(this.userRepository.existsByEmail(userInp1.getEmail())).thenReturn(false);
        when(this.userRepository.save(any())).thenReturn(userOut);

        // Act: Gọi phương thức cần test
        User result = userService.createUser(userInp1);

        // Assert: Kiểm tra kết quả trả về có đúng như mong đợi hay không
        assertEquals(userOut, result);

        assertEquals(1L, result.getId());
        assertEquals(userInp1.getName(), result.getName());
        assertEquals(userInp1.getEmail(), result.getEmail());
    }

    @Test
    public void createUser_shouldThrowException_WhenEmailIsNotUnique() {
        // Arrange: Chuẩn bị dữ liệu và thiết lập hành vi của mock
        User userInp2 = new User(null, "Nguyen", "b@email.com");

        User userOut = new User(1L, "Nguyen", "b@email.com");

        when(this.userRepository.existsByEmail(userInp2.getEmail())).thenReturn(true);

        // Act: Gọi phương thức cần test
        Exception ex = assertThrows(IllegalArgumentException.class, () -> {
            this.userService.createUser(userInp2);
        });

        // Assert: Kiểm tra kết quả trả về có đúng như mong đợi hay không
        assertEquals("Email already exists", ex.getMessage());
    }

    @Test
    public void fetchAllUser_shouldReturnUsers() {
        // Arrange: Chuẩn bị dữ liệu và thiết lập hành vi của mock
        User userOut2 = new User(1L, "Nguyen", "b@email.com");
        User userOut3 = new User(2L, "Thuan", "c@email.com");
        List<User> users = List.of(userOut2, userOut3);

        when(this.userRepository.findAll()).thenReturn(users);

        // Act: Gọi phương thức cần test
        List<User> result = userService.getAllUsers();

        // Assert: Kiểm tra kết quả trả về có đúng như mong đợi hay không
        assertEquals(2, result.size());
        assertEquals("Nguyen", result.get(0).getName());
        assertEquals("Thuan", result.get(1).getName());
        assertEquals("b@email.com", result.get(0).getEmail());
        assertEquals("c@email.com", result.get(1).getEmail());
    }

    // ======== Tests cho getDaysInMonth ========

    @Test
    public void getDaysInMonth_shouldReturn31_ForMonthsWith31Days() {
        // Arrange: Các tháng có 31 ngày
        int[] months31 = { 1, 3, 5, 7, 8, 10, 12 };
        int year = 2024;

        // Act & Assert: Kiểm tra từng tháng
        for (int month : months31) {
            int days = userService.getDaysInMonth(month, year);
            assertEquals(31, days, "Month " + month + " should have 31 days");
        }
    }

    @Test
    public void getDaysInMonth_shouldReturn30_ForMonthsWithWith30Days() {
        // Arrange: Các tháng có 30 ngày
        int[] months30 = { 4, 6, 9, 11 };
        int year = 2024;

        // Act & Assert: Kiểm tra từng tháng
        for (int month : months30) {
            int days = userService.getDaysInMonth(month, year);
            assertEquals(30, days, "Month " + month + " should have 30 days");
        }
    }

    @Test
    public void getDaysInMonth_shouldReturn29_ForFebruaryInLeapYear() {
        // Arrange: Năm nhuận (leap year)
        int year = 2024; // 2024 là năm nhuận
        int month = 2;

        // Act: Gọi hàm getDaysInMonth
        int days = userService.getDaysInMonth(month, year);

        // Assert: Kiểm tra kết quả trả về là 29
        assertEquals(29, days);
    }

    @Test
    public void getDaysInMonth_shouldReturn28_ForFebruaryInNonLeapYear() {
        // Arrange: Năm không phải năm nhuận
        int year = 2023; // 2023 không phải năm nhuận
        int month = 2;

        // Act: Gọi hàm getDaysInMonth
        int days = userService.getDaysInMonth(month, year);

        // Assert: Kiểm tra kết quả trả về là 28
        assertEquals(28, days);
    }

    @Test
    public void getDaysInMonth_shouldReturn29_ForFebruaryInYear2000() {
        // Arrange: Năm 2000 là năm nhuận (chia hết cho 400)
        int year = 2000;
        int month = 2;

        // Act: Gọi hàm getDaysInMonth
        int days = userService.getDaysInMonth(month, year);

        // Assert: Kiểm tra kết quả trả về là 29
        assertEquals(29, days);
    }

    @Test
    public void getDaysInMonth_shouldReturn28_ForFebruaryInYear1900() {
        // Arrange: Năm 1900 không phải năm nhuận (chia hết cho 100 nhưng không chia hết
        // cho
        // 400)
        int year = 1900;
        int month = 2;

        // Act: Gọi hàm getDaysInMonth
        int days = userService.getDaysInMonth(month, year);

        // Assert: Kiểm tra kết quả trả về là 28
        assertEquals(28, days);
    }

    @Test
    public void getDaysInMonth_shouldThrowException_ForInvalidMonth() {
        // Arrange: Tháng không hợp lệ (0, 13, -1, ...)
        int year = 2024;
        int[] invalidMonths = { 0, 13, -1, 100 };

        // Act & Assert: Kiểm tra từng tháng không hợp lệ
        for (int month : invalidMonths) {
            Exception ex = assertThrows(IllegalArgumentException.class, () -> {
                userService.getDaysInMonth(month, year);
            });
            assertEquals("Invalid month", ex.getMessage());
        }
    }

    // ======== Parameterized Tests (sử dụng @ParameterizedTest) ========

    @ParameterizedTest
    @CsvSource({
            "1, 31", // January
            "3, 31", // March
            "5, 31", // May
            "7, 31", // July
            "8, 31", // August
            "10, 31", // October
            "12, 31" // December
    })
    public void getDaysInMonth_ParameterizedTest_shouldReturn31_ForMonthsWith31Days(int month, int expected) {
        // Arrange
        int year = 2024;

        // Act
        int days = userService.getDaysInMonth(month, year);

        // Assert
        assertEquals(expected, days, "Month " + month + " should have " + expected + " days");
    }

    @ParameterizedTest
    @CsvSource({
            "4, 30", // April
            "6, 30", // June
            "9, 30", // September
            "11, 30" // November
    })
    public void getDaysInMonth_ParameterizedTest_shouldReturn30_ForMonthsWith30Days(int month, int expected) {
        // Arrange
        int year = 2024;

        // Act
        int days = userService.getDaysInMonth(month, year);

        // Assert
        assertEquals(expected, days, "Month " + month + " should have " + expected + " days");
    }

    @ParameterizedTest
    @CsvSource({
            "2, 2024, 29", // Leap year
            "2, 2023, 28", // Non-leap year
            "2, 2000, 29", // Leap year (divisible by 400)
            "2, 1900, 28" // Non-leap year (divisible by 100 but not 400)
    })
    public void getDaysInMonth_ParameterizedTest_shouldReturnCorrectDaysForFebruary(int month, int year, int expected) {
        // Act
        int days = userService.getDaysInMonth(month, year);

        // Assert
        assertEquals(expected, days, "February in year " + year + " should have " + expected + " days");
    }

    @ParameterizedTest
    @CsvSource({
            "0", // Invalid: 0
            "13", // Invalid: 13
            "-1", // Invalid: -1
            "100" // Invalid: 100
    })
    public void getDaysInMonth_ParameterizedTest_shouldThrowException_ForInvalidMonths(int month) {
        // Arrange
        int year = 2024;

        // Act & Assert
        Exception ex = assertThrows(IllegalArgumentException.class, () -> {
            userService.getDaysInMonth(month, year);
        });
        assertEquals("Invalid month", ex.getMessage());
    }
}
