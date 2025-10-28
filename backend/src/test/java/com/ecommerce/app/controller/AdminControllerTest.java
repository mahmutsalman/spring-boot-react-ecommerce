package com.ecommerce.app.controller;

import com.ecommerce.app.dto.DeleteResponse;
import com.ecommerce.app.dto.InvalidateTokensResponse;
import com.ecommerce.app.dto.ProductRequest;
import com.ecommerce.app.dto.ProductResponse;
import com.ecommerce.app.dto.UserResponse;
import com.ecommerce.app.entity.User;
import com.ecommerce.app.entity.Role;
import com.ecommerce.app.exception.InvalidInputException;
import com.ecommerce.app.repository.UserRepository;
import com.ecommerce.app.security.JwtAuthenticationFilter;
import com.ecommerce.app.security.JwtUtil;
import com.ecommerce.app.service.ProductService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Integration tests for AdminController.
 * Tests ADMIN-only REST API endpoints with role-based access control.
 *
 * Note: @PreAuthorize role-based authorization (403 Forbidden for USER role)
 * requires full Spring Security context and is tested in integration tests.
 * These unit tests focus on functional behavior with proper ADMIN credentials.
 */
@WebMvcTest(value = AdminController.class,
    excludeFilters = @ComponentScan.Filter(type = FilterType.ASSIGNABLE_TYPE,
        classes = {JwtAuthenticationFilter.class}))
@AutoConfigureMockMvc
@DisplayName("AdminController Integration Tests")
class AdminControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private UserRepository userRepository;

    @MockBean
    private ProductService productService;

    @MockBean
    private JwtUtil jwtUtil;

    private User testUser;
    private User adminUser;
    private UserResponse userResponse;
    private ProductResponse productResponse;
    private ProductRequest productRequest;

    @BeforeEach
    void setUp() {
        LocalDateTime now = LocalDateTime.now();

        // Setup test user
        testUser = new User();
        testUser.setId(1L);
        testUser.setUsername("testuser");
        testUser.setEmail("test@example.com");
        testUser.setRole(Role.USER);
        testUser.setActive(true);
        testUser.setCreatedAt(now);
        testUser.setUpdatedAt(now);

        // Setup admin user
        adminUser = new User();
        adminUser.setId(2L);
        adminUser.setUsername("admin");
        adminUser.setEmail("admin@example.com");
        adminUser.setRole(Role.ADMIN);
        adminUser.setActive(true);
        adminUser.setCreatedAt(now);
        adminUser.setUpdatedAt(now);

        // Setup user response
        userResponse = new UserResponse(
            1L, "testuser", "test@example.com", "USER", true, now, now
        );

        // Setup product response
        productResponse = new ProductResponse(
            1L, "Laptop", "High performance laptop",
            new BigDecimal("999.99"), 50, "Electronics",
            "Dell", "laptop.jpg", true, now, now
        );

        // Setup product request
        productRequest = new ProductRequest();
        productRequest.setName("Laptop");
        productRequest.setDescription("High performance laptop");
        productRequest.setPrice(new BigDecimal("999.99"));
        productRequest.setStockQuantity(50);
        productRequest.setCategory("Electronics");
        productRequest.setBrand("Dell");
        productRequest.setImageUrl("laptop.jpg");
    }

    @Nested
    @DisplayName("GET /api/admin/debug-auth - Debug Authentication")
    class DebugAuthTests {

        @Test
        @WithMockUser(username = "admin@example.com", roles = {"ADMIN"})
        @DisplayName("Should return authentication details for authenticated user")
        void shouldReturnAuthenticationDetails() throws Exception {
            mockMvc.perform(get("/api/admin/debug-auth")
                    .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("admin@example.com"))
                .andExpect(jsonPath("$.authenticated").value(true))
                .andExpect(jsonPath("$.authorities").isArray());
        }
    }

    @Nested
    @DisplayName("GET /api/admin/admin-only - Admin Only Endpoint")
    class AdminOnlyTests {

        @Test
        @WithMockUser(username = "admin@example.com", roles = {"ADMIN"})
        @DisplayName("Should allow ADMIN access")
        void shouldAllowAdminAccess() throws Exception {
            mockMvc.perform(get("/api/admin/admin-only")
                    .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").exists())
                .andExpect(jsonPath("$.role").value("ADMIN"));
        }

        // Note: 403 Forbidden tests for USER role require full Security context
        // and are tested in integration tests (Phase 5)

        @Test
        @DisplayName("Should return 401 when not authenticated")
        void shouldReturn401WhenNotAuthenticated() throws Exception {
            mockMvc.perform(get("/api/admin/admin-only")
                    .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isUnauthorized());
        }
    }

    @Nested
    @DisplayName("GET /api/admin/users - Get All Users")
    class GetAllUsersTests {

        @Test
        @WithMockUser(username = "admin@example.com", roles = {"ADMIN"})
        @DisplayName("Should return all users for ADMIN")
        void shouldReturnAllUsers() throws Exception {
            // Given
            when(userRepository.findAll()).thenReturn(Arrays.asList(testUser, adminUser));

            // When/Then
            mockMvc.perform(get("/api/admin/users")
                    .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].id").value(1L))
                .andExpect(jsonPath("$[0].username").value("testuser"))
                .andExpect(jsonPath("$[0].email").value("test@example.com"))
                .andExpect(jsonPath("$[1].id").value(2L))
                .andExpect(jsonPath("$[1].username").value("admin"));
        }

        // Note: 403 tests for USER role tested in integration tests (Phase 5)
    }

    @Nested
    @DisplayName("DELETE /api/admin/users/{id} - Delete User")
    class DeleteUserTests {

        @Test
        @WithMockUser(username = "admin@example.com", roles = {"ADMIN"})
        @DisplayName("Should delete user successfully")
        void shouldDeleteUserSuccessfully() throws Exception {
            // Given
            when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
            doNothing().when(userRepository).deleteById(1L);

            // When/Then
            mockMvc.perform(delete("/api/admin/users/1")
                    .with(csrf())
                    .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.message").exists())
                .andExpect(jsonPath("$.deleted").value(true));

            verify(userRepository).deleteById(1L);
        }

        @Test
        @WithMockUser(username = "admin@example.com", roles = {"ADMIN"})
        @DisplayName("Should return 500 when user not found")
        void shouldReturn500WhenUserNotFound() throws Exception {
            // Given
            when(userRepository.findById(999L)).thenReturn(Optional.empty());

            // When/Then
            mockMvc.perform(delete("/api/admin/users/999")
                    .with(csrf())
                    .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().is5xxServerError());
        }

        // Note: 403 tests for USER role tested in integration tests (Phase 5)
    }

    @Nested
    @DisplayName("GET /api/admin/products - Get All Products")
    class GetAllProductsTests {

        @Test
        @WithMockUser(username = "admin@example.com", roles = {"ADMIN"})
        @DisplayName("Should return all products including inactive")
        void shouldReturnAllProducts() throws Exception {
            // Given
            when(productService.getAllProducts()).thenReturn(Arrays.asList(productResponse));

            // When/Then
            mockMvc.perform(get("/api/admin/products")
                    .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id").value(1L))
                .andExpect(jsonPath("$[0].name").value("Laptop"));
        }

        // Note: 403 tests for USER role tested in integration tests (Phase 5)
    }

    @Nested
    @DisplayName("POST /api/admin/products - Create Product")
    class CreateProductTests {

        @Test
        @WithMockUser(username = "admin@example.com", roles = {"ADMIN"})
        @DisplayName("Should create product successfully")
        void shouldCreateProductSuccessfully() throws Exception {
            // Given
            when(productService.createProduct(any(ProductRequest.class))).thenReturn(productResponse);

            // When/Then
            mockMvc.perform(post("/api/admin/products")
                    .with(csrf())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(productRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.name").value("Laptop"));
        }

        @Test
        @WithMockUser(username = "admin@example.com", roles = {"ADMIN"})
        @DisplayName("Should return 400 when validation fails")
        void shouldReturn400WhenValidationFails() throws Exception {
            // Given
            when(productService.createProduct(any(ProductRequest.class)))
                .thenThrow(new InvalidInputException("Product name is required"));

            // When/Then
            mockMvc.perform(post("/api/admin/products")
                    .with(csrf())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(productRequest)))
                .andExpect(status().isBadRequest());
        }

        // Note: 403 tests for USER role tested in integration tests (Phase 5)
    }

    @Nested
    @DisplayName("PUT /api/admin/products/{id} - Update Product")
    class UpdateProductTests {

        @Test
        @WithMockUser(username = "admin@example.com", roles = {"ADMIN"})
        @DisplayName("Should update product successfully")
        void shouldUpdateProductSuccessfully() throws Exception {
            // Given
            when(productService.updateProduct(eq(1L), any(ProductRequest.class))).thenReturn(productResponse);

            // When/Then
            mockMvc.perform(put("/api/admin/products/1")
                    .with(csrf())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(productRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.name").value("Laptop"));
        }

        @Test
        @WithMockUser(username = "admin@example.com", roles = {"ADMIN"})
        @DisplayName("Should return 500 when product not found")
        void shouldReturn500WhenProductNotFound() throws Exception {
            // Given
            when(productService.updateProduct(eq(999L), any(ProductRequest.class)))
                .thenThrow(new RuntimeException("Product not found"));

            // When/Then
            mockMvc.perform(put("/api/admin/products/999")
                    .with(csrf())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(productRequest)))
                .andExpect(status().is5xxServerError());
        }

        // Note: 403 tests for USER role tested in integration tests (Phase 5)
    }

    @Nested
    @DisplayName("DELETE /api/admin/products/{id} - Delete Product")
    class DeleteProductTests {

        @Test
        @WithMockUser(username = "admin@example.com", roles = {"ADMIN"})
        @DisplayName("Should soft delete product successfully")
        void shouldSoftDeleteProductSuccessfully() throws Exception {
            // Given
            when(productService.getProductById(1L)).thenReturn(productResponse);
            doNothing().when(productService).deleteProduct(1L);

            // When/Then
            mockMvc.perform(delete("/api/admin/products/1")
                    .with(csrf())
                    .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.message").exists())
                .andExpect(jsonPath("$.deleted").value(true));

            verify(productService).deleteProduct(1L);
        }

        @Test
        @WithMockUser(username = "admin@example.com", roles = {"ADMIN"})
        @DisplayName("Should return 500 when product not found")
        void shouldReturn500WhenProductNotFound() throws Exception {
            // Given
            when(productService.getProductById(999L))
                .thenThrow(new RuntimeException("Product not found"));

            // When/Then
            mockMvc.perform(delete("/api/admin/products/999")
                    .with(csrf())
                    .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().is5xxServerError());
        }

        // Note: 403 tests for USER role tested in integration tests (Phase 5)
    }

    @Nested
    @DisplayName("POST /api/admin/invalidate-all-tokens - Invalidate Tokens")
    class InvalidateTokensTests {

        @Test
        @WithMockUser(username = "admin@example.com", roles = {"ADMIN"})
        @DisplayName("Should invalidate all tokens successfully")
        void shouldInvalidateAllTokens() throws Exception {
            // Given
            doNothing().when(jwtUtil).invalidateAllTokens();

            // When/Then
            mockMvc.perform(post("/api/admin/invalidate-all-tokens")
                    .with(csrf())
                    .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").exists())
                .andExpect(jsonPath("$.invalidatedAt").exists())
                .andExpect(jsonPath("$.success").value(true));

            verify(jwtUtil).invalidateAllTokens();
        }

        // Note: 403 tests for USER role tested in integration tests (Phase 5)
    }
}
