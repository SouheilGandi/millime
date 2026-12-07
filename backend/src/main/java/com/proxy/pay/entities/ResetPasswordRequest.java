package com.proxy.pay.entities;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ResetPasswordRequest {
	private String newPassword;
	private String oldPassword;
	private boolean temporaire;
	private boolean notifBySMS;
	private boolean notifByMAIL;

	private String pin;


}
