package com.digitalasset.user.auth;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import com.digitalasset.user.dto.LoginResponse;
import com.digitalasset.user.entity.User;
import com.digitalasset.user.repository.UserRepository;
import com.digitalasset.user.security.JwtService;
@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final UserRepository users; private final PasswordEncoder encoder; private final JwtService jwt;
    public AuthController(UserRepository users, PasswordEncoder encoder, JwtService jwt) { this.users=users; this.encoder=encoder; this.jwt=jwt; }
    public record RegisterRequest(@NotBlank @Size(min=3,max=80) String username, @NotBlank @Size(min=8,max=100) String password) {}
    public record LoginRequest(@NotBlank String username, @NotBlank String password) {}
    @PostMapping("/register") @ResponseStatus(HttpStatus.CREATED)
    public String register(@Valid @RequestBody RegisterRequest request) {
        if (users.existsByUsername(request.username())) throw new ResponseStatusException(HttpStatus.CONFLICT,"Username already exists");
        User user=new User(); user.setUsername(request.username()); user.setPassword(encoder.encode(request.password())); user.setRole("USER"); users.save(user);
        return "User registered successfully";
    }
    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest request) {
        User user=users.findByUsername(request.username()).orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Invalid username or password"));
        if (!encoder.matches(request.password(),user.getPassword())) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Invalid username or password");
        return new LoginResponse(jwt.generateToken(user.getUsername(),user.getRole()));
    }
}
