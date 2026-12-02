package de.symeda.sormas.ui.person;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.util.Date;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import de.symeda.sormas.api.Disease;
import de.symeda.sormas.api.FacadeProvider;
import de.symeda.sormas.api.caze.CaseClassification;
import de.symeda.sormas.api.caze.CaseDataDto;
import de.symeda.sormas.api.caze.CaseOutcome;
import de.symeda.sormas.api.caze.InvestigationStatus;
import de.symeda.sormas.api.person.CauseOfDeath;
import de.symeda.sormas.api.person.PersonDto;
import de.symeda.sormas.api.person.PresentCondition;
import de.symeda.sormas.api.user.UserDto;
import de.symeda.sormas.backend.TestDataCreator;
import de.symeda.sormas.ui.AbstractUiBeanTest;

public class PersonControllerBackAliveTest extends AbstractUiBeanTest {

	private PersonController controller;
	private PersonDto person;
	private CaseDataDto currentCase;
	private CaseDataDto otherCase;

	@BeforeEach
	public void setUpDeceasedPersonWithTwoDeceasedCases() {
		controller = new PersonController();
		TestDataCreator.RDCF rdcf = creator.createRDCF();
		UserDto user = useNationalUserLogin();
		person = creator.createPerson("Back", "Alive");
		currentCase = createDeceasedCase(user, rdcf);
		otherCase = createDeceasedCase(user, rdcf);

		person = FacadeProvider.getPersonFacade().getByUuid(person.getUuid());
		person.setPresentCondition(PresentCondition.DEAD);
		person.setDeathDate(new Date());
		person.setCauseOfDeath(CauseOfDeath.EPIDEMIC_DISEASE);
		person.setCauseOfDeathDisease(Disease.GIARDIASIS);
		person = FacadeProvider.getPersonFacade().save(person);
	}

	private CaseDataDto createDeceasedCase(UserDto user, TestDataCreator.RDCF rdcf) {
		return creator.createCase(
			user.toReference(),
			person.toReference(),
			Disease.GIARDIASIS,
			CaseClassification.CONFIRMED,
			InvestigationStatus.PENDING,
			new Date(),
			rdcf,
			c -> {
				c.setOutcome(CaseOutcome.DECEASED);
				c.setOutcomeDate(new Date());
			});
	}

	private PersonDto editedBackToAlive() {
		PersonDto edited = FacadeProvider.getPersonFacade().getByUuid(person.getUuid());
		edited.setPresentCondition(PresentCondition.ALIVE);
		edited.setDeathDate(null);
		edited.setCauseOfDeath(null);
		edited.setCauseOfDeathDisease(null);
		return edited;
	}

	@Test
	public void testDeceasedCurrentCaseIsFoundWhenPersonIsBroughtBackAlive() {
		CaseDataDto found = controller.findDeceasedCaseOfPersonBroughtBackAlive(editedBackToAlive(), currentCase.getUuid());

		assertEquals(currentCase.getUuid(), found.getUuid());
	}

	@Test
	public void testNoConfirmationOutsideOfACaseOrWhenPersonStaysDeceased() {
		assertNull(controller.findDeceasedCaseOfPersonBroughtBackAlive(editedBackToAlive(), null));

		PersonDto stillDead = FacadeProvider.getPersonFacade().getByUuid(person.getUuid());
		assertNull(controller.findDeceasedCaseOfPersonBroughtBackAlive(stillDead, currentCase.getUuid()));
	}

	@Test
	public void testNoConfirmationWhenCurrentCaseIsNotDeceased() {
		CaseDataDto caze = FacadeProvider.getCaseFacade().getCaseDataByUuid(currentCase.getUuid());
		caze.setOutcome(CaseOutcome.RECOVERED);
		FacadeProvider.getCaseFacade().save(caze);

		assertNull(controller.findDeceasedCaseOfPersonBroughtBackAlive(editedBackToAlive(), currentCase.getUuid()));
	}

	@Test
	public void testConfirmingResetsOnlyTheCurrentCase() {
		FacadeProvider.getPersonFacade().save(editedBackToAlive());
		controller.resetDeceasedCaseOutcome(currentCase.getUuid());

		CaseDataDto current = FacadeProvider.getCaseFacade().getCaseDataByUuid(currentCase.getUuid());
		assertEquals(CaseOutcome.UNKNOWN, current.getOutcome());
		assertNull(current.getOutcomeDate());
		assertEquals(CaseOutcome.DECEASED, FacadeProvider.getCaseFacade().getCaseDataByUuid(otherCase.getUuid()).getOutcome());
		assertEquals(PresentCondition.ALIVE, FacadeProvider.getPersonFacade().getByUuid(person.getUuid()).getPresentCondition());
	}
}
