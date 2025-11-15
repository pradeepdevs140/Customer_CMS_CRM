package customer.service.crm.Service;

import customer.service.crm.io.ProfileRequest;
import customer.service.crm.io.ProfileResponse;

public interface ProfileServiceImp {

	public  ProfileResponse createProfile(ProfileRequest request);
ProfileResponse 	getProfile(String email);
void sendResetOtp(String email);
void resetPassword(String email , String otp , String newPassword);
void sendOtp(String email);
void verfiyOtp(String email, String otp);
}
