package customer.service.crm.Service;

import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import customer.service.crm.Entity.UserEntity;
import customer.service.crm.Repository.UserRepository;
import customer.service.crm.io.ProfileRequest;
import customer.service.crm.io.ProfileResponse;

@Service
public class ProfileService implements ProfileServiceImp {

    @Autowired
    private UserRepository userRepo;

    @Autowired
    private PasswordEncoder passwordEncoder;   // << IMPORTANT

    @Autowired
    private EmailService emailService;
    @Override
    public ProfileResponse createProfile(ProfileRequest request) {

        UserEntity newProfile = convertToUserEntity(request);

        if (!userRepo.existsByEmail(request.getEmail())) {
            newProfile = userRepo.save(newProfile);
            return convertToProfileResponse(newProfile);
        }

        throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already exist");
    }

	@Override
	public ProfileResponse getProfile(String email) {
		// TODO Auto-generated method stub
	UserEntity existingUser=	userRepo.findByEmail(email).orElseThrow(()-> new RuntimeException("User not found" +email));
	
	return convertToProfileResponse(existingUser);
		}
    private ProfileResponse convertToProfileResponse(UserEntity newProfile) {
        ProfileResponse response = new ProfileResponse();
        response.setUserId(newProfile.getUserId());
        response.setName(newProfile.getName());
        response.setEmail(newProfile.getEmail());
        response.setAccountVerified(newProfile.isAccountVerified());
        return response;
    }

    private UserEntity convertToUserEntity(ProfileRequest request) {
        UserEntity userEntity = new UserEntity();

        userEntity.setUserId(UUID.randomUUID().toString());
        userEntity.setName(request.getName());
        userEntity.setEmail(request.getEmail());
        userEntity.setPassword(passwordEncoder.encode(request.getPassword())); // << FIXED
        userEntity.setAccountVerified(false);
        userEntity.setVerifyOTP(null);
        userEntity.setVerifyOtpExpireAt(0L);
        userEntity.setResetOtp(null);
        userEntity.setResetOtpExpireAt(0L);

        return userEntity;
    }

	@Override
	public void sendResetOtp(String email) {
		// TODO Auto-generated method stub
		UserEntity existingUser= userRepo.findByEmail(email).orElseThrow(()-> new RuntimeException("User Not Found"));
		//generte OTP
	String otp=	String.valueOf(ThreadLocalRandom.current().nextInt(100000, 1000000));
		//calculate expity date 15 mintues
	long expiryTime =	System.currentTimeMillis() +(15*60*1000);
	
	existingUser.setResetOtp(otp);
	existingUser.setResetOtpExpireAt(expiryTime);
	
	userRepo.save(existingUser);
	try {
		emailService.sendResetOtp(existingUser.getEmail(), otp);
	}
	catch(Exception ex) {
		throw new RuntimeException("Unable to send email");
	}
	}

	@Override
	public void resetPassword(String email, String otp, String newPassword)  {
		// TODO Auto-generated method stub
		UserEntity existingUser= userRepo.findByEmail(email)
				.orElseThrow(()-> new RuntimeException("User Not Found"));
		if(existingUser.getResetOtp()==null || !existingUser.getResetOtp().equals(otp)) {
			throw new RuntimeException("Invalid Otp");
		}
		if(existingUser.getResetOtpExpireAt()<System.currentTimeMillis()) {
			throw new RuntimeException("OTP Expired");
		}
		existingUser.setPassword(passwordEncoder.encode(newPassword));
		existingUser.setResetOtp(null);
		existingUser.setResetOtpExpireAt(0L);
		userRepo.save(existingUser);
	}

	@Override
	public void sendOtp(String email) {
		// TODO Auto-generated method stub
		UserEntity existingUser =userRepo.findByEmail(email)
				.orElseThrow(()-> new UsernameNotFoundException("User not Found"+email));
		if(existingUser.isAccountVerified()) {
			return;
		}
		String otp=	String.valueOf(ThreadLocalRandom.current().nextInt(100000, 1000000));
		//calculate expity date 24  hours
	long expiryTime =	System.currentTimeMillis() +(24*60*60*1000);
	existingUser.setVerifyOTP(otp);
	existingUser.setVerifyOtpExpireAt(expiryTime);
	userRepo.save(existingUser);
	try 
	{
	        emailService.sendOtp(email, otp);
	}
	catch(Exception e) {
		throw new RuntimeException("Unable to send Email");
	}
	}

	@Override
	public void verfiyOtp(String email, String otp) {
		// TODO Auto-generated method stub
		UserEntity existingUser =userRepo.findByEmail(email)
		.orElseThrow(()-> new RuntimeException("User not Found"+email));
		if(existingUser.getVerifyOTP() ==null || !existingUser.getVerifyOTP().equals(otp)) {
			throw new RuntimeException("Invalid OTP");
		}
		if(existingUser.getVerifyOtpExpireAt()<System.currentTimeMillis()) {
			throw new RuntimeException("OTP Expired");
		}
		existingUser.setAccountVerified(true);
		existingUser.setVerifyOTP(null);
		existingUser.setVerifyOtpExpireAt(0L);
		userRepo.save(existingUser);
	}



}
