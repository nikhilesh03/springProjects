package library.service;

import library.model.Users;
import library.repository.UserRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class UserService {

    @Autowired
    private UserRepository userRepo;

    public void registerUser(String name, String email) {
        try {
            if (findDuplicateUsers(email)) {
                log.info("User is already registered");
                return;
            }
            Users users = new Users();
            users.setName(name);
            users.setEmail(email);

            userRepo.save(users);
        } catch (Exception e) {
            log.error("Error registering user: {}", String.valueOf(e));
        }
    }

    public boolean findDuplicateUsers(String email) {
        return userRepo.findByEmail(email).isPresent();
    }
}
