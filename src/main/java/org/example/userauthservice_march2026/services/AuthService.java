package org.example.userauthservice_march2026.services;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtParser;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.MacAlgorithm;
import org.antlr.v4.runtime.misc.Pair;
import org.example.userauthservice_march2026.models.Role;
import org.example.userauthservice_march2026.models.Session;
import org.example.userauthservice_march2026.models.State;
import org.example.userauthservice_march2026.models.User;
import org.example.userauthservice_march2026.repos.RoleRepo;
import org.example.userauthservice_march2026.repos.SessionRepo;
import org.example.userauthservice_march2026.repos.UserRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.*;

@Service
public class AuthService {

    @Autowired
    private UserRepo userRepo;

    @Autowired
    private RoleRepo roleRepo;

    @Autowired
    private BCryptPasswordEncoder bCryptPasswordEncoder;

    @Autowired
    private SessionRepo sessionRepo;

    @Autowired
    private SecretKey secretKey;

    public User signup(String name,
    String emailId,
    String password,
    String phoneNumber) {
        Optional<User> userOptional = userRepo.findByEmailId(emailId);
        if(userOptional.isPresent()) {
            throw new RuntimeException("Please try out different emailId");
        }

        User user = new User();
        user.setEmailId(emailId);
        user.setCreatedAt(new Date());
        user.setName(name);
        user.setState(State.ACTIVE);
       // user.setPassword(password);
        user.setPassword(bCryptPasswordEncoder.encode(password));
        user.setPhoneNumber(phoneNumber);


        //Check and assign role
        Role role = null;
        Optional<Role> roleOptional = roleRepo.findRoleByValue("NON_ADMIN");
        if (roleOptional.isEmpty()) {
           role = new Role();
           role.setState(State.ACTIVE);
           role.setCreatedAt(new Date());
           role.setValue("NON_ADMIN");
           roleRepo.save(role);
        } else {
            role = roleOptional.get();
        }
        List<Role> roles = new ArrayList<>();
        roles.add(role);
        user.setRoles(roles);

        return userRepo.save(user);
    }


    public Pair<User,String> login(String email, String password) {
        Optional<User> userOptional = userRepo.findByEmailId(email);
        if(userOptional.isEmpty()) {
            throw new RuntimeException("Please signup first");
        }

        User user = userOptional.get();

        if(!bCryptPasswordEncoder.matches(password, user.getPassword())) {
            throw new RuntimeException("Password incorrect");
        }

        //Generate token
        Map<String,Object> payload = new HashMap<>();
        payload.put("userId",user.getId());
        List<String> roleStrings = new ArrayList<>();
        for(Role role : user.getRoles()) {
            roleStrings.add(role.getValue());
        }
        payload.put("permissions",roleStrings);
        Long currentTimeInMillis = System.currentTimeMillis();
        payload.put("iat",currentTimeInMillis);
        payload.put("exp",currentTimeInMillis+100000);
        payload.put("issued_by","scaler");


        String token = Jwts.builder().claims(payload).signWith(secretKey).compact();

        Session session = new Session();
        session.setCreatedAt(new Date());
        session.setToken(token);
        session.setState(State.ACTIVE);
        session.setUser(user);
        sessionRepo.save(session);

        return new Pair<>(user,token);
    }


    public Boolean validateToken(String token) {
        Optional<Session> optionalSession = sessionRepo.findByToken(token);
        if (optionalSession.isEmpty()) {
            return  false;
        }

        JwtParser jwtParser = Jwts.parser().verifyWith(secretKey).build();
        Claims claims = jwtParser.parseSignedClaims(token).getPayload();

        Long expiry = (Long)claims.get("exp");
        Long currentTime = System.currentTimeMillis();
        System.out.println("expiry = "+expiry);
        System.out.println("current Time ="+currentTime);
        if (currentTime > expiry) {
            Session session = optionalSession.get();
            session.setState(State.INACTIVE);
            sessionRepo.save(session);
            return false;
        }

        return true;
    }
}


//"password" = "anurag"
//"bcyptencoded("anurag") = "something"
// bcryptencoded("anuragkhanna") = "somethingelse"
//matches("anuragkhanna","something")