package com.digitalasset.user.service;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import com.digitalasset.user.entity.User;
import com.digitalasset.user.repository.UserRepository;
@Service
public class UserService {
    private final UserRepository repository; private final PasswordEncoder encoder;
    public UserService(UserRepository repository, PasswordEncoder encoder) { this.repository=repository; this.encoder=encoder; }
    public User createUser(User user) { if(repository.existsByUsername(user.getUsername())) throw new ResponseStatusException(HttpStatus.CONFLICT,"Username already exists"); user.setPassword(encoder.encode(user.getPassword())); user.setRole("USER"); return repository.save(user); }
    public List<User> getAllUsers() { return repository.findAll(); }
    public User getUserById(Long id) { return repository.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"User not found")); }
    public User getUserByUsername(String username) { return repository.findByUsername(username).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"User not found")); }
    public User updateUser(Long id, User input) { User u=getUserById(id); if(input.getUsername()!=null && !input.getUsername().isBlank()) u.setUsername(input.getUsername()); if(input.getPassword()!=null && !input.getPassword().isBlank()) u.setPassword(encoder.encode(input.getPassword())); return repository.save(u); }
    public void deleteUser(Long id) { User u=getUserById(id); repository.delete(u); }
}
