package codewithnathi.Catering.repository;

import codewithnathi.Catering.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

import java.util.List;

public interface UserRepository extends JpaRepository<User, Long> {

    /**
     * Finds a user by email address, matched case-insensitively.
     * <p>
     * Email is the login identifier and users naturally type it in mixed case, so
     * lookups must not depend on the exact casing stored at registration. Comparing
     * the lowercased column against the lowercased parameter keeps every caller
     * (login, registration duplicate check, forgot-password, OTP verification and
     * ownership checks) consistent without each one normalising the input.
     * </p>
     *
     * @param email the email address to look up (any casing)
     * @return the matching user, or empty if none exists
     */
    @Query("select u from User u where lower(u.email) = lower(:email)")
    Optional<User> findByEmail(@Param("email") String email);

    /**
     * Case-insensitive partial-match search over name OR surname.
     * Used by the admin client search.
     */
    List<User> findByNameContainingIgnoreCaseOrSurnameContainingIgnoreCase(String name, String surname);
}
