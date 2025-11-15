package customer.service.crm.io;

import jakarta.validation.constraints.NotBlank;

public class ResetPasswordRequest {

	public ResetPasswordRequest(@NotBlank(message = "Email is required") String email,
			@NotBlank(message = "OTP is required") String otp,
			@NotBlank(message = "NewPassword is required") String newPassword) {
		super();
		this.email = email;
		this.otp = otp;
		this.newPassword = newPassword;
	}
	public ResetPasswordRequest() {
		
	}
	public String getEmail() {
		return email;
	}
	public void setEmail(String email) {
		this.email = email;
	}
	public String getOtp() {
		return otp;
	}
	public void setOtp(String otp) {
		this.otp = otp;
	}
	public String getNewPassword() {
		return newPassword;
	}
	public void setNewPassword(String newPassword) {
		this.newPassword = newPassword;
	}
	@NotBlank(message="Email is required")
	private String email;
	@NotBlank(message="OTP is required")
	private String otp;
	@NotBlank(message="NewPassword is required")
	private String newPassword;
}
