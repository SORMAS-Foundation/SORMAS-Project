package de.symeda.sormas.ui.samples.components;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import de.symeda.sormas.api.i18n.Captions;
import de.symeda.sormas.api.i18n.I18nProperties;
import de.symeda.sormas.api.sample.PathogenTestDto;
import de.symeda.sormas.api.sample.PathogenTestType;
import de.symeda.sormas.ui.AbstractUiBeanTest;
import de.symeda.sormas.ui.samples.events.TestTypeChangedEvent;
import de.symeda.sormas.ui.utils.FormEventBus;

class ResultTextComponentTest extends AbstractUiBeanTest {

	private final FormEventBus eventBus = new FormEventBus();

	@Test
	void gramStainCaptionAppendsValue() {
		ResultTextComponent component = new ResultTextComponent(eventBus);

		eventBus.fire(new TestTypeChangedEvent(PathogenTestType.GRAM_STAIN));

		assertEquals(I18nProperties.getCaption(Captions.PathogenTest_testResultText_GRAM_STAIN), component.resultTextField().getCaption());
	}

	@Test
	void otherTypesKeepDefaultCaption() {
		ResultTextComponent component = new ResultTextComponent(eventBus);
		eventBus.fire(new TestTypeChangedEvent(PathogenTestType.GRAM_STAIN));

		eventBus.fire(new TestTypeChangedEvent(PathogenTestType.MICROSCOPY));

		assertEquals(
			I18nProperties.getPrefixCaption(PathogenTestDto.I18N_PREFIX, PathogenTestDto.TEST_RESULT_TEXT),
			component.resultTextField().getCaption());
	}
}
