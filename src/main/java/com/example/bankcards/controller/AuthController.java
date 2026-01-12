// package com.example.bankcards.controller;

// import com.example.bankcards.dto.AuthRequest;
// import com.example.bankcards.dto.AuthResponse;
// import com.example.bankcards.entity.User;
// import com.example.bankcards.service.UserService;
// import com.example.bankcards.security.JwtTokenProvider;
// import lombok.RequiredArgsConstructor;
// import org.springframework.http.ResponseEntity;
// import org.springframework.security.authentication.AuthenticationManager;
// import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
// import org.springframework.security.core.AuthenticationException;
// import org.springframework.web.bind.annotation.*;

// import jakarta.validation.Valid;

// @RestController
// @RequestMapping("/auth")
// @RequiredArgsConstructor
// public class AuthController {

//     private final AuthenticationManager authenticationManager;
//     private final JwtTokenProvider jwtTokenProvider;
//     private final UserService userService;

//     @PostMapping("/login")
//     public ResponseEntity<AuthResponse> login(@Valid @RequestBody AuthRequest request) {
//         try {
//             // Аутентификация пользователя
//             authenticationManager.authenticate(
//                     new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
//             );

//             // Получаем пользователя из базы
//             User user = userService.findByUsername(request.getUsername())
//                     .orElseThrow(() -> new RuntimeException("Пользователь не найден"));

//             // Генерируем JWT токен
//             String token = jwtTokenProvider.createToken(user.getUsername(), user.getRole().name());

//             return ResponseEntity.ok(new AuthResponse(token));
//         } catch (AuthenticationException e) {
//             // Возврат ошибки при неверном логине/пароле
//             return ResponseEntity.status(401)
//                     .body(new AuthResponse("Неверный логин или пароль"));
//         }
//     }
// }
package com.example.bankcards.controller;

import com.example.bankcards.security.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider jwtTokenProvider;

    @PostMapping("/login")
    public String login(@RequestBody AuthRequest request) {
        Authentication authentication = authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
        );
        return jwtTokenProvider.generateToken(authentication);
    }

    // DTO для входа
    public static class AuthRequest {
        private String username;
        private String password;

        public String getUsername() { return username; }
        public void setUsername(String username) { this.username = username; }
        public String getPassword() { return password; }
        public void setPassword(String password) { this.password = password; }
    }
}
