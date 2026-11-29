package com.digitalasset.user.controller;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import com.digitalasset.user.dto.UserResponse;
import com.digitalasset.user.entity.User;
import com.digitalasset.user.service.UserService;
@RestController @RequestMapping("/api/users")
public class UserController {
    private final UserService service;
    public UserController(UserService service) { this.service=service; }
    public record UserRequest(@NotBlank @Size(min=3,max=80) String username, @NotBlank @Size(min=8,max=100) String password) {}
    private UserResponse response(User u) { return new UserResponse(u.getId(),u.getUsername()); }
    @PostMapping @ResponseStatus(HttpStatus.CREATED) public UserResponse create(@Valid @RequestBody UserRequest r) { User u=new User(); u.setUsername(r.username()); u.setPassword(r.password()); return response(service.createUser(u)); }
    @GetMapping public List<UserResponse> all() { return service.getAllUsers().stream().map(this::response).toList(); }
    @GetMapping("/{id}") public UserResponse one(@PathVariable Long id) { return response(service.getUserById(id)); }
    @GetMapping("/by-username/{username}") public UserResponse byUsername(@PathVariable String username) { return response(service.getUserByUsername(username)); }
    @PutMapping("/{id}") public UserResponse update(@PathVariable Long id,@Valid @RequestBody UserRequest r) { User u=new User(); u.setUsername(r.username()); u.setPassword(r.password()); return response(service.updateUser(id,u)); }
    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void delete(@PathVariable Long id) { service.deleteUser(id); }
}
