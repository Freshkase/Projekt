package datenbank;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import datenbank.RoleUtil.Role;

class RoleUtilTest {

	@Test
	void detectsAllFourRolesCorrectly() {
		assertEquals(Role.PPA, RoleUtil.detectRole("p.mueller"));
		assertEquals(Role.PROFESSOR, RoleUtil.detectRole("max.mustermann"));
		assertEquals(Role.SEKRETARIAT, RoleUtil.detectRole("studien-sekretariat"));
		assertEquals(Role.STUDENT, RoleUtil.detectRole("22mulu1bwi"));
	}

	@Test
	void stripsHftDomainAutomatically() {
		assertEquals("max.mustermann", RoleUtil.normalizeLoginName("  max.mustermann@hft-stuttgart.de  "));
		assertEquals(Role.PROFESSOR, RoleUtil.detectRole("max.mustermann@hft-stuttgart.de"));
		assertEquals(Role.PPA, RoleUtil.detectRole("p.mueller@HFT-STUTTGART.DE"));
	}

	@Test
	void handlesShortEmptyAndInvalidInputsWithoutCrashing() {
		assertEquals(Role.INVALID, RoleUtil.detectRole(null));
		assertEquals(Role.INVALID, RoleUtil.detectRole(""));
		assertEquals(Role.INVALID, RoleUtil.detectRole("   "));
		assertEquals(Role.INVALID, RoleUtil.detectRole("max@other-domain.de"));
		assertEquals(Role.STUDENT, RoleUtil.detectRole("a"));
	}
}
