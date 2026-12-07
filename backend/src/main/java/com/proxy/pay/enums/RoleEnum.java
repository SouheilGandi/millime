package com.proxy.pay.enums;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public enum RoleEnum {

	ADMIN,
	AGENCE,
	AGENT,
	GUICHETIER,
	ADMINREFERENTIEL,
	CAISSIER,
	JURIDIQUE,
	USER,
	BACKOFFICE;
	/**
	 * get list of roleenum
	 */
	public static final List<String> getRoleNames() {
		return Stream.of(RoleEnum.values()).map(Enum::name).collect(Collectors.toList());
	}

}
