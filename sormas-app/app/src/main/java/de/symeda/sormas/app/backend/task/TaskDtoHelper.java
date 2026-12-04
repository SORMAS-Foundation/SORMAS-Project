/*
 * SORMAS® - Surveillance Outbreak Response Management & Analysis System
 * Copyright © 2016-2018 Helmholtz-Zentrum für Infektionsforschung GmbH (HZI)
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 * You should have received a copy of the GNU General Public License
 * along with this program. If not, see <https://www.gnu.org/licenses/>.
 */

package de.symeda.sormas.app.backend.task;

import java.util.List;
import java.util.stream.Collectors;

import de.symeda.sormas.api.PostResponse;
import de.symeda.sormas.api.task.TaskDto;
import de.symeda.sormas.api.travelentry.TravelEntryReferenceDto;
import de.symeda.sormas.api.user.UserReferenceDto;
import de.symeda.sormas.app.backend.caze.Case;
import de.symeda.sormas.app.backend.caze.CaseDtoHelper;
import de.symeda.sormas.app.backend.common.AdoDtoHelper;
import de.symeda.sormas.app.backend.common.DatabaseHelper;
import de.symeda.sormas.app.backend.contact.Contact;
import de.symeda.sormas.app.backend.contact.ContactDtoHelper;
import de.symeda.sormas.app.backend.environment.Environment;
import de.symeda.sormas.app.backend.environment.EnvironmentDtoHelper;
import de.symeda.sormas.app.backend.event.Event;
import de.symeda.sormas.app.backend.event.EventDtoHelper;
import de.symeda.sormas.app.backend.user.User;
import de.symeda.sormas.app.backend.user.UserDtoHelper;
import de.symeda.sormas.app.rest.NoConnectionException;
import de.symeda.sormas.app.rest.RetroProvider;
import retrofit2.Call;

/**
 * Created by Stefan Szczesny on 24.10.2016.
 */
public class TaskDtoHelper extends AdoDtoHelper<Task, TaskDto> {

	@Override
	protected Class<Task> getAdoClass() {
		return Task.class;
	}

	@Override
	protected Class<TaskDto> getDtoClass() {
		return TaskDto.class;
	}

	@Override
	protected Call<List<TaskDto>> pullAllSince(long since, Integer size, String lastSynchronizedUuid) throws NoConnectionException {
		return RetroProvider.getTaskFacade().pullAllSince(since, size, lastSynchronizedUuid);
	}

	@Override
	protected Call<List<TaskDto>> pullByUuids(List<String> uuids) throws NoConnectionException {
		return RetroProvider.getTaskFacade().pullByUuids(uuids);
	}

	@Override
	protected Call<List<PostResponse>> pushAll(List<TaskDto> taskDtos) throws NoConnectionException {
		return RetroProvider.getTaskFacade().pushAll(taskDtos);
	}

	@Override
	public void fillInnerFromDto(Task target, TaskDto source) {

		target.setTaskContext(source.getTaskContext());
		target.setCaze(DatabaseHelper.getCaseDao().getByReferenceDto(source.getCaze()));
		target.setContact(DatabaseHelper.getContactDao().getByReferenceDto(source.getContact()));
		target.setEvent(DatabaseHelper.getEventDao().getByReferenceDto(source.getEvent()));
		target.setEnvironment(DatabaseHelper.getEnvironmentDao().getByReferenceDto(source.getEnvironment()));
		target.setTravelEntryUuid(source.getTravelEntry() != null ? source.getTravelEntry().getUuid() : null);

		target.setTaskType(source.getTaskType());
		target.setTaskStatus(source.getTaskStatus());
		target.setDueDate(source.getDueDate());
		target.setPriority(source.getPriority());
		target.setSuggestedStart(source.getSuggestedStart());
		target.setStatusChangeDate(source.getStatusChangeDate());
		target.setPerceivedStart(source.getPerceivedStart());

		target.setCreatorUser(DatabaseHelper.getUserDao().getByReferenceDto(source.getCreatorUser()));
		target.setCreatorComment(source.getCreatorComment());
		target.setAssigneeUser(DatabaseHelper.getUserDao().getByReferenceDto(source.getAssigneeUser()));
		target.setAssigneeReply(source.getAssigneeReply());
		target.setAssignedByUser(DatabaseHelper.getUserDao().getByReferenceDto(source.getAssignedByUser()));

		target.setClosedLat(source.getClosedLat());
		target.setClosedLon(source.getClosedLon());
		target.setClosedLatLonAccuracy(source.getClosedLatLonAccuracy());

		target.setObserverUserUuids(
			source.getObserverUsers() != null
				? source.getObserverUsers().stream().map(UserReferenceDto::getUuid).collect(Collectors.toList())
				: null);
	}

	@Override
	public void fillInnerFromAdo(TaskDto target, Task source) {

		target.setTaskContext(source.getTaskContext());
		if (source.getCaze() != null) {
			Case caze = DatabaseHelper.getCaseDao().queryForId(source.getCaze().getId());
			target.setCaze(CaseDtoHelper.toReferenceDto(caze));
		} else {
			target.setCaze(null);
		}
		if (source.getContact() != null) {
			Contact contact = DatabaseHelper.getContactDao().queryForId(source.getContact().getId());
			target.setContact(ContactDtoHelper.toReferenceDto(contact));
		} else {
			target.setContact(null);
		}
		if (source.getEvent() != null) {
			Event event = DatabaseHelper.getEventDao().queryForId(source.getEvent().getId());
			target.setEvent(EventDtoHelper.toReferenceDto(event));
		} else {
			target.setEvent(null);
		}
		if (source.getEnvironment() != null) {
			Environment environment = DatabaseHelper.getEnvironmentDao().queryForId(source.getEnvironment().getId());
			target.setEnvironment(EnvironmentDtoHelper.toReferenceDto(environment));
		} else {
			target.setEnvironment(null);
		}
		target.setTravelEntry(source.getTravelEntryUuid() != null ? new TravelEntryReferenceDto(source.getTravelEntryUuid()) : null);

		target.setTaskType(source.getTaskType());
		target.setTaskStatus(source.getTaskStatus());
		target.setDueDate(source.getDueDate());
		target.setPriority(source.getPriority());
		target.setSuggestedStart(source.getSuggestedStart());
		target.setStatusChangeDate(source.getStatusChangeDate());
		target.setPerceivedStart(source.getPerceivedStart());

		if (source.getCreatorUser() != null) {
			User user = DatabaseHelper.getUserDao().queryForId(source.getCreatorUser().getId());
			target.setCreatorUser(UserDtoHelper.toReferenceDto(user));
		} else {
			target.setCreatorUser(null);
		}
		target.setCreatorComment(source.getCreatorComment());
		if (source.getAssigneeUser() != null) {
			User user = DatabaseHelper.getUserDao().queryForId(source.getAssigneeUser().getId());
			target.setAssigneeUser(UserDtoHelper.toReferenceDto(user));
		} else {
			target.setAssigneeUser(null);
		}
		target.setAssigneeReply(source.getAssigneeReply());

		if (source.getAssignedByUser() != null) {
			User user = DatabaseHelper.getUserDao().queryForId(source.getAssignedByUser().getId());
			target.setAssignedByUser(UserDtoHelper.toReferenceDto(user));
		} else {
			target.setAssignedByUser(null);
		}

		target.setClosedLat(source.getClosedLat());
		target.setClosedLon(source.getClosedLon());
		target.setClosedLatLonAccuracy(source.getClosedLatLonAccuracy());

		// Unresolved uuids are sent too, so users not on this device stay observers
		List<String> observerUserUuids = source.getObserverUserUuids();
		target.setObserverUsers(
			observerUserUuids != null ? observerUserUuids.stream().map(UserReferenceDto::new).collect(Collectors.toSet()) : null);
	}

	@Override
	protected long getApproximateJsonSizeInBytes() {
		return TaskDto.APPROXIMATE_JSON_SIZE_IN_BYTES;
	}
}
