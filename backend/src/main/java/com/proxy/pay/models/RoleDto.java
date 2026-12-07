package com.proxy.pay.models;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class RoleDto {
	String id;
	String name;
	Boolean locked;
	public RoleDto(String name){
		this.name=name;
	}

}
