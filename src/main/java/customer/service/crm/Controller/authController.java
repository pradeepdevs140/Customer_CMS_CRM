package customer.service.crm.Controller;

import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.annotation.CurrentSecurityContext;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import customer.service.crm.Service.AppUserDetailService;
import customer.service.crm.Service.ProfileService;
import customer.service.crm.io.AuthRequest;
import customer.service.crm.io.ResetPasswordRequest;
import customer.service.crm.util.JwtUtil;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;

@RestController
public class authController {

    @Autowired
    private AppUserDetailService appUserDetails;

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JwtUtil jwtUtil;
    
    @Autowired
    private ProfileService profileService;

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody AuthRequest request, HttpServletResponse response) {
        try {
            authenticate(request.getEmail(), request.getPassword());

            UserDetails userDetails = appUserDetails.loadUserByUsername(request.getEmail());

            // Generate JWT Token
            String token = jwtUtil.generateToken(userDetails);

            // Create HttpOnly Cookie
            Cookie cookie = new Cookie("jwt", token);
            cookie.setHttpOnly(true);
            cookie.setSecure(false); // set true for https
            cookie.setPath("/");
            cookie.setMaxAge(10 * 60 * 60); // 10 hours

            // Add cookie to response
            response.addCookie(cookie);

            // Response Body
            Map<String, Object> success = new HashMap<>();
            success.put("error", false);
            success.put("message", "Login successful");
            success.put("token", token);
            success.put("email", userDetails.getUsername());

            return ResponseEntity.ok(success);

        } catch (BadCredentialsException e) {
            Map<String, Object> error = new HashMap<>();
            error.put("error", true);
            error.put("message", "Invalid email or password");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(error);

        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("error", true);
            error.put("message", "Something went wrong: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    private void authenticate(String email, String password) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(email, password)
        );
    }
    @GetMapping("/is-authenticated")
    private ResponseEntity<Boolean> isAuthenticated(@CurrentSecurityContext(expression="authentication?.name") String email){
    	return ResponseEntity.ok(email!=null);
    }
    
    @PostMapping("/send-reset-otp")
    public void sendResetOtp(@RequestParam String email) {
    	try {
    		profileService.sendResetOtp(email);    	}
    	catch(Exception e) {
    		throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
    	}
    }
    @PostMapping("/reset-password")
    public void ResetPassword(@RequestBody ResetPasswordRequest request) {
    	try {
    		profileService.resetPassword(request.getEmail(), request.getOtp(), request.getNewPassword());
    	}
    	catch(Exception e) {
    		throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
    	}
    }
    @PostMapping("/send-otp")
    public void sendverifyOTP(@CurrentSecurityContext(expression ="authentication?.name") String email) {
    	try {
    		profileService.sendOtp(email);	
    	}
    	catch(Exception e) {
    		throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
    	}
    }
    @PostMapping("verify-otp")
    public void verifyEmail(@RequestBody Map<String, Object> request , @CurrentSecurityContext(expression="authentication?.name") String email) {
    	if(request.get("otp").toString()==null) {
    		throw new ResponseStatusException(HttpStatus.BAD_REQUEST , "Missing Details");
    	}
    	try {
    		profileService.verfiyOtp(email, request.get("otp").toString());
    	}
    	catch(Exception e) {
    		throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
    	}
    }
    
    
}
