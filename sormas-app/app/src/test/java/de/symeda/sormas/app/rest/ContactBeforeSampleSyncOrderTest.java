package de.symeda.sormas.app.rest;

import static org.junit.Assert.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.junit.Test;

// Samples resolve their contact while being stored, so contacts must sync first
public class ContactBeforeSampleSyncOrderTest {

	private static final String SYNC = "src/main/java/de/symeda/sormas/app/rest/SynchronizeDataAsync.java";
	private static final String DIALOG = "src/main/java/de/symeda/sormas/app/component/dialog/SynchronizationDialog.java";
	private static final String CONTACT_ENTRY = "(ContactDto.class, Strings.entityContacts";
	private static final String SAMPLE_ENTRY = "(SampleDto.class, Strings.entitySamples";

	@Test
	public void contactsArePushedBeforeSamples() throws IOException {
		assertBefore(SYNC, "pushNewData", "new ContactDtoHelper().pushEntities", "new SampleDtoHelper().pushEntities");
	}

	@Test
	public void contactsArePulledBeforeSamplesWhenSynchronizingChanges() throws IOException {
		assertBefore(SYNC, "synchronizeChangedData", "contactDtoHelper.pullAndPushEntities", "sampleDtoHelper.pullAndPushEntities");
		assertBefore(SYNC, "synchronizeChangedData", "contactDtoHelper.pullEntities", "sampleDtoHelper.pullEntities");
	}

	@Test
	public void contactsAreRepulledBeforeSamples() throws IOException {
		assertBefore(SYNC, "repullData", "contactDtoHelper.repullEntities", "sampleDtoHelper.repullEntities");
	}

	@Test
	public void missingContactsArePulledBeforeSamplesAndDeletedAfterThem() throws IOException {
		String method = "pushNewPullMissingAndDeleteInvalidData";
		assertBefore(SYNC, method, "new ContactDtoHelper().pullMissing", "new SampleDtoHelper().pullMissing");
		assertBefore(SYNC, method, "getSampleDao().deleteInvalid", "getContactDao().deleteInvalid");
	}

	@Test
	public void progressItemsListContactsBeforeSamples() throws IOException {
		for (String method : new String[] {
			"showPushNewProgressItems",
			"showRepullProgressItems",
			"showSynchronizeProgressItems",
			"showPullModifiedProgressItems",
			"showClearUpProgressItems" }) {
			assertBefore(DIALOG, method, CONTACT_ENTRY, SAMPLE_ENTRY);
		}
	}

	private static void assertBefore(String file, String method, String first, String second) throws IOException {
		String body = withoutWhitespace(methodBody(file, method));
		int firstIndex = body.indexOf(withoutWhitespace(first));
		int secondIndex = body.indexOf(withoutWhitespace(second));
		assertTrue(method + " lacks " + first, firstIndex >= 0);
		assertTrue(method + " lacks " + second, secondIndex >= 0);
		assertTrue(method + ": " + first + " must come before " + second, firstIndex < secondIndex);
	}

	private static String withoutWhitespace(String text) {
		return text.replaceAll("\\s+", "");
	}

	private static String methodBody(String file, String method) throws IOException {
		String source = new String(Files.readAllBytes(Paths.get(file)), StandardCharsets.UTF_8);
		Matcher start = Pattern.compile("\\n\\t(?:private|public|protected) [^\\n]*\\b" + method + "\\(").matcher(source);
		assertTrue(method + " not found in " + file, start.find());
		int end = source.indexOf("\n\t}\n", start.end());
		return source.substring(start.end(), end);
	}
}
